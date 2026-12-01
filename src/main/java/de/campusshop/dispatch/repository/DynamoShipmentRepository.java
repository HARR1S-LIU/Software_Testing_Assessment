package de.campusshop.dispatch.repository;

import de.campusshop.dispatch.config.DispatchProperties;
import de.campusshop.dispatch.model.ShipmentItem;
import de.campusshop.dispatch.model.ShipmentState;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DynamoDB implementation of {@link ShipmentRepository}. The table and both GSIs are pre-created by
 * the environment; never create them here. Use {@code GetItem} and {@code Query} only — no
 * {@code Scan}.
 *
 * <ul>
 *   <li>partition key {@code shipmentRef};</li>
 *   <li>{@code manifest-index}: partition key {@code manifestNo} (duplicate check);</li>
 *   <li>{@code carrier-dispatch-index}: partition key {@code carrierId}, sort key {@code dispatchDate}.</li>
 * </ul>
 *
 * <p>see CW2 spec §4.2 and Appendix D.
 */
@Repository
@Profile("!inmemory")
public class DynamoShipmentRepository implements ShipmentRepository {

    static final String MANIFEST_INDEX = "manifest-index";
    static final String CARRIER_DISPATCH_INDEX = "carrier-dispatch-index";

    private final DynamoDbClient dynamo;
    private final String table;

    public DynamoShipmentRepository(DynamoDbClient dynamo, DispatchProperties properties) {
        this.dynamo = dynamo;
        this.table = properties.shipments().table();
    }

    @Override
    public void put(ShipmentItem item) {
        Map<String, AttributeValue> entry = Map.of(
                "shipmentRef", AttributeValue.builder().s(item.shipmentRef()).build(),
                "manifestNo", AttributeValue.builder().s(item.manifestNo()).build(),
                "carrierId", AttributeValue.builder().s(item.carrierId()).build(),
                "dispatchDate", AttributeValue.builder().s(item.dispatchDate().toString()).build(),
                "registeredAt", AttributeValue.builder().s(item.registeredAt().toString()).build(),
                "state", AttributeValue.builder().s(item.state().toString()).build(),
                "parcelCount", AttributeValue.builder().n(String.valueOf(item.parcelCount())).build(),
                "totalCharge", AttributeValue.builder().n(item.totalCharge().toPlainString()).build(),
                "manifestKey", AttributeValue.builder().s(item.manifestKey()).build()
        );
        PutItemRequest request = PutItemRequest.builder()
                .tableName(table)
                .item(entry)
                .build();

        dynamo.putItem(request);
    }

    @Override
    public Optional<ShipmentItem> get(String shipmentRef) {
        GetItemRequest request = GetItemRequest.builder()
                .tableName(table)
                .key(Map.of("shipmentRef", AttributeValue.builder().s(shipmentRef).build()))
                .build();

        Map<String, AttributeValue> shipment = dynamo.getItem(request).item();
        if (shipment == null || shipment.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ShipmentItem(
                shipment.get("shipmentRef").s(),
                shipment.get("manifestNo").s(),
                shipment.get("carrierId").s(),
                LocalDate.parse(shipment.get("dispatchDate").s()),
                Instant.parse(shipment.get("registeredAt").s()),
                ShipmentState.valueOf(shipment.get("state").s()),
                Integer.parseInt(shipment.get("parcelCount").n()),
                new BigDecimal(shipment.get("totalCharge").n()),
                shipment.get("manifestKey").s())
        );
    }

    @Override
    public boolean manifestExists(String manifestNo) {
        QueryRequest request = QueryRequest.builder()
                .tableName(table)
                .indexName(MANIFEST_INDEX)
                .keyConditionExpression("manifestNo =:value")
                .expressionAttributeValues(Map.of(":value", AttributeValue.builder().s(manifestNo).build()))
                .build();

        QueryResponse response = dynamo.query(request);
        return !response.items().isEmpty();
    }

    @Override
    public List<ShipmentItem> listByCarrier(String carrierId) {
        QueryRequest request = QueryRequest.builder()
                .tableName(table)
                .indexName(CARRIER_DISPATCH_INDEX)
                .keyConditionExpression("carrierId =:value")
                .expressionAttributeValues(Map.of(":value", AttributeValue.builder().s(carrierId).build()))
                .build();

        List<Map<String, AttributeValue>> items = new ArrayList<>();
        QueryResponse response;
        do {
            response = dynamo.query(request);
            items.addAll(response.items());
            request = request.toBuilder().exclusiveStartKey(response.lastEvaluatedKey()).build();
        } while (!response.lastEvaluatedKey().isEmpty());
        return items.stream()
                .map(shipment -> new ShipmentItem(
                        shipment.get("shipmentRef").s(),
                        shipment.get("manifestNo").s(),
                        shipment.get("carrierId").s(),
                        LocalDate.parse(shipment.get("dispatchDate").s()),
                        Instant.parse(shipment.get("registeredAt").s()),
                        ShipmentState.valueOf(shipment.get("state").s()),
                        Integer.parseInt(shipment.get("parcelCount").n()),
                        new BigDecimal(shipment.get("totalCharge").n()),
                        shipment.get("manifestKey").s()
                ))
                .sorted(Comparator.comparing(ShipmentItem::dispatchDate))
                .collect(Collectors.toList());
    }

    @Override
    public void remove(String shipmentRef) {
        DeleteItemRequest request = DeleteItemRequest.builder()
                .tableName(table)
                .key(Map.of("shipmentRef", AttributeValue.builder().s(shipmentRef).build()))
                .build();
        dynamo.deleteItem(request);
    }
}
