-- Mirrors the catalog seed SKUs/stock (catalog V2). Inventory owns stock from Phase 2.
INSERT INTO inventory_items (sku, product_name, available_quantity, reserved_quantity, updated_at) VALUES
('LAP-AERO-14', 'Aero 14 Creator Laptop', 18, 0, NOW()),
('AUD-PULSE-X', 'Pulse X Noise-Cancelling Headphones', 42, 0, NOW()),
('ACC-KEY-75', 'Tactile 75 Mechanical Keyboard', 65, 0, NOW()),
('ACC-MON-27', 'Vision 27 4K Monitor', 24, 0, NOW()),
('WEAR-FIT-S2', 'Fit S2 Smart Watch', 80, 0, NOW()),
('AUD-ORBIT', 'Orbit Room Speaker', 31, 0, NOW()),
('ACC-MOUSE-PRO', 'Precision Pro Wireless Mouse', 120, 0, NOW()),
('LAP-STUDY-15', 'Study 15 Everyday Laptop', 27, 0, NOW())
ON CONFLICT (sku) DO NOTHING;
