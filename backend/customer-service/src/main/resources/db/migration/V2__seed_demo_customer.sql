INSERT INTO customers (id, external_auth_id, first_name, last_name, email, phone, status, created_at, updated_at)
VALUES ('30000000-0000-4000-8000-000000000001', NULL, 'Demo', 'Customer', 'demo@techstore.example', '+91-9000000000', 'ACTIVE', NOW(), NOW())
ON CONFLICT (email) DO NOTHING;

INSERT INTO customer_addresses (id, customer_id, label, line1, line2, city, state, postal_code, country_code, default_address)
VALUES ('40000000-0000-4000-8000-000000000001', '30000000-0000-4000-8000-000000000001', 'Home', 'Demo Street', NULL, 'Chennai', 'Tamil Nadu', '600001', 'IN', TRUE)
ON CONFLICT (id) DO NOTHING;
