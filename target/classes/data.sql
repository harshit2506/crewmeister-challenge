INSERT INTO CURRENCIES (code, description) VALUES
('AUD', 'AUD'),
('BGN', 'BGN'),
('BRL', 'BRL'),
('CAD', 'CAD'),
('CHF', 'CHF'),
('CNY', 'CNY'),
('CYP', 'CYP'),
('CZK', 'CZK'),
('DKK', 'DKK'),
('EEK', 'EEK'),
('GBP', 'GBP'),
('GRD', 'GRD'),
('HKD', 'HKD'),
('HRK', 'HRK'),
('HUF', 'HUF'),
('IDR', 'IDR'),
('ILS', 'ILS'),
('INR', 'INR'),
('ISK', 'ISK'),
('JPY', 'JPY'),
('KRW', 'KRW'),
('LTL', 'LTL'),
('LVL', 'LVL'),
('MTL', 'MTL'),
('MXN', 'MXN'),
('MYR', 'MYR'),
('NOK', 'NOK'),
('NZD', 'NZD'),
('PHP', 'PHP'),
('PLN', 'PLN'),
('ROL', 'ROL'),
('RON', 'RON'),
('RUB', 'RUB'),
('SEK', 'SEK'),
('SGD', 'SGD'),
('SIT', 'SIT'),
('SKK', 'SKK'),
('THB', 'THB'),
('TRL', 'TRL'),
('TRY', 'TRY'),
('USD', 'USD'),
('ZAR', 'ZAR');

INSERT INTO exchange_rates (
    base_currency,
    target_currency,
    rate_date,
    exchange_rate,
    created_at,
    updated_at,
    created_by,
    updated_by
)
VALUES
('EUR', 'INR', DATE '2026-02-04', 89.123400, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'),
('EUR', 'INR', DATE '2026-02-06', 89.456700, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM'),
('EUR', 'INR', DATE '2026-02-07', 89.789100, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM');

WITH RECURSIVE dates(rate_date) AS (
    SELECT DATE '2026-01-01'
    UNION ALL
    SELECT DATEADD('DAY', 1, rate_date)
    FROM dates
    WHERE rate_date < '2026-02-09'
)
MERGE INTO exchange_rates f
USING (
    SELECT
        'EUR' AS base_currency,
        c.code AS target_currency,
        d.rate_date,
        ROUND(1 + RAND(), 6) AS exchange_rate
    FROM currencies c
    CROSS JOIN dates d
) s
ON (
    f.base_currency   = s.base_currency AND
    f.target_currency = s.target_currency AND
    f.rate_date       = s.rate_date
)
WHEN NOT MATCHED THEN
    INSERT (
        base_currency,
        target_currency,
        rate_date,
        exchange_rate,
        created_at,
	    updated_at,
	    created_by,
	    updated_by
    )
    VALUES (
        s.base_currency,
        s.target_currency,
        s.rate_date,
        s.exchange_rate,
	    CURRENT_TIMESTAMP,
	    CURRENT_TIMESTAMP,
	    'SYSTEM',
	    'SYSTEM'
    );