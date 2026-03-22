-- PAYG Solar — PostgreSQL (Docker / prod-like). Same logical model as H2.

CREATE TABLE customers
(
    id         BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(120) NOT NULL,
    last_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    phone      VARCHAR(64),
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

CREATE UNIQUE INDEX uq_customers_email ON customers (email);
CREATE UNIQUE INDEX uq_customers_phone_partial ON customers (phone) WHERE phone IS NOT NULL;

CREATE TABLE devices
(
    id                   BIGSERIAL PRIMARY KEY,
    serial_number        VARCHAR(64)    NOT NULL,
    model                VARCHAR(120),
    total_cost           NUMERIC(14, 2) NOT NULL,
    payment_plan         VARCHAR(20)    NOT NULL,
    installment_amount   NUMERIC(14, 2) NOT NULL,
    grace_days_after_due INT            NOT NULL DEFAULT 3,
    status               VARCHAR(20)    NOT NULL,
    created_at           TIMESTAMPTZ    NOT NULL,
    updated_at           TIMESTAMPTZ    NOT NULL
);

CREATE UNIQUE INDEX uq_devices_serial ON devices (serial_number);
CREATE INDEX idx_devices_status ON devices (status);

CREATE TABLE device_assignments
(
    id                   BIGSERIAL PRIMARY KEY,
    customer_id          BIGINT         NOT NULL REFERENCES customers (id),
    device_id            BIGINT         NOT NULL REFERENCES devices (id),
    assigned_at          TIMESTAMPTZ    NOT NULL,
    released_at          TIMESTAMPTZ,
    total_cost           NUMERIC(14, 2) NOT NULL,
    installment_amount   NUMERIC(14, 2) NOT NULL,
    payment_plan         VARCHAR(20)    NOT NULL,
    grace_days_after_due INT            NOT NULL,
    amount_paid          NUMERIC(14, 2) NOT NULL DEFAULT 0,
    remaining_balance    NUMERIC(14, 2) NOT NULL,
    next_due_date        DATE           NOT NULL,
    locked_at            TIMESTAMPTZ,
    created_at           TIMESTAMPTZ    NOT NULL,
    updated_at           TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_assignments_customer ON device_assignments (customer_id);
CREATE INDEX idx_assignments_device ON device_assignments (device_id);
CREATE INDEX idx_assignments_next_due ON device_assignments (next_due_date);
CREATE INDEX idx_assignments_released ON device_assignments (released_at);

CREATE TABLE payments
(
    id                   BIGSERIAL PRIMARY KEY,
    customer_id          BIGINT         NOT NULL REFERENCES customers (id),
    device_assignment_id BIGINT         NOT NULL REFERENCES device_assignments (id),
    amount               NUMERIC(14, 2) NOT NULL,
    paid_at              TIMESTAMPTZ    NOT NULL,
    status               VARCHAR(20)    NOT NULL,
    idempotency_key      VARCHAR(128)   NOT NULL,
    gateway_reference    VARCHAR(128),
    failure_reason       VARCHAR(512),
    created_at           TIMESTAMPTZ    NOT NULL,
    updated_at           TIMESTAMPTZ    NOT NULL
);

CREATE UNIQUE INDEX uq_payments_idempotency ON payments (idempotency_key);
CREATE INDEX idx_payments_customer_paid ON payments (customer_id, paid_at DESC);
CREATE INDEX idx_payments_assignment ON payments (device_assignment_id);
