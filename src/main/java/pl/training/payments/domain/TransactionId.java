package pl.training.payments.domain;

import java.util.UUID;

public record TransactionId(UUID value) {

    public TransactionId() {
        this(UUID.randomUUID());
    }

}
