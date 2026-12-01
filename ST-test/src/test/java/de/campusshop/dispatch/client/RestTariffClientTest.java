package de.campusshop.dispatch.client;

import de.campusshop.dispatch.mapper.ManifestMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

class RestTariffClientTest {
    private MockRestServiceServer server;
    private RestTariffClient client;

    @BeforeEach void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://tariff.test");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new RestTariffClient(builder.build(), new ManifestMapper());
    }

    @Test void mapsSuccessfulResponse() {
        server.expect(once(), requestTo("http://tariff.test/tariffs/TRF-1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"tariffCode":"TRF-1","serviceName":"Standard","baseFee":4.50,"pricePerKg":1.20,"fuelSurchargeRate":0.10,"transitDays":2}
                        """, MediaType.APPLICATION_JSON));
        var result = client.findTariff("TRF-1");
        assertThat(result).isPresent();
        assertThat(result.orElseThrow().baseFee()).isEqualByComparingTo("4.50");
        server.verify();
    }

    @Test void unknownCodeReturnsEmpty() {
        server.expect(requestTo("http://tariff.test/tariffs/MISSING"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThat(client.findTariff("MISSING")).isEmpty();
        server.verify();
    }

    @Test void serverFailureReturnsEmpty() {
        server.expect(requestTo("http://tariff.test/tariffs/TRF-1"))
                .andRespond(withServerError());
        assertThat(client.findTariff("TRF-1")).isEmpty();
        server.verify();
    }
}
