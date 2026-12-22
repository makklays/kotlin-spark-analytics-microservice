
-- first start migration
CREATE TABLE IF NOT EXISTS fraud_alerts (
    id               BIGSERIAL PRIMARY KEY,
    topic            VARCHAR(100) NOT NULL,
    event_key        VARCHAR(128),
    card_number      VARCHAR(64),
    amount           DECIMAL(19, 4),
    currency         VARCHAR(10),
    reason           VARCHAR(255) NOT NULL,
    raw_payload      TEXT NOT NULL,
    created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_fraud_alerts_created_at ON fraud_alerts (created_at DESC);

