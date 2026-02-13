package com.monnet.wallet.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Wallet Aggregate Root - Rich Domain Model
 * Encapsulates wallet business logic and invariants
 */
public class Wallet {
    
    private final UUID id;
    private final UUID clientId;
    private BigDecimal balance;
    private Instant lastUpdate;

    private Wallet(UUID id, UUID clientId, BigDecimal balance, Instant lastUpdate) {
        this.id = id;
        this.clientId = clientId;
        this.balance = balance;
        this.lastUpdate = lastUpdate;
    }

    /**
     * Factory method to create wallet from existing data
     */
    public static Wallet reconstitute(UUID id, UUID clientId, BigDecimal balance, Instant lastUpdate) {
        return new Wallet(id, clientId, balance, lastUpdate);
    }

    /**
     * Business rule: Debit amount from wallet
     * Throws exception if insufficient balance
     */
    public void debit(BigDecimal amount) {
        validateDebitRules(amount);
        
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance. Available: %s, Required: %s", balance, amount)
            );
        }
        
        this.balance = balance.subtract(amount);
        this.lastUpdate = Instant.now();
    }

    /**
     * Business rule: Credit amount to wallet
     */
    public void credit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        
        this.balance = balance.add(amount);
        this.lastUpdate = Instant.now();
    }

    /**
     * Business rule: Check if wallet has sufficient balance
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    /**
     * Validation rules for debit operation
     */
    private void validateDebitRules(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        
        // Business rule: Minimum balance after debit
        BigDecimal minimumBalance = BigDecimal.ZERO;
        if (balance.subtract(amount).compareTo(minimumBalance) < 0) {
            throw new InsufficientBalanceException("Operation would result in negative balance");
        }
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public UUID getClientId() {
        return clientId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Instant getLastUpdate() {
        return lastUpdate;
    }

    @Override
    public String toString() {
        return String.format("Wallet[id=%s, clientId=%s, balance=%s]", id, clientId, balance);
    }
}
