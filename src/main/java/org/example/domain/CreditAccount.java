package org.example.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.domain.enums.AccountType;

@Entity
@DiscriminatorValue("CREDIT")
public class CreditAccount extends BankAccount {

    @Column
    private long creditLine;

    public CreditAccount() {
    }

    public CreditAccount(User user, String ownerName, long creditLine) {
        super(user, ownerName, 0);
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

    public void setCreditLine(long creditLine) {
        this.creditLine = creditLine;
    }
}