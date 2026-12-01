package de.campusshop.dispatch.service;

import de.campusshop.dispatch.mapper.ManifestMapper;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.ShipmentState;
import de.campusshop.dispatch.repository.ManifestArchive;
import de.campusshop.dispatch.repository.ShipmentRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import static org.mockito.Mockito.*;

class ShipmentDeletionTest {
    @Test void deleteRemovesBothIndexAndArchivedManifest() {
        ShipmentRepository shipments = mock(ShipmentRepository.class);
        ManifestArchive archive = mock(ManifestArchive.class);
        ShipmentItem item = new ShipmentItem("ref", "manifest", "carrier", LocalDate.parse("2026-11-20"),
                Instant.parse("2026-11-20T09:15:00Z"), ShipmentState.REGISTERED, 1,
                new BigDecimal("8.25"), "manifests/carrier/ref.json");
        when(shipments.get("ref")).thenReturn(Optional.of(item));
        new ShipmentQueryService(shipments, archive, new ManifestMapper()).delete("ref");
        verify(shipments).remove("ref");
        verify(archive).remove("manifests/carrier/ref.json");
    }
}
