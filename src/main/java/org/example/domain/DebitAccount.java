package org.example.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.domain.enums.AccountType;

@Entity
@DiscriminatorValue("DEBIT")
public class DebitAccount extends BankAccount {

    public DebitAccount() {
    }

    public DebitAccount(User user, String ownerName, long initialBalance) {
        super(user, ownerName, initialBalance);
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