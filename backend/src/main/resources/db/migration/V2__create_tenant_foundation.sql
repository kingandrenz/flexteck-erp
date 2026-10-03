CREATE TABLE tenants (
    id UUID                 NOT NULL,
    name VARCHAR(150)       NOT NULL,
    code VARCHAR(50)        NOT NULL,
    legal_name VARCHAR(200) NOT NULL,
    industry VARCHAR(50)    NOT NULL,
    status VARCHAR(50)      NOT NULL,
    base_currency VARCHAR(3)   NOT NULL,
    timezone VARCHAR(100)   NOT NULL,

    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT pk_tenants
        PRIMARY KEY (ID),

    CONSTRAINT uq_tenants_code
        UNIQUE (code),

    CONSTRAINT ck_tenants_code_uppercase
        CHECK (CODE = UPPER(code)),

    CONSTRAINT ck_tenants_base_currency_uppercase
        CHECK (base_currency = UPPER(base_currency))
);


CREATE INDEX idx_tenants_status
    ON tenants (status);

CREATE INDEX idx_tenants_industry
    ON tenants (industry);