package de.campusshop.dispatch.mapper;

import de.campusshop.dispatch.dto.ParcelCharge;
import de.campusshop.dispatch.dto.ShipmentRecord;
import de.campusshop.dispatch.dto.ShipmentSummary;
import de.campusshop.dispatch.dto.TariffResponse;
import de.campusshop.dispatch.model.RatedParcel;
import de.campusshop.dispatch.model.Rating;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.Tariff;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Converts between the external tariff JSON, the internal model and the response DTOs.
 *
 * <p>see CW2 spec §2.2 for the response shapes.
 */
@Component
public class ManifestMapper {

    /** External tariff JSON to the internal {@link Tariff}. */
    public Tariff toTariff(TariffResponse response) {
        return new Tariff(
                response.tariffCode(),
                response.serviceName(),
                response.baseFee(),
                response.pricePerKg(),
                response.fuelSurchargeRate()
        );
    }

    /** One priced parcel. For an UNRATED parcel tariff details and the charge are null; the requested code is retained. */
    public ParcelCharge toParcelCharge(RatedParcel parcel) {
        Rating parcelRating = parcel.rating();
        Tariff tariff = parcel.tariff();
        boolean parcelHasNoRating = parcelRating == Rating.UNRATED;
        String tariffCode = parcelHasNoRating ? parcel.tariffCode() : tariff.code();
        String tariffServiceName = parcelHasNoRating ? null : tariff.serviceName();
        BigDecimal tariffBaseFee = parcelHasNoRating ? null : tariff.baseFee();
        BigDecimal tariffPricePerkg = parcelHasNoRating ? null : tariff.pricePerKg();
        BigDecimal tariffFuelSurChargeRate = parcelHasNoRating ? null : tariff.fuelSurchargeRate();
        return new ParcelCharge(
                parcel.parcelNo(),
                tariffCode,
                tariffServiceName,
                parcel.weightKg(),
                tariffBaseFee,
                tariffPricePerkg ,
                tariffFuelSurChargeRate ,
                parcel.charge(),
                parcel.rating()
        );
    }

    /** The full registration response: the stored item plus every priced parcel. */
    public ShipmentRecord toRecord(ShipmentItem item, List<RatedParcel> parcels) {
        return new ShipmentRecord(
                item.shipmentRef(),
                item.manifestNo(),
                item.carrierId(),
                item.dispatchDate(),
                item.registeredAt(),
                item.state(),
                item.parcelCount(),
                item.totalCharge(),
                item.manifestKey(),
                parcels.stream().map(this::toParcelCharge).collect(Collectors.toList())
        );
    }

    /** The stored item as returned by the read endpoints (no parcels). */
    public ShipmentSummary toSummary(ShipmentItem item) {
        return new ShipmentSummary(
                item.shipmentRef(),
                item.manifestNo(),
                item.carrierId(),
                item.dispatchDate(),
                item.registeredAt(),
                item.state(),
                item.parcelCount(),
                item.totalCharge(),
                item.manifestKey()
        );
    }
}
