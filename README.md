# Wallet Service (Spring Boot)

This project is a simple **wallet API**.

What it does
- A user can have **one wallet**.
- You can **create a wallet**, **top-up (add money)**, and **transfer money** to another wallet.
- Auth is done by **Keycloak** (JWT Bearer tokens).
- Data is stored in **PostgreSQL** (Flyway migrations).
- **Redis** is used to store revoked tokens (logout).
- The app exposes **metrics** (Prometheus).

---

## Ports and URLs

- Wallet API: `http://localhost:8082`
- Swagger UI: `http://localhost:8082/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8082/v3/api-docs`

- Actuator (management port): `http://localhost:8083/actuator`
  - Health: `http://localhost:8083/actuator/health`
  - Prometheus: `http://localhost:8083/actuator/prometheus`

- Keycloak: `http://localhost:8080`
  - Admin console (default): username `admin`, password `admin`

- Postgres: `localhost:5432`
- Redis: `localhost:6379`

> Default app port is **8082** and default actuator port is **8083**.

---

## Run the project

### Option 1: Docker Compose (recommended)

Requirements: Docker + Docker Compose

```bash
docker compose up --build
```

This starts:
- Postgres
- Redis
- Keycloak (with the `wallet` realm already imported)
- The wallet app

---

## Get an access token (Keycloak)

Use this curl to get a token:

```bash
curl -X POST "http://localhost:8080/realms/wallet/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=cli" \
  -d "username=bob" \
  -d "password=12345678"
```

In the response, copy `access_token` and use it.

### Create a new user
If you need a new user, create it in the **Keycloak Admin Console**:
- `http://localhost:8080`
---

## Important first step: call `/user/self`

Before you call wallet endpoints, you must call **`GET /user/self`** once.

This creates the user inside the app database (based on your Keycloak user id).

```bash
curl -X GET "http://localhost:8082/user/self" \
  -H "Authorization: Bearer $TOKEN"
```

If you create a new Keycloak user, do this step for that user too.

---

## Main API flow

1) Get token
2) Call `/user/self`
3) Create wallet
4) Top-up
5) Transfer

---

## Idempotency-Key header

All **wallet POST** endpoints require this header:

- `Idempotency-Key: <some unique value>`

Use a random UUID.
If you repeat the same request with the same key, the app returns the same `transactionCode` and does not do the operation twice.

---

## Example requests

### 1) Create wallet

```bash
curl -X POST "http://localhost:8082/wallet" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 2f25d4c5-0f41-4d49-b967-3b08d3c9bb22" \
  -d '{
    "name": "Main wallet",
    "initialAmount": 1000
  }'
```

### 2) Top-up (add money)

```bash
curl -X POST "http://localhost:8082/wallet/top-up" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 7a0e3a31-30cb-4b0c-9a6c-12fb7f3a7a17" \
  -d '{
    "amount": 50
  }'
```

### 3) Transfer

You need the receiver wallet id (`toWalletId`).
This is the wallet **public id** (a UUID). You can get it from the create wallet response of the receiver.

```bash
curl -X POST "http://localhost:8082/wallet/transfer" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 8b2b2c42-b3f2-4f3c-82da-3d7a6d0e0e1d" \
  -d '{
    "toWalletId": "00000000-0000-0000-0000-000000000000",
    "amount": 25
  }'
```

---

## Swagger UI

Open:
- `http://localhost:8082/swagger-ui/index.html`

You can test endpoints here.

---

## Future improvements

Ideas to make the project better:

- Split the **user part** into a separate service (own DB + API).
- Add a **rate limiter** (per user / per IP / per token).
- Move event listeners out of the app:
  - publish events to **Kafka**
  - external consumers read from Kafka (not inside this app)
- Add an **outbox pattern** (so events are not lost if the app crashes).
- Add more read APIs:
  - get wallet info
  - list transactions / ledger
- Improve security:
  - better role mapping from Keycloak
  - add role checks on endpoints
- Add more tests:
  - concurrency tests for transfers
- Add tracing (OpenTelemetry) and structured logs.
- Instead of creating the user only by calling /user/self, we can also listen to Keycloak user creation events and create the user in our system automatically
