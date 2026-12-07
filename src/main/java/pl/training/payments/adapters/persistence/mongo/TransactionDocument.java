package pl.training.payments.adapters.persistence.mongo;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;

record TransactionDocument(String id, Instant timestamp, @Field(targetType = FieldType.DECIMAL128) BigDecimal amount,
                           String currencyCode, String type) {
}
