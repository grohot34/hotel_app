-- Идемпотентно: таблица могла уже появиться из старой V3__payments до переименования в V5
CREATE TABLE IF NOT EXISTS payments (
    id                         BIGSERIAL PRIMARY KEY,
    order_id                   BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    stripe_checkout_session_id VARCHAR(255),
    amount_minor               BIGINT NOT NULL,
    currency                   VARCHAR(8) NOT NULL DEFAULT 'byn',
    status                     VARCHAR(32) NOT NULL,
    created_at                 TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at                 TIMESTAMP WITHOUT TIME ZONE
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_payments_stripe_session ON payments (stripe_checkout_session_id)
    WHERE stripe_checkout_session_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_payments_order_id ON payments (order_id);
