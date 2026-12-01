package de.campusshop.dispatch.service;

import de.campusshop.dispatch.client.TariffClient;
import de.campusshop.dispatch.dto.DispatchManifest;
import de.campusshop.dispatch.dto.ParcelDto;
import de.campusshop.dispatch.dto.ShipmentRecord;
import de.campusshop.dispatch.exception.DuplicateManifestException;
import de.campusshop.dispatch.mapper.ManifestMapper;
import de.campusshop.dispatch.model.RatedParcel;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.ShipmentState;
import de.campusshop.dispatch.model.Tariff;
import de.campusshop.dispatch.repository.ManifestArchive;
import de.campusshop.dispatch.repository.ManifestKeys;
import de.campusshop.dispatch.repository.ShipmentRepository;

import java.math.BigDecimal;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.stream.IntStream;

/**
 * Registers a validated manifest. Dependencies are wired for you through constructor injection.
 *
 * <p>CW2 spec §4.0 — duplicate check,
 * archive in S3, price every parcel, index in DynamoDB, and remove the archived object again if the
 * DynamoDB write fails.
 */
@Service
public class ShipmentRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentRegistrationService.class);

    private final ShipmentRepository shipments;
    private final ManifestArchive archive;
    private final TariffClient tariffClient;
    private final ChargeCalculator calculator;
    private final ManifestMapper mapper;
    private final Clock clock;

    public ShipmentRegistrationService(ShipmentRepository shipments, ManifestArchive archive, TariffClient tariffClient,
                                       ChargeCalculator calculator, ManifestMapper mapper, Clock clock) {
        this.shipments = shipments;
        this.archive = archive;
        this.tariffClient = tariffClient;
        this.calculator = calculator;
        this.mapper = mapper;
        this.clock = clock;
    }

    /**
     * @param manifest    the parsed and validated manifest
     * @param rawManifest the request body exactly as received; this is what goes to S3
     */
    public ShipmentRecord register(DispatchManifest manifest, byte[] rawManifest) {
        // Check duplicate
        if (shipments.manifestExists(manifest.manifestNo())) {
            throw new DuplicateManifestException("Manifest already exists");
        }
        // Generate shipment reference and manifest key, then archive in S3
        String shipmentRef = String.valueOf(UUID.randomUUID());
        String carrierID = manifest.carrier().carrierId();
        String manifestKey = ManifestKeys.keyFor(carrierID, shipmentRef);
        archive.archive(manifestKey, rawManifest);

        // Price parcels
        List<ParcelDto> parcels = manifest.parcels();
        List<RatedParcel> pricedParcels = IntStream.range(0, parcels.size())
                .mapToObj(i -> priceParcel(parcels.get(i), i +1))
                .toList();

        // Calculate the total charge
        int parcelCount = pricedParcels.size();
        BigDecimal totalCharge = pricedParcels.stream()
                .map(RatedParcel::charge)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Create shipment item
        ShipmentItem item = new ShipmentItem(
                shipmentRef,
                manifest.manifestNo(),
                carrierID,
                manifest.dispatchDate(),
                Clock.systemUTC().instant(),
                ShipmentState.REGISTERED,
                parcelCount,
                totalCharge,
                manifestKey
        );

        try {
            shipments.put(item);
        } catch (RuntimeException writeFailure) {
            try {
                archive.remove(manifestKey);
            } catch (RuntimeException cleanupFailure) {
                writeFailure.addSuppressed(cleanupFailure);
            }
            throw writeFailure;
        }
        return mapper.toRecord(item, pricedParcels);

    }

    // Private helper method to convert a PracelDto to RatedParcel
    private RatedParcel priceParcel(ParcelDto parcel, int parcelNo) {
        BigDecimal weightKg = parcel.weightKg();
        Optional<Tariff> tariff = tariffClient.findTariff(parcel.tariffCode());
        BigDecimal charge = tariff.map(value -> calculator.charge(value, weightKg)).orElse(null);
        return new RatedParcel(
                parcelNo,
                parcel.tariffCode(),
                parcel.weightKg(),
                tariff.orElse(null),
                charge
        );
    }
}
