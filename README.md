# monnet-challenge

Plataforma de pagos regionales con arquitectura de microservicios, eventos y Saga por coreografía. En este flujo, **primero se valida el saldo en wallet-service** antes de confirmar el pago.

## Resumen

- **Gateway** con rate limiting en Redis.
- **Payment-service** orquesta el pago, aplica idempotencia y publica eventos.
- **Wallet-service** valida saldo, debita y confirma/rechaza.
- **Notification-service** escucha confirmaciones y simula un webhook.
- **Kafka** como backbone de eventos.

## Arquitectura (alto nivel)

```mermaid
flowchart LR
	client[Cliente] --> gateway[Gateway
	Rate Limit + JWT]
	gateway --> payment[Payment Service
	WebFlux + R2DBC + Redis]
	payment -->|payment.created| kafka[(Kafka)]
	kafka --> wallet[Wallet Service
	Ledger + R2DBC]
	wallet -->|payment.confirmed / rejected| kafka
	kafka --> payment
	kafka --> notification[Notification Service]
	payment --> db1[(payment_db)]
	wallet --> db2[(wallet_db)]
	gateway --> redis[(Redis)]
	payment --> redis
```

## Saga por Coreografía (flujo de negocio)

```mermaid
sequenceDiagram
	participant C as Cliente
	participant G as Gateway
	participant P as Payment Service
	participant K as Kafka
	participant W as Wallet Service
	participant N as Notification

	C->>G: POST /api/v1/payments
	G->>P: Reenvía solicitud
	P->>P: Idempotencia en Redis (SETNX)
	P->>P: Guarda pago PENDING en payment_db
	P->>K: payment.created
	K->>W: payment.created
	W->>W: Valida saldo en wallet_db
	alt saldo suficiente
		W->>W: Debita + registra transacción
		W->>K: payment.confirmed
	else saldo insuficiente
		W->>K: payment.rejected
	end
	K->>P: payment.confirmed/rejected
	P->>P: Actualiza status (SUCCESS/FAILED)
	K->>N: payment.confirmed
	N->>N: Simula webhook
```

## Servicios

- **gateway-service** (8080): rate limiting, enruta a payment-service.
- **payment-service** (8081): idempotencia, persistencia, publisher/consumer Kafka.
- **wallet-service** (8082): ledger, consumo de `payment.created`, confirm/reject.
- **notification-service** (8090): consumidor de `payment.confirmed`.
- **kafka-ui** (8084), **fx-mock** (8083), **postgres** (5432), **redis** (6379).

## Tópicos Kafka

- `payment.created`
- `payment.confirmed`
- `payment.rejected`

## Ejecución

```bash
docker compose up -d --build
```

## Swagger general

- http://localhost:8080/swagger-ui.html

## Ejemplo de pago (curl)

```bash
curl -X POST http://localhost:8080/api/v1/payments \
	-H "Content-Type: application/json" \
	-H "X-Client-Id: 550e8400-e29b-41d4-a716-446655440000" \
	-d "{\"idempotencyKey\":\"idem-002\",\"amount\":100.00,\"currency\":\"USD\",\"destinationAccount\":\"dest-acc\",\"clientId\":\"550e8400-e29b-41d4-a716-446655440000\"}"
```

## Verificación

- Kafka UI: http://localhost:8084
- FX Mock: http://localhost:8083
- Postgres:
	```sql
	SELECT * FROM payments;
	SELECT * FROM wallets;
	SELECT * FROM wallet_transactions;
	```

## Notas de diseño

- **Idempotencia**: Redis + constraint único en DB.
- **Consistencia eventual**: Saga por eventos con Kafka.
- **Clean Architecture**: dominio aislado, puertos y adaptadores.
