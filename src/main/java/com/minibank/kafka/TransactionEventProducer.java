package com.minibank.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class TransactionEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionEventProducer.class);

    private final KafkaProducer<String, String> producer;
    private final ObjectMapper objectMapper;

    public TransactionEventProducer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        properties.put(ProducerConfig.ACKS_CONFIG, "all");
        properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        this.producer = new KafkaProducer<>(properties);
    }

    public void send(TransactionEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);

            producer.send(
                    new ProducerRecord<>(
                            "transaction-events",
                            event.eventId(),
                            message
                    ),
                    (metadata, exception) -> {
                        if (exception != null) {
                            log.error("Ошибка отправки события в Kafka", exception);
                        } else {
                            log.info("Событие отправлено в Kafka: {}", event.eventId());
                        }
                    }
            );
        } catch (JsonProcessingException e) {
            log.error("Не удалось сериализовать событие", e);
        }
    }

    @PreDestroy
    public void close() {
        producer.close();
    }
}