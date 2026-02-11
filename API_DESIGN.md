---

# Exchange Rate Service

A production-ready backend service that provides **EUR-based foreign exchange (FX) rates** with deterministic reads, strong consistency, and a clear separation between read and ingestion paths.

---

## Problem Statement

The service exposes APIs to support the following use cases:

* Retrieve a list of all available currencies
* Retrieve all EUR-FX exchange rates across all available dates
* Retrieve the EUR-FX exchange rate for a specific date
* Convert a foreign currency amount to EUR for a specific date

---

## 1. All Available Currencies

This service exposes an endpoint to retrieve all supported currencies with pagination.

Currency data is stored in a dedicated database table that is populated during **application startup** using a predefined SQL script. The external provider does not offer an endpoint to fetch all supported currencies, which makes maintaining a local reference table necessary.

Pagination requires database interaction; however, due to the low-volatility nature of currency metadata, responses can be cached with a **24-hour TTL**.

### Limitations

* The earliest available date per currency could be exposed in the future.
  While this information can be partially derived using wildcard queries to the provider, incomplete coverage across currencies prevented its implementation.

---

## 2. High-Level Architecture for FX APIs

Client
→ API Layer (Spring Boot)
→ Cache (read-through)
→ Database (source of truth)

Scheduled Jobs / Batch Pipelines
→ Bundesbank API
→ Database
→ Cache eviction / refresh

**Key principle:**
Client read requests never trigger external API calls.
Exchange rate data is published once per day and is pulled asynchronously from the provider.

---

## 3. Read Path Design for Exchange Rates

### Read Flow

1. API request arrives

2. Cache lookup using a composite key:

   ```
   baseCurrency + targetCurrency + requestedDate
   ```

3. On cache miss:

   * Query the database for the **latest rate less than or equal to the requested date**

4. Cache the resolved result

5. Return the response

6. Single API Endpoint to return the latest rate converted to EUROS.

This design guarantees:

* Predictable latency
* Deterministic results
* No dependency on third-party availability during reads

---

## 4. Why No API Fallback on Reads

External providers (for example, Bundesbank) may not publish the current day’s rates until later in the day.

Calling the API during read requests would lead to:

* Cache misses
* Database misses
* API misses
* Ambiguous and non-deterministic responses

**Decision:**
Only already-ingested data is served to clients.

---

## 5. Caching Strategy

### Why Cache

* FX data is read-heavy and write-light
* Repeated access to the same currency pairs
* Cache significantly reduces database load

### Approaches Considered

* **Database only**
  Higher latency and unnecessary database pressure, as rates do not change throughout the day.

* **API on demand**
  Non-deterministic and brittle, leading to unnecessary retry and fallback loops.

* **Cache only**
  No durable source of truth; unsuitable for financial data.

* **Write-through cache**
  Adds complexity when serving historical and date-based queries.

### Final Choice

* Read-through cache
* Cache populated only after database lookup
* Cache entries represent resolved business responses

---

## 6. Database Choice

The current implementation uses **H2** for simplicity.
In a production environment, **PostgreSQL** would be the preferred choice for scalability and reliability.

### PostgreSQL as Source of Truth

PostgreSQL was selected because it provides:

* Strong consistency guarantees
* Excellent support for ordered and date-based queries
* Mature indexing and operational tooling
* Reliability expected for financial data

### Core Query Pattern

```sql
SELECT *
FROM exchange_rates
WHERE base_currency = ?
  AND target_currency = ?
  AND rate_date <= ?
ORDER BY rate_date DESC
LIMIT 1;
```

---

## 7. Schema Overview

```
exchange_rates
--------------
id (UUID)
base_currency
target_currency
rate_date
rate
created_at
updated_at
created_by
updated_by
```

**Indexes**

* `(base_currency, target_currency, rate_date DESC)`

---

## 8. Ingestion Strategy

Read and write responsibilities are strictly separated.

* **Read path:** Cache and database only
* **Write path:** Scheduled ingestion jobs

This prevents:

* Unpredictable read latency
* Third-party outages from affecting clients
* Complex fallback logic in request flows

---

## 9. Initial Data Load

A one-time bootstrap pipeline loads historical EUR-FX data from the external provider into the database.

The first available date varies across currencies and must be ingested in batches. This was not in scope for the main implementation; for demonstration purposes, a SQL script is used to load data into the H2 database at startup.

Fetching data on demand for every date and currency combination would be inefficient and require repeated computation to determine the best available rate. An initial data load pipeline avoids this overhead.

This ensures:

* The system starts with meaningful data
* Edge cases with empty databases are minimized
* Read APIs remain simple and efficient

---

## 10. Incremental Daily Ingestion

### Cron-Based Job

* Runs after daily FX publication time (for example, after 3:30pm CET)
* Fetches current day’s exchange rates
* Persists them to the database
* Evicts or refreshes relevant cache entries

On bank holidays, no new data is published. In such cases, the cron job runs but does not update any records. Since read logic always retrieves the latest available rate, clients still receive valid data.

A manual trigger is also available to run the job when required.

Cron scheduling is externalized via configuration:

```yaml
exchange-rate:
  ingestion:
    cron: "0 10 15 * * *"
```

Timezone is explicitly configured to avoid environment-specific issues.

---

## 11. Pagination Strategy for Bulk APIs

Bulk APIs use cursor-based pagination instead of offset-based pagination.
Since, this API wanted bulk responses, this has been configured to return data grouped by each currency. The last currency and 
rate date to be returned as the next cursor for remaining data.

Cursor parameters:

* `lastTargetCurrency`
* `lastRateDate`

Rules:

* Both cursor parameters must be provided together
* Ensures stable ordering and consistent pagination

---

## 12. Error Handling and HTTP Semantics

| Scenario                                     | HTTP Status |
| -------------------------------------------- | ----------- |
| Invalid request parameters                   | 400         |
| Valid request but no exchange rate available | 422         |
| Internal server error                        | 500         |

A **422 Unprocessable Entity** is returned when the request is valid but cannot be fulfilled due to domain constraints.

---

## 13. Scalability Considerations

* Stateless API layer enables horizontal scaling
* Cache reduces hot database paths
* Ingestion jobs can be protected using distributed locks
* PostgreSQL remains the system of record

---

## 14. Future Improvements

* Redis for distributed caching
* Spring Batch for large-scale backfills
* Idempotent ingestion and deduplication
* Monitoring ingestion lag versus publication time
* Add **Authentication** mechanism, especially for the ingestion method, as it cannot be allowed by everyone.
* Authentication and Authorization have not been added in the application, but can be added before production or lower environment movement.
* Ideally adaptor should reside in a separate code repository, and would just expose the interfaces to the using Service.
* The ingestion code would also reside in a different repository, marking separation of concerns.
* In ingestion process, store the raw JSON which is received from the Bundesbank on daily data load cron job. We can use this json as that day's source of truth and maintain a life cycle of this JSON. Updating of data can be done in a single go, and if the process somehow fails, the JSON can be used to again save the record or debug issues.
* A separate CRON job can be created to handle the Public Holidays and skip the daily data load cron in case of a holiday.
* Create beans for database based on profile.

---

## 15. Summary

This service is designed for correctness, predictability, and production reliability.

By separating reads from ingestion, using PostgreSQL as a durable source of truth, introducing a read-through cache, and handling ingestion via scheduled pipelines, the system behaves deterministically even under real-world data publication delays.

---
