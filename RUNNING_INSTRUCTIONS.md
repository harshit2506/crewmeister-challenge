# API Run Instructions

This document provides step-by-step instructions to run and test the Currency & Exchange Rate APIs using `curl`.

---

The service is available at:

```
http://localhost:8080
```

You can start the application using:

```bash
./mvnw spring-boot:run
```

or

```bash
mvn spring-boot:run
```

---

## 1. Get All Supported Currencies

Fetch the list of all supported currencies.

```bash
curl --location 'http://localhost:8080/api/v1/currencies'
```

**Expected Result**

* HTTP `200 OK`
* JSON response containing available currency codes

---

## 2. Get Exchange Rate for a Specific Date

Retrieve the EUR → target currency exchange rate for a given date.

```bash
curl --location 'http://localhost:8080/api/v1/exchange-rate?amount=1&targetCurrency=INR&date=2026-02-09'
```

**Query Parameters**

* `amount` (optional): Amount to be converted
* `targetCurrency` (required): ISO 4217 currency code (not EUR)
* `date` (required): Exchange rate date (`YYYY-MM-DD`)

**Expected Result**

* HTTP `200 OK`
* Converted amount and exchange rate details

---

## 3. Bulk Fetch Exchange Rates (Cursor-Based Pagination)

Retrieve exchange rates in bulk using cursor-based pagination.

```bash
curl --location 'http://localhost:8080/api/v1/exchange-rate/bulk?lastTargetCurrency=BGN&lastRateDate=2026-01-09'
```

**Query Parameters**

* `lastTargetCurrency` (optional): Last processed target currency
* `lastRateDate` (optional): Last processed rate date (`YYYY-MM-DD`)

**Expected Result**

* HTTP `200 OK`
* Paginated list of exchange rates starting after the provided cursor

---

## 4. Trigger Manual Exchange Rate Ingestion

Manually trigger ingestion of exchange rates for a specific date.

```bash
curl --location --request POST 'http://localhost:8080/api/v1/exchange-rates/ingest?date=2026-02-10'
```

**Query Parameters**

* `date` (required): Date for which exchange rates should be ingested (`YYYY-MM-DD`)

**Expected Result**

* HTTP `202 Accepted`
* Confirmation of ingestion trigger

---

## Notes

* All validation errors return appropriate HTTP status codes (400 / 422) with structured error responses.
* Dates must follow ISO format: `YYYY-MM-DD`.
* Base currency defaults to `EUR` and cannot be overridden.

---

## Troubleshooting

* Ensure the application is running before executing the commands.
* Check logs for ingestion or validation errors.
* Verify that required data is available for the requested dates.

---
