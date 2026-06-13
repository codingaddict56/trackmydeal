-- TrackMyDeal Database Schema

-- Stores all products we are tracking
CREATE TABLE IF NOT EXISTS products (
                                        id          BIGSERIAL PRIMARY KEY,
                                        external_id VARCHAR(100) NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL,
    category    VARCHAR(100),
    source      VARCHAR(50) NOT NULL,
    created_at  TIMESTAMP DEFAULT NOW()
    );

-- Every price ever recorded for every product
CREATE TABLE IF NOT EXISTS price_history (
                                             id          BIGSERIAL PRIMARY KEY,
                                             product_id  BIGINT NOT NULL REFERENCES products(id),
    price       DECIMAL(10,2) NOT NULL,
    currency    VARCHAR(3) DEFAULT 'EUR',
    recorded_at TIMESTAMP DEFAULT NOW()
    );

-- Which user is watching which product
CREATE TABLE IF NOT EXISTS user_subscriptions (
                                                  id           BIGSERIAL PRIMARY KEY,
                                                  email        VARCHAR(255) NOT NULL,
    product_id   BIGINT NOT NULL REFERENCES products(id),
    target_price DECIMAL(10,2),
    active       BOOLEAN DEFAULT TRUE,
    created_at   TIMESTAMP DEFAULT NOW(),
    UNIQUE(email, product_id)
    );

-- Every alert ever sent
CREATE TABLE IF NOT EXISTS alert_history (
                                             id              BIGSERIAL PRIMARY KEY,
                                             subscription_id BIGINT NOT NULL REFERENCES user_subscriptions(id),
    old_price       DECIMAL(10,2),
    new_price       DECIMAL(10,2),
    drop_percentage DECIMAL(5,2),
    sent_at         TIMESTAMP DEFAULT NOW()
    );

-- Indexes for performance
CREATE INDEX idx_price_history_product_id ON price_history(product_id);
CREATE INDEX idx_price_history_recorded_at ON price_history(recorded_at);
CREATE INDEX idx_subscriptions_email ON user_subscriptions(email);
CREATE INDEX idx_subscriptions_product_id ON user_subscriptions(product_id);