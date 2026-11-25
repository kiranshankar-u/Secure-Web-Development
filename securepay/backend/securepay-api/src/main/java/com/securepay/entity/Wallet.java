package com.securepay.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import java.time.Instant;
import java.util.UUID;
import java.math.BigDecimal;

@Entity
@Table(name = "wallets")
public class Wallet{
//    Wallet field	Example
//    ID	UUID
//    userID UUID
//    Owner	Customer
//    Balance	500.00
//    Currency	EUR
//    Status	ACTIVE
    @Id
    @Column(name="id", nullable=false, updatable=false)
    private UUID id;

    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;

    @Column(name="balance",nullable = false,precision=19, scale=2)
    private BigDecimal balance;

    @Column(name="currency",nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name="wallet_status",nullable = false)
    private WalletStatus walletStatus;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Wallet(){

    }

    @PrePersist
    protected void onCreate(){
        if(this.id == null){
            this.id =UUID.randomUUID();
        }
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected  void onUpdate(){
        this.updatedAt = Instant.now();
    }

    public UUID getId(){return id;
    }

    public UUID getUserId(){
        return user != null ? user.getId() : null;
    }

    public User getUser(){
        return user;
    }

    public void setUser(User user){
        this.user = user;
    }
    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance){
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency){
        this.currency = currency;
    }

    public WalletStatus getWalletStatus(){
        return walletStatus;
    }

    public void setWalletStatus(WalletStatus walletStatus){
        this.walletStatus = walletStatus;
    }

    public Instant getCreatedAt(){
        return createdAt;
    }

    public Instant getUpdatedAt(){
        return updatedAt;
    }

}