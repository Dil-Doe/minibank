package com.minibank.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@ConditionalOnProperty(
        name = "minibank.kafka.consumer.enabled",
        havingValue = "true"
)
public class TransactionEventConsumerRunner {

    private final TransactionEventConsumer consumer;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TransactionEventConsumerRunner(ObjectMapper objectMapper) {
        this.consumer = new TransactionEventConsumer(objectMapper);
    }

    @jakarta.annotation.PostConstruct
    public void start() {
        executor.submit(consumer::start);
    }

    @PreDestroy
    public void stop() {
        consumer.close();
        executor.shutdownNow();
    }
}
