package de.campusshop.dispatch.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.campusshop.dispatch.dto.ShipmentRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * Drives the whole API in-process with the {@code inmemory} profile (in-memory S3 and DynamoDB
 * replacements) and simulated tariffs, so no Docker is needed.
 */
@SpringBootTest(properties = "tariff-service.mode=simulation")
@ActiveProfiles("inmemory")
@AutoConfigureMockMvc
class ShipmentApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthIsUp() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void registerReadListAndDelete() throws Exception {
        // Create test data
        byte[] testManifest = """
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
            { "tariffCode": "TRF-1", "weightKg": 2.1 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        // Expect 201
        MvcResult result = mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testManifest))
                .andExpect(status().isCreated())
                .andReturn();
        ShipmentRecord shipment = objectMapper.readValue(
                result.getResponse().getContentAsByteArray(),
                ShipmentRecord.class
        );

        // Test GET /shipments/{ref}
        mvc.perform(get("/shipments/{shipmentRef}", shipment.shipmentRef()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manifestKey").value(shipment.manifestKey()));

        // Test GET /shipments/{ref}/manifest
        mvc.perform(get("/shipments/{shipmentRef}/manifest", shipment.shipmentRef()))
                .andExpect(status().isOk())
                .andExpect(content().bytes(testManifest));

        // Test GET /carriers/{carrierId}/shipments
        mvc.perform(get("/carriers/{carrierId}/shipments", shipment.carrierId()))
                .andExpect(status().isOk());

        // Test DELETE /shipments/{ref}
        String shipmentRef = shipment.shipmentRef();
        mvc.perform(delete("/shipments/{shipmentRef}", shipmentRef))
                .andExpect(status().isNoContent());

        mvc.perform(get("/shipments/{shipmentRef}", shipmentRef))
                .andExpect(status().isNotFound());

    }

    @Test
    void invalidManifestsAreRejected() throws Exception {
        // Test case 1: Missing carrierId
        mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
              {
                "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                "carrier": {
                  "carrierId": "",
                  "name": "Campus Couriers",
                  "contactEmail": "ops@campus-couriers.example"},
                "dispatchDate": "2026-11-20",
                "originWarehouse": "EDI-01",
                "parcels": [
                { "tariffCode": "TRF-1",
                "weightKg": 2.5 }],
                "carrierInternalNotes": "must be preserved in the archived manifest"
                }"""))
                .andExpect(status().isBadRequest());

        // Test case 2: Missing contactEmail
        mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
              {
                "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                "carrier": {
                  "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                  "name": "Campus Couriers",
                  "contactEmail": ""},
                "dispatchDate": "2026-11-20",
                "originWarehouse": "EDI-01",
                "parcels": [
                { "tariffCode": "TRF-1",
                "weightKg": 2.5 }],
                "carrierInternalNotes": "must be preserved in the archived manifest"
                }"""))
                .andExpect(status().isBadRequest());

        // Test case 3: Empty parcels
        mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
              {
                "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                "carrier": {
                  "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                  "name": "Campus Couriers",
                  "contactEmail": "ops@campus-couriers.example"},
                "dispatchDate": "2026-11-20",
                "originWarehouse": "EDI-01",
                "parcels": [],
                "carrierInternalNotes": "must be preserved in the archived manifest"
                }"""))
                .andExpect(status().isBadRequest());

        // Test case 4: Parcel with negative weights
        mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
              {
                "manifestNo": "4b1d2c3e-5f60-4a71-8b92-a3b4c5d6e7f8",
                "carrier": {
                  "carrierId": "9c8b7a65-4d3e-4f21-9a0b-1c2d3e4f5a6b",
                  "name": "Campus Couriers",
                  "contactEmail": "ops@campus-couriers.example"},
                "dispatchDate": "2026-11-20",
                "originWarehouse": "EDI-01",
                "parcels": [
                { "tariffCode": "TRF-1",
                "weightKg": -3.7 }],
                "carrierInternalNotes": "must be preserved in the archived manifest"
                }"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateManifestIsAConflict() throws Exception {
        // Create test data
        byte[] testManifest = """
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
            { "tariffCode": "TRF-1", "weightKg": 2.1 }
          ],
          "carrierInternalNotes": "must be preserved in the archived manifest"
        }
        """.getBytes(StandardCharsets.UTF_8);

        // Put in the manifest
        mvc.perform(post("/dispatch/manifests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(testManifest));

        // Expect a 409 DUPLICATE_MANIFEST
        mvc.perform(post("/dispatch/manifests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testManifest))
                .andExpect(status().isConflict());

    }
}
