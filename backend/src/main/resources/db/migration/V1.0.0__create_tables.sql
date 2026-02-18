-- V1.0.0 - Create inventory management tables

CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    value NUMERIC(12, 2) NOT NULL CHECK (value > 0)
);

CREATE TABLE raw_material (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    stock_quantity NUMERIC(12, 4) NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0)
);

CREATE TABLE product_raw_material (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    raw_material_id BIGINT NOT NULL REFERENCES raw_material(id) ON DELETE RESTRICT,
    required_quantity NUMERIC(12, 4) NOT NULL CHECK (required_quantity > 0),
    CONSTRAINT uk_product_raw_material UNIQUE (product_id, raw_material_id)
);

CREATE INDEX idx_prm_product_id ON product_raw_material(product_id);
CREATE INDEX idx_prm_raw_material_id ON product_raw_material(raw_material_id);
