package org.example.domain;

import org.example.domain.enums.AccountType;

public abstract class BankAccount {

    private Long id;
    private Long userId;
    private String ownerName;
    protected long balance;

    public BankAccount(Long userId, String ownerName, long initialBalance) {
        this.userId = userId;
        this.ownerName = ownerName;
        this.balance = initialBalance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void deposit(long amount) {
        balance += amount;
    }

    public abstract boolean withdraw(long amount);

    public long getBalance() {
        return balance;
    }

    public abstract AccountType getAccountType();

    public abstract long getAvailableFunds();
}