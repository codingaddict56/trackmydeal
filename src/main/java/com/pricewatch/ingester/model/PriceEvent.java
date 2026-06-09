package com.pricewatch.ingester.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 * Represents a price event published to Kafka topic "price-events".
 *
 * <p>This is a Data Transfer Object (DTO) that carries price information
 * from the Price Ingester to the Alert Engine via Kafka.</p>
 *
 * <p>Flow:</p>
 * <pre>
 *   MockPriceScheduler → PriceEvent → Kafka("price-events") → Alert Engine
 * </pre>
 *
 * @author Chaithra
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceEvent {

    private String productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private String currency;
    private String source;
    private LocalDateTime observedAt;

}
