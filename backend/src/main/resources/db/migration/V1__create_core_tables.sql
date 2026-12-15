-- Core data model for Phase 1 (see docs/architecture.md): a product
-- catalogue and the returns recorded against it. Status/condition/route
-- fields are controlled vocabularies validated in the application layer
-- (see domain.ReturnVocabulary), not database enums, so new values can be
-- added without a migration while development is still active.

CREATE TABLE products (
    id                BIGSERIAL PRIMARY KEY,
    product_code      VARCHAR(20)    NOT NULL UNIQUE,
    sku               VARCHAR(20)    NOT NULL UNIQUE,
    name              VARCHAR(255)   NOT NULL,
    category          VARCHAR(100)   NOT NULL,
    brand             VARCHAR(100)   NOT NULL,
    supplier_code     VARCHAR(20)    NOT NULL,
    unit_cost_eur     NUMERIC(10, 2) NOT NULL CHECK (unit_cost_eur >= 0),
    retail_price_eur  NUMERIC(10, 2) NOT NULL CHECK (retail_price_eur >= 0)
);

CREATE TABLE returns (
    id                     BIGSERIAL PRIMARY KEY,
    return_code            VARCHAR(20)    NOT NULL UNIQUE,
    order_code             VARCHAR(20)    NOT NULL,
    customer_code          VARCHAR(20)    NOT NULL,
    product_id             BIGINT         NOT NULL REFERENCES products (id),
    quantity               INTEGER        NOT NULL CHECK (quantity > 0),
    return_reason          VARCHAR(50)    NOT NULL,
    sales_channel          VARCHAR(50)    NOT NULL,
    request_date           DATE           NOT NULL,
    received_date          DATE,
    return_status          VARCHAR(50)    NOT NULL,
    requested_refund_eur   NUMERIC(10, 2) NOT NULL CHECK (requested_refund_eur >= 0),
    currency               VARCHAR(3)     NOT NULL,
    condition_grade        VARCHAR(50)    NOT NULL,
    packaging_condition    VARCHAR(50)    NOT NULL,
    functional_test        VARCHAR(50)    NOT NULL,
    recommended_route      VARCHAR(50)    NOT NULL,
    approved_route         VARCHAR(50),
    approval_status        VARCHAR(50)    NOT NULL,
    recovery_value_eur     NUMERIC(10, 2) CHECK (recovery_value_eur IS NULL OR recovery_value_eur >= 0),
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_returns_product_id ON returns (product_id);
CREATE INDEX idx_returns_return_status ON returns (return_status);
CREATE INDEX idx_returns_return_reason ON returns (return_reason);
CREATE INDEX idx_returns_approved_route ON returns (approved_route);
CREATE INDEX idx_returns_approval_status ON returns (approval_status);
