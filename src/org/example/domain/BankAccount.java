package org.example.domain;

import org.example.domain.enums.AccountType;

public abstract class BankAccount {
    protected String ownerName;
    protected long balance;

    public BankAccount(String ownerName, long initialBalance) {
        this.ownerName = ownerName;
        this.balance = initialBalance;
    }

    public void deposit(long amount) {
            balance += amount;
    }

    public abstract boolean withdraw(long amount); // разные правила для дебета и кредита

    public long getBalance() {
        return balance;
    }
    public abstract AccountType getAccountType();
    public abstract long getAvailableFunds();
}
// v.2