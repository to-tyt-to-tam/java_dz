package org.example.domain;

import org.example.domain.enums.AccountType;

public class DebitAccount extends BankAccount {

    public DebitAccount(Long userId, String ownerName, long initialBalance) {
        super(userId, ownerName, initialBalance);
    }

    @Override
    public boolean withdraw(long amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.DEBIT;
    }

    @Override
    public long getAvailableFunds() {
        return balance;
    }
}