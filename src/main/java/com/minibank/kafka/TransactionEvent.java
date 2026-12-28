package com.minibank.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionEvent(
        String eventId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        LocalDateTime timestamp
) {
    public static TransactionEvent create(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount
    ) {
        return new TransactionEvent(
                UUID.randomUUID().toString(),
                fromAccountId,
                toAccountId,
                amount,
                LocalDateTime.now()
        );
    }
}
