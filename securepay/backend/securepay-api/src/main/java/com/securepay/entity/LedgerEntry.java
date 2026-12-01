package com.securepay.entity;

import com.securepay.entity.EntryType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import java.math.BigDecimal;

@Entity
@Table(name="ledger_entries")
public class LedgerEntry{
    // id UUID primary
    @Id
    @Column(name="id", nullable=false, updatable=false)
    private UUID id;

    // sender_wallet UUID not null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="transaction_id", nullable=false)
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="wallet_id", nullable=false)
    private Wallet wallet;

    @Column(name="amount", nullable=false,precision=19, scale=2)
    private BigDecimal amount;

    @Column(name="currency", nullable=false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name="entry_type",nullable = false)
    private EntryType entryType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "balance_after", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    public LedgerEntry(){}

    @PrePersist
    protected void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        Instant now = Instant.now();
        this.createdAt = now;
    }

    public UUID getId() {
        return id;
    }

    public Transaction getTransaction(){
        return transaction;
    }

    public void setTransaction(Transaction transaction){
        this.transaction=transaction;
    }

    public Wallet getWallet(){
        return wallet;
    }

    public void setWallet(Wallet wallet){
        this.wallet=wallet;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
         this.amount=amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency){
        this.currency=currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public EntryType getEntryType() {
        return entryType;
    }
    public void setEntryType(EntryType entryType) {
        this.entryType = entryType;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }
}