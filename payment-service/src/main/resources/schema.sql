-- Tabla de transacciones (Orquestador de la SAGA)
CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(255) UNIQUE NOT NULL,
    client_id UUID NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, SUCCESS, FAILED
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Índice para búsquedas rápidas por idempotencia (Performance)
CREATE INDEX IF NOT EXISTS idx_payments_idempotency ON payments(idempotency_key);
