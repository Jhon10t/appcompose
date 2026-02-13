-- Tabla de saldos (Libro Mayor)
CREATE TABLE IF NOT EXISTS wallets (
    id UUID PRIMARY KEY,
    client_id UUID UNIQUE NOT NULL,
    balance DECIMAL(19,4) NOT NULL DEFAULT 0.0,
    last_update TIMESTAMP NOT NULL
);

-- Tabla de historial (Event Sourcing Ready)
-- Aquí registramos cada movimiento para auditoría inmutable
CREATE TABLE IF NOT EXISTS wallet_transactions (
    id UUID PRIMARY KEY,
    wallet_id UUID REFERENCES wallets(id),
    transaction_id UUID NOT NULL, -- Correlation ID con el payment-service
    amount DECIMAL(19,4) NOT NULL,
    type VARCHAR(10) NOT NULL, -- CREDIT, DEBIT
    created_at TIMESTAMP NOT NULL
);

-- Insert inicial de prueba (Seed Data) para el evaluador
INSERT INTO wallets (id, client_id, balance, last_update)
VALUES ('550e8400-e29b-41d4-a716-446655440000', '550e8400-e29b-41d4-a716-446655440000', 1000.00, NOW())
ON CONFLICT DO NOTHING;
