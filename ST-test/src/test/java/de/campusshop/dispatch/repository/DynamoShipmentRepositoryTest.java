package de.campusshop.dispatch.repository;

import de.campusshop.dispatch.config.DispatchProperties;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.ShipmentState;
import java.time.LocalDate;
import java.time.Instant;
import java.math.BigDecimal;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DynamoShipmentRepositoryTest {
    @Test void carrierQueryReadsEveryPageAndOrdersByDate() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        var properties = new DispatchProperties(null, new DispatchProperties.Shipments("shipments"), null);
        var repository = new DynamoShipmentRepository(dynamo, properties);
        var continuation = Map.of("shipmentRef", AttributeValue.builder().s("later").build());
        when(dynamo.query(any(QueryRequest.class))).thenReturn(
                QueryResponse.builder().items(item("later", "2026-11-21")).lastEvaluatedKey(continuation).build(),
                QueryResponse.builder().items(item("earlier", "2026-11-20")).build());

        var result = repository.listByCarrier("carrier");
        assertThat(result).extracting(i -> i.shipmentRef()).containsExactly("earlier", "later");
        var requests = ArgumentCaptor.forClass(QueryRequest.class);
        verify(dynamo, times(2)).query(requests.capture());
        assertThat(requests.getAllValues().get(1).exclusiveStartKey()).isEqualTo(continuation);
    }


    @Test void putUsesCorrectAttributeTypes() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        var repository = new DynamoShipmentRepository(dynamo,
                new DispatchProperties(null, new DispatchProperties.Shipments("shipments"), null));
        var shipment = new ShipmentItem("ref", "manifest", "carrier", LocalDate.parse("2026-11-20"),
                Instant.parse("2026-11-20T09:15:00Z"), ShipmentState.REGISTERED, 2,
                new BigDecimal("13.53"), "manifests/ref.json");
        repository.put(shipment);
        var request = ArgumentCaptor.forClass(PutItemRequest.class);
        verify(dynamo).putItem(request.capture());
        assertThat(request.getValue().item().get("shipmentRef").s()).isEqualTo("ref");
        assertThat(request.getValue().item().get("registeredAt").s()).isEqualTo("2026-11-20T09:15:00Z");
        assertThat(request.getValue().item().get("parcelCount").n()).isEqualTo("2");
        assertThat(request.getValue().item().get("totalCharge").n()).isEqualTo("13.53");
    }

    @Test void getReadsShipmentAndRemoveUsesPrimaryKey() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        var repository = new DynamoShipmentRepository(dynamo,
                new DispatchProperties(null, new DispatchProperties.Shipments("shipments"), null));
        when(dynamo.getItem(any(GetItemRequest.class)))
                .thenReturn(GetItemResponse.builder().item(item("ref", "2026-11-20")).build());
        assertThat(repository.get("ref")).isPresent();
        assertThat(repository.get("ref").orElseThrow().shipmentRef()).isEqualTo("ref");
        repository.remove("ref");
        var request = ArgumentCaptor.forClass(DeleteItemRequest.class);
        verify(dynamo).deleteItem(request.capture());
        assertThat(request.getValue().key().get("shipmentRef").s()).isEqualTo("ref");
    }

    @Test void missingShipmentReturnsEmpty() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        var repository = new DynamoShipmentRepository(dynamo,
                new DispatchProperties(null, new DispatchProperties.Shipments("shipments"), null));
        when(dynamo.getItem(any(GetItemRequest.class)))
                .thenReturn(GetItemResponse.builder().build());
        assertThat(repository.get("missing")).isEmpty();
    }


    @Test void duplicateLookupUsesManifestIndex() {
        DynamoDbClient dynamo = mock(DynamoDbClient.class);
        var repository = new DynamoShipmentRepository(dynamo,
                new DispatchProperties(null, new DispatchProperties.Shipments("shipments"), null));
        when(dynamo.query(any(QueryRequest.class)))
                .thenReturn(QueryResponse.builder().items(item("ref", "2026-11-20")).build());
        assertThat(repository.manifestExists("manifest-ref")).isTrue();
        var request = ArgumentCaptor.forClass(QueryRequest.class);
        verify(dynamo).query(request.capture());
        assertThat(request.getValue().indexName()).isEqualTo("manifest-index");
        assertThat(request.getValue().expressionAttributeValues().get(":value").s()).isEqualTo("manifest-ref");
    }

    private static Map<String, AttributeValue> item(String ref, String date) {
        return Map.of(
                "shipmentRef", AttributeValue.builder().s(ref).build(),
                "manifestNo", AttributeValue.builder().s("manifest-" + ref).build(),
                "carrierId", AttributeValue.builder().s("carrier").build(),
                "dispatchDate", AttributeValue.builder().s(date).build(),
                "registeredAt", AttributeValue.builder().s("2026-11-20T09:15:00Z").build(),
                "state", AttributeValue.builder().s("REGISTERED").build(),
                "parcelCount", AttributeValue.builder().n("1").build(),
                "totalCharge", AttributeValue.builder().n("1.00").build(),
                "manifestKey", AttributeValue.builder().s("manifests/" + ref).build());
    }
}
