CREATE TABLE customers (
    id UUID PRIMARY KEY,
    external_auth_id VARCHAR(100) UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    phone VARCHAR(30),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE customer_addresses (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    label VARCHAR(60) NOT NULL,
    line1 VARCHAR(250) NOT NULL,
    line2 VARCHAR(250),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country_code VARCHAR(2) NOT NULL,
    default_address BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_customers_email_lower ON customers(LOWER(email));
CREATE INDEX idx_customer_addresses_customer ON customer_addresses(customer_id);
