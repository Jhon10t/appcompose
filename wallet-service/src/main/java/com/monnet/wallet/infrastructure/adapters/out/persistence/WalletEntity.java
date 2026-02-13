package com.monnet.wallet.infrastructure.adapters.out.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("wallets")
public class WalletEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column("client_id")
    private UUID clientId;

    private BigDecimal balance;

    @Column("last_update")
    private Instant lastUpdate;

    @Transient
    private boolean newRecord = false;

    public WalletEntity() {
    }

    public WalletEntity(UUID id, UUID clientId, BigDecimal balance, Instant lastUpdate) {
        this.id = id;
        this.clientId = clientId;
        this.balance = balance;
        this.lastUpdate = lastUpdate;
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

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Instant getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(Instant lastUpdate) {
        this.lastUpdate = lastUpdate;
    }
}
