CREATE TABLE carts (
    id UUID PRIMARY KEY,
    owner_id VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE cart_items (
    id UUID PRIMARY KEY,
    cart_id UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    sku VARCHAR(60) NOT NULL,
    product_name VARCHAR(180) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    quantity INT NOT NULL CHECK (quantity BETWEEN 1 AND 99),
    UNIQUE (cart_id, sku)
);
