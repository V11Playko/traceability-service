package com.plazoleta.dynamorepository;

import com.plazoleta.dynamorepository.mapper.ITraceabilityItemMapper;
import com.plazoleta.model.exception.TraceabilityStorageException;
import com.plazoleta.model.traceability.Traceability;
import com.plazoleta.model.traceability.gateways.ITraceabilityGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.ArrayList;
import java.util.List;

@Component
public class DynamoTraceabilityRepository implements ITraceabilityGateway {

    private final DynamoDbTable<TraceabilityItem> table;
    private final ITraceabilityItemMapper traceabilityItemMapper;

    public DynamoTraceabilityRepository(DynamoDbEnhancedClient enhancedClient,
                                        @Value("${dynamodb.table-name}") String tableName,
                                        ITraceabilityItemMapper traceabilityItemMapper) {
        this.table = enhancedClient.table(tableName, TableSchema.fromBean(TraceabilityItem.class));
        this.traceabilityItemMapper = traceabilityItemMapper;
    }

    @Override
    public void save(Traceability traceability) {
        try {
            table.putItem(traceabilityItemMapper.toItem(traceability));
        } catch (SdkException e) {
            throw new TraceabilityStorageException();
        }
    }

    @Override
    public List<Traceability> findByOrderId(Long idOrder) {
        try {
            QueryEnhancedRequest request = QueryEnhancedRequest.builder()
                    .queryConditional(QueryConditional.keyEqualTo(Key.builder().partitionValue(idOrder).build()))
                    .scanIndexForward(true)
                    .build();
            List<Traceability> records = new ArrayList<>();
            table.query(request).items().forEach(item -> records.add(traceabilityItemMapper.toModel(item)));
            return records;
        } catch (SdkException e) {
            throw new TraceabilityStorageException();
        }
    }
}
