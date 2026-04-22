CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(64) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id             BIGSERIAL PRIMARY KEY,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    full_name      VARCHAR(255),
    created_at     TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP WITHOUT TIME ZONE,
    is_active      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE guests (
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT REFERENCES users (id) ON DELETE SET NULL,
    phone             VARCHAR(32),
    preferred_locale  VARCHAR(16),
    notes             VARCHAR(1024)
);

CREATE TABLE rooms (
    id           BIGSERIAL PRIMARY KEY,
    number       VARCHAR(20) NOT NULL UNIQUE,
    floor        INTEGER NOT NULL,
    type         VARCHAR(64) NOT NULL,
    status       VARCHAR(32) NOT NULL,
    base_price   NUMERIC(10, 2),
    description  VARCHAR(512)
);

CREATE TABLE room_settings (
    id                BIGSERIAL PRIMARY KEY,
    room_id           BIGINT NOT NULL UNIQUE REFERENCES rooms (id) ON DELETE CASCADE,
    temperature_c     NUMERIC(4, 1),
    lighting_level    INTEGER,
    do_not_disturb    BOOLEAN NOT NULL DEFAULT FALSE,
    curtains_open     BOOLEAN,
    fan_speed         INTEGER,
    last_updated_at   TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE services (
    id            BIGSERIAL PRIMARY KEY,
    code          VARCHAR(64) NOT NULL UNIQUE,
    name          VARCHAR(255) NOT NULL,
    description   VARCHAR(1024),
    category      VARCHAR(64) NOT NULL,
    base_price    NUMERIC(10, 2) NOT NULL,
    is_active     BOOLEAN NOT NULL DEFAULT TRUE,
    available_from TIME WITHOUT TIME ZONE,
    available_to   TIME WITHOUT TIME ZONE
);

CREATE TABLE orders (
    id              BIGSERIAL PRIMARY KEY,
    guest_id        BIGINT NOT NULL REFERENCES guests (id),
    room_id         BIGINT NOT NULL REFERENCES rooms (id),
    status          VARCHAR(32) NOT NULL,
    total_amount    NUMERIC(10, 2) NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITHOUT TIME ZONE,
    scheduled_for   TIMESTAMP WITHOUT TIME ZONE,
    external_ref    VARCHAR(128)
);

CREATE TABLE order_items (
    id           BIGSERIAL PRIMARY KEY,
    order_id     BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    service_id   BIGINT NOT NULL REFERENCES services (id),
    quantity     INTEGER NOT NULL,
    unit_price   NUMERIC(10, 2) NOT NULL,
    total_price  NUMERIC(10, 2) NOT NULL
);

CREATE TABLE integration_tokens (
    id              BIGSERIAL PRIMARY KEY,
    guest_id        BIGINT REFERENCES guests (id) ON DELETE CASCADE,
    provider        VARCHAR(64) NOT NULL,
    external_user_id VARCHAR(255),
    access_token    TEXT NOT NULL,
    refresh_token   TEXT,
    expires_at      TIMESTAMP WITHOUT TIME ZONE,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE support_requests (
    id              BIGSERIAL PRIMARY KEY,
    guest_id        BIGINT REFERENCES guests (id) ON DELETE SET NULL,
    room_id         BIGINT REFERENCES rooms (id) ON DELETE SET NULL,
    subject         VARCHAR(255) NOT NULL,
    message         VARCHAR(2000) NOT NULL,
    status          VARCHAR(32) NOT NULL,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITHOUT TIME ZONE
);

-- Indexes

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_guests_user_id ON guests (user_id);
CREATE INDEX idx_rooms_floor ON rooms (floor);
CREATE INDEX idx_services_category ON services (category);
CREATE INDEX idx_orders_guest_id ON orders (guest_id);
CREATE INDEX idx_orders_room_id ON orders (room_id);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_order_items_order_id ON order_items (order_id);
CREATE INDEX idx_integration_tokens_guest_id ON integration_tokens (guest_id);
CREATE INDEX idx_support_requests_guest_id ON support_requests (guest_id);

