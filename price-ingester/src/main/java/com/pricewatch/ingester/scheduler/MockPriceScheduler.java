package com.pricewatch.ingester.scheduler;

import com.pricewatch.ingester.model.PriceEvent;
import com.pricewatch.ingester.producer.PriceEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
@Slf4j
@Component
public class MockPriceScheduler {

    private final PriceEventProducer producer;
    private final Random random = new Random();

    private static final List<MockProduct> CATALOG = List.of(
            new MockProduct("SAMSUNG-TV-55-OLED", "Samsung 55\" OLED TV", "Electronics", new BigDecimal("799.99")),
            new MockProduct("SONY-HEADPHONES-WH1000", "Sony WH-1000XM5 Headphones", "Electronics", new BigDecimal("279.99")),
            new MockProduct("NIKE-AIR-MAX-90", "Nike Air Max 90 Sneakers", "Fashion", new BigDecimal("129.99")),
            new MockProduct("DYSON-V15-VACUUM", "Dyson V15 Detect Vacuum", "Home", new BigDecimal("649.99")),
            new MockProduct("IPAD-PRO-12-M2", "Apple iPad Pro 12.9\" M2", "Electronics", new BigDecimal("1099.99")),
            new MockProduct("LEGO-TECHNIC-42154", "LEGO Technic Ford GT", "Toys", new BigDecimal("229.99")),
            new MockProduct("NESPRESSO-VERTUO-NEXT", "Nespresso Vertuo Next Coffee", "Kitchen", new BigDecimal("159.99")),
            new MockProduct("ADIDAS-ULTRABOOST-23", "Adidas Ultraboost 23", "Fashion", new BigDecimal("179.99"))
    );
    record MockProduct(String id, String name, String category, BigDecimal basePrice) {}

    /**
     * Fluctuates price randomly between -15% and +15% of base price.
     * Simulates real market price movement.
     *
     * @param basePrice the original product base price
     * @return fluctuated price
     */
    private BigDecimal fluctuate(BigDecimal basePrice) {
        double factor = 0.85 + (random.nextDouble() * 0.30);
        return basePrice.multiply(BigDecimal.valueOf(factor))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Every 10 seconds picks a random product,
     * fluctuates its price and publishes to Kafka.
     * Simulates normal market price movement.
     */
    @Scheduled(fixedDelay = 10_000)
    public void simulatePriceFeed() {
        MockProduct product = CATALOG.get(random.nextInt(CATALOG.size()));
        BigDecimal simulatedPrice = fluctuate(product.basePrice());

        PriceEvent event = PriceEvent.builder()
                .productId(product.id())
                .productName(product.name())
                .category(product.category())
                .price(simulatedPrice)
                .currency("EUR")
                .source("MOCK")
                .observedAt(LocalDateTime.now())
                .build();

        log.debug("Simulating price event: {} -> €{}", product.id(), simulatedPrice);
        producer.publish(event);
    }

    /**
     * Every 60 seconds simulates a significant price drop.
     * Guarantees alert is triggered in Alert Engine.
     * Simulates flash sales on e-commerce platforms.
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void simulatePriceDrop() {
        MockProduct product = CATALOG.get(random.nextInt(CATALOG.size()));
        double dropFactor = 0.60 + (random.nextDouble() * 0.30);
        BigDecimal droppedPrice = product.basePrice()
                .multiply(BigDecimal.valueOf(dropFactor))
                .setScale(2, RoundingMode.HALF_UP);

        PriceEvent event = PriceEvent.builder()
                .productId(product.id())
                .productName(product.name())
                .category(product.category())
                .price(droppedPrice)
                .currency("EUR")
                .source("MOCK_SALE")
                .observedAt(LocalDateTime.now())
                .build();

        log.info("Simulating PRICE DROP: {} -> €{} (was €{})",
                product.id(), droppedPrice, product.basePrice());
        producer.publish(event);
    }
}
