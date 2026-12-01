package de.campusshop.dispatch.service;

import de.campusshop.dispatch.client.TariffClient;
import de.campusshop.dispatch.dto.*;
import de.campusshop.dispatch.exception.DuplicateManifestException;
import de.campusshop.dispatch.mapper.ManifestMapper;
import de.campusshop.dispatch.model.Rating;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.Tariff;
import de.campusshop.dispatch.repository.ManifestArchive;
import de.campusshop.dispatch.repository.ShipmentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ShipmentRegistrationService} with <b>mocked</b> repository, archive and
 * tariff client. Cover the success path, the UNRATED path, the duplicate path and the clean-up when
 * the DynamoDB write fails. The mocks are wired for you below.
 */
@ExtendWith(MockitoExtension.class)
class ShipmentRegistrationServiceTest {

    @Mock
    private ShipmentRepository shipments;
    @Mock
    private ManifestArchive archive;
    @Mock
    private TariffClient tariffClient;

    private ShipmentRegistrationService service;

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T09:15:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new ShipmentRegistrationService(shipments, archive, tariffClient, new ChargeCalculator(),
                new ManifestMapper(), clock);
    }

    @Test
    void registersArchivesAndIndexesAShipment() {
        // Create test data
        byte[] testRawManifest = """
        {
          "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
          "carrier": {
            "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
            "name": "Campus Couriers",
            "contactEmail": "ops@campus-couriers.example"
          },
          "dispatchDate": "2026-11-20",
          "originWarehouse": "EDI-01",
          "parcels": [
            { "tariffCode": "TRF-1", "weightKg": 2.5 },
            { "tariffCode": "TRF-4", "weightKg": 2.0 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        DispatchManifest testManifest = new DispatchManifest(
                "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                new CarrierDto("9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                        "Campus Couriers",
                        "ops@campus-couriers.example"),
                LocalDate.now(),
                "TestWarehouse",
                List.of(new ParcelDto("TRF-1", BigDecimal.valueOf(2.5)),
                        new ParcelDto("TRF-4", BigDecimal.valueOf(2.0)))
        );

        when(tariffClient.findTariff("TRF-1")).thenReturn(Optional.of(
                new Tariff("TRF-1", "Standard",
                        new BigDecimal("4.50"), new BigDecimal("1.20"),
                        new BigDecimal("0.10"))));

        when(tariffClient.findTariff("TRF-4")).thenReturn(Optional.of(
                new Tariff("TRF-4", "Economy",
                        new BigDecimal("3.10"), new BigDecimal("0.85"),
                        new BigDecimal("0.10"))));

        // Register the manifest
        ShipmentRecord record = service.register(testManifest, testRawManifest);

        // parcel 1 = (4.5 + (1.20 x 2.5)) x 1.10 = 8.25
        // parcel 2 = (3.10 + (0.85 x 2.0)) x 1.10 = 5.28
        // totalCharge expected: 8.25 + 5.28 = 13.53

        assertThat(record.parcels().get(0).charge()).isEqualByComparingTo("8.25");
        assertThat(record.parcels().get(1).charge()).isEqualByComparingTo("5.28");
        assertThat(record.totalCharge()).isEqualByComparingTo("13.53");

        assertThat(record.registeredAt()).isEqualTo(clock.instant());
        verify(archive).archive(record.manifestKey(), testRawManifest);
        verify(shipments).put(any(ShipmentItem.class));
    }

    @Test
    void unknownTariffLeavesTheParcelUnrated() {
        // Create test data
        byte[] testRawManifest = """
        {
          "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
          "carrier": {
            "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
            "name": "Campus Couriers",
            "contactEmail": "ops@campus-couriers.example"
          },
          "dispatchDate": "2026-11-20",
          "originWarehouse": "EDI-01",
          "parcels": [
            { "tariffCode": "TRF-0", "weightKg": 2.0 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        DispatchManifest testManifest = new DispatchManifest(
                "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                new CarrierDto("9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                        "Campus Couriers",
                        "ops@campus-couriers.example"),
                LocalDate.now(),
                "TestWarehouse",
                List.of(new ParcelDto("TRF-0", BigDecimal.valueOf(2.0)))
        );

        // Register the manifest
        ShipmentRecord record = service.register(testManifest, testRawManifest);
        ParcelCharge parcelCharge = record.parcels().getFirst();

        // Assert
        assertThat(parcelCharge.tariffCode()).isEqualTo("TRF-0");
        assertThat(parcelCharge.rating()).isEqualTo(Rating.UNRATED);
        assertThat(parcelCharge.charge()).isNull();
        assertThat(record.parcelCount()).isEqualTo(1);
        assertThat(record.totalCharge()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void duplicateManifestIsRejectedBeforeAnythingIsWritten() {
        // Create test data
        byte[] testRawManifest = """
        {
          "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
          "carrier": {
            "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
            "name": "Campus Couriers",
            "contactEmail": "ops@campus-couriers.example"
          },
          "dispatchDate": "2026-11-20",
          "originWarehouse": "EDI-01",
          "parcels": [
            { "tariffCode": "TRF-1", "weightKg": 2.0 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        DispatchManifest testManifest = new DispatchManifest(
                "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                new CarrierDto("9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                        "Campus Couriers",
                        "ops@campus-couriers.example"),
                LocalDate.now(),
                "TestWarehouse",
                List.of(new ParcelDto("TRF-1", BigDecimal.valueOf(2.0)))
        );

        when(shipments.manifestExists(testManifest.manifestNo())).thenReturn(true);
        assertThatThrownBy(() -> service.register(testManifest, testRawManifest)).isInstanceOf(DuplicateManifestException.class);

        verify(archive, never()).archive(any(), any());
        verify(shipments, never()).put(any(ShipmentItem.class));

    }

    @Test
    void failedIndexWriteRemovesTheArchivedManifest() {
        // Create test data
        byte[] testRawManifest = """
        {
          "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
          "carrier": {
            "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
            "name": "Campus Couriers",
            "contactEmail": "ops@campus-couriers.example"
          },
          "dispatchDate": "2026-11-20",
          "originWarehouse": "EDI-01",
          "parcels": [
            { "tariffCode": "TRF-1", "weightKg": 2.0 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        DispatchManifest testManifest = new DispatchManifest(
                "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                new CarrierDto("9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                        "Campus Couriers",
                        "ops@campus-couriers.example"),
                LocalDate.now(),
                "TestWarehouse",
                List.of(new ParcelDto("TRF-1", BigDecimal.valueOf(2.0)))
        );
        String manifestNo = testManifest.manifestNo();

        doThrow(new RuntimeException("DynamoDB write failed"))
                .when(shipments).put(any(ShipmentItem.class));

        assertThatThrownBy(() -> service.register(testManifest, testRawManifest))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DynamoDB write failed");

        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        verify(archive).archive(key.capture(), same(testRawManifest));
        verify(archive).remove(key.getValue());
    }
}
