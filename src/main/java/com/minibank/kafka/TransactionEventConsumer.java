package com.minibank.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TransactionEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionEventConsumer.class);

    private final KafkaConsumer<String, String> consumer;
    private final KafkaProducer<String, String> dlqProducer;
    private final ObjectMapper objectMapper;
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean running = new AtomicBoolean(true);

    public TransactionEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "minibank-notifications");
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class.getName());
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");

        this.consumer = new KafkaConsumer<>(properties);

        Properties dlqProperties = new Properties();
        dlqProperties.put("bootstrap.servers", "localhost:9092");
        dlqProperties.put("key.serializer", StringSerializer.class.getName());
        dlqProperties.put("value.serializer", StringSerializer.class.getName());
        dlqProperties.put("acks", "all");

        this.dlqProducer = new KafkaProducer<>(dlqProperties);
    }

    public void start() {
        consumer.subscribe(Collections.singletonList("transaction-events"));

        try {
            while (running.get()) {
                for (ConsumerRecord<String, String> record :
                        consumer.poll(Duration.ofMillis(1000))) {
                    try {
                        TransactionEvent event = objectMapper.readValue(
                                record.value(),
                                TransactionEvent.class
                        );

                        if (event.eventId() == null || event.eventId().isBlank()) {
                            throw new IllegalArgumentException("Отсутствует eventId");
                        }

                        if (!processedEventIds.add(event.eventId())) {
                            log.info("Дубликат события пропущен: {}", event.eventId());
                            continue;
                        }

                        log.info("Уведомление отправлено: перевод {} -> {}, сумма {}",
                                event.fromAccountId(),
                                event.toAccountId(),
                                event.amount());

                    } catch (Exception e) {
                        log.error("Битое сообщение отправляется в DLQ", e);

                        try {
                            dlqProducer.send(new ProducerRecord<>(
                                    "transaction-events-dlq",
                                    record.key(),
                                    record.value()
                            )).get();

                        } catch (Exception dlqException) {
                            log.error("Не удалось отправить сообщение в DLQ", dlqException);
                            throw new RuntimeException(dlqException);
                        }
                    }
                }

                consumer.commitSync();
            }
        } catch (WakeupException e) {
            if (running.get()) {
                throw e;
            }
        } finally {
            consumer.close();
            dlqProducer.close();
        }
    }

    public void close() {
        running.set(false);
        consumer.wakeup();
    }
}