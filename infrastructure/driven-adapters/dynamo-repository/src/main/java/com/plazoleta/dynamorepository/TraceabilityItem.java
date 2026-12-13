package com.plazoleta.dynamorepository;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
public class TraceabilityItem {

    @Getter(onMethod_ = @DynamoDbPartitionKey)
    private Long idOrder;

    @Getter(onMethod_ = @DynamoDbSortKey)
    private String dateId;

    private String id;
    private Long idClient;
    private String clientEmail;
    private String date;
    private String previousState;
    private String newState;
    private Long idEmployee;
    private String employeeEmail;
}
