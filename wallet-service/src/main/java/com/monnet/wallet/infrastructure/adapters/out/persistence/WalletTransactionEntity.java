package com.monnet.wallet.infrastructure.adapters.out.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("wallet_transactions")
public class WalletTransactionEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column("wallet_id")
    private UUID walletId;

    @Column("transaction_id")
    private UUID transactionId;

    private BigDecimal amount;

    private String type;

    @Column("created_at")
    private Instant createdAt;

    @Transient
    private boolean newRecord = false;

    public WalletTransactionEntity() {
    }

    public WalletTransactionEntity(UUID id, UUID walletId, UUID transactionId, BigDecimal amount, String type,
                                   Instant createdAt) {
        this.id = id;
        this.walletId = walletId;
        this.transactionId = transactionId;
        this.amount = amount;
        this.type = type;
        this.createdAt = createdAt;
    }

    public void markNew() {
        this.newRecord = true;
    }

    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return newRecord;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public void setWalletId(UUID walletId) {
        this.walletId = walletId;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
