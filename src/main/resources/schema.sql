CREATE TABLE IF NOT EXISTS currencies (
    code VARCHAR(3) NOT NULL,
    description VARCHAR(64),
    status VARCHAR(10) NOT NULL DEFAULT 'A',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT pk_supported_currency PRIMARY KEY (code)
);

CREATE TABLE if not exists exchange_rates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    base_currency       CHAR(3) NOT NULL,
    target_currency     CHAR(3) NOT NULL,

    rate_date			 DATE NOT NULL,

    exchange_rate     DECIMAL(19, 6) NOT NULL,

    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),

    CONSTRAINT uq_fx_rate UNIQUE (
        base_currency,
        target_currency,
        rate_date
    )
);
CREATE INDEX idx_forex_cursor
	ON exchange_rates (
    base_currency,
    rate_date,
    target_currency
);