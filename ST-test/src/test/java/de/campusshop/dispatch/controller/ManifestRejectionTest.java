package de.campusshop.dispatch.controller;

import de.campusshop.dispatch.repository.ShipmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "tariff-service.mode=simulation")
@ActiveProfiles("inmemory")
@AutoConfigureMockMvc
class ManifestRejectionTest {
    @Autowired MockMvc mvc;
    @Autowired ShipmentRepository shipments;

    @Test void invalidManifestDoesNotCreateShipment() throws Exception {
        String manifestNo = UUID.randomUUID().toString();
        String body = """
                {"manifestNo":"%s","carrier":{"carrierId":"","contactEmail":"ops@example.com"},
                 "dispatchDate":"2026-11-20","originWarehouse":"EDI-01",
                 "parcels":[{"tariffCode":"TRF-1","weightKg":2.5}]}
                """.formatted(manifestNo);
        mvc.perform(post("/dispatch/manifests").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
        assertThat(shipments.manifestExists(manifestNo)).isFalse();
    }

    @Test void malformedManifestReturnsProblemReport() throws Exception {
        mvc.perform(post("/dispatch/manifests").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"manifestNo\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_MANIFEST"));
    }
}
