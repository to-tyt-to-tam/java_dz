package org.example.domain;

import org.example.domain.enums.AccountType;

public class CreditAccount extends BankAccount {

    private final long creditLine;

    public CreditAccount(Long userId, String ownerName, long creditLine) {
        super(userId, ownerName, 0);
        this.creditLine = creditLine;
    }

    @Override
    public boolean withdraw(long amount) {
        if (amount > 0 && (balance - amount) >= -creditLine) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.CREDIT;
    }

    @Override
    public long getAvailableFunds() {
        return balance + creditLine;
    }

    public long getCreditLine() {
        return creditLine;
    }
}