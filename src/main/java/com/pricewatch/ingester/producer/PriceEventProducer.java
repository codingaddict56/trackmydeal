package com.pricewatch.ingester.producer;

import com.pricewatch.ingester.config.KafkaProducerConfig;
import com.pricewatch.ingester.model.PriceEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes PriceEvent messages to Kafka topic "price-events".
 *
 * Uses KafkaTemplate which is injected by Spring automatically
 * via constructor injection.
 *
 * @author Chaithra
 * @version 1.0
 */

@Slf4j
@Component
public class PriceEventProducer {
    private final KafkaTemplate<String, PriceEvent> kafkaTemplate;

    // Spring sees this constructor and automatically passes KafkaTemplate
    public PriceEventProducer(KafkaTemplate<String, PriceEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(PriceEvent event) {
        kafkaTemplate.send(
                KafkaProducerConfig.PRICE_EVENTS_TOPIC,
                event.getProductId(),
                event
        ).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish price event for product={} price={}",
                        event.getProductId(), event.getPrice(), ex);
            } else {
                log.info("Published price event | product={} price={} partition={} offset={}",
                        event.getProductId(),
                        event.getPrice(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }
}
