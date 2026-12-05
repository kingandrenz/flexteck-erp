CREATE TABLE branches (
    id             UUID             NOT NULL,
    tenant_id      UUID             NOT NULL,
    name           VARCHAR(150)     NOT NULL,
    code           VARCHAR(50)      NOT NULL,

    branch_type    Varchar(30)      NOT NULL,
    status         Varchar(30)      NOT NULL,

    address_line_1 VARCHAR(200),
    address_line_2 VARCHAR(200),
    city           VARCHAR(100),
    state_province VARCHAR(100),
    postal_code    VARCHAR(20),

    country_code   VARCHAR(2)       NOT NULL,
    timezone       VARCHAR(100),

    created_at     TIMESTAMPTZ      NOT NULL,
    updated_at     TIMESTAMPTZ      NOT NULL,
    version        BIGINT           NOT NULL DEFAULT 0,

    CONSTRAINT pk_branches
        PRIMARY KEY(id),
    
    CONSTRAINT fk_branches_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES  tenants(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_branches_tenant_code
        UNIQUE (tenant_id, code),

    CONSTRAINT ck_branches_code_uppercase
        CHECK (code = UPPER(code)),

    CONSTRAINT ck_branches_country_code
        CHECK (country_code ~ '^[A-z]{2}$'),

    CONSTRAINT ch_branches_type
        CHECK(branch_type IN (
            'HEAD_OFFICE',
            'OUTLET',
            'OTHER'
        )
      ),

    CONSTRAINT ck_branches_status
        CHECK (status IN (
            'ACTIVE',
            'INACTIVE',
            'CLOSED'
        )),

    
    CONSTRAINT ch_branches_timezone
        CHECK (
            timezone IS NULL OR BTRIM(timezone) <> ''
        )

);

CREATE INDEX idx_branches_tenant_status
    ON branches (tenant_id, status);

CREATE INDEX idx_branches_tenant_name
    on branches (tenant_id, name);
