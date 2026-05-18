package org.example.service;

import org.example.domain.*;
import org.example.domain.enums.AccountType;
import org.example.exception.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    public AccountService() {
    }

    public void openAccount(User user, AccountType type) {
        BankAccount newAccount;
        if (type == AccountType.DEBIT) {
            newAccount = new DebitAccount(user.getLogin(), 0);
        } else if (type == AccountType.CREDIT) {
            newAccount = new CreditAccount(user.getLogin(), 20000);
        } else {
            throw new IllegalArgumentException("Unknown account type");
        }
        user.addAccount(newAccount);
    }

    public void deposit(BankAccount account, long amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }
        account.deposit(amount);
    }

    public void withdraw(BankAccount account, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }
        boolean success = account.withdraw(amount);
        if (!success) {
            throw new NotEnoughMoneyException("Not enough funds (including credit line)");
        }
    }

    public void transfer(BankAccount fromAccount, BankAccount toAccount, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be positive");
        }
        boolean withdrawn = fromAccount.withdraw(amount);
        if (!withdrawn) {
            throw new NotEnoughMoneyException("Insufficient funds on source account");
        }
        toAccount.deposit(amount);
    }

    public long getTotalAvailableBalance(List<? extends BankAccount> accounts) {
        long total = 0;
        for (BankAccount acc : accounts) {
            total += acc.getAvailableFunds();
        }
        return total;
    }
}