package org.example.service;

import org.example.domain.*;
import org.example.domain.enums.AccountType;
import org.example.dto.request.CreateAccountRequest;
import org.example.dto.response.*;
import org.example.exception.*;
import org.example.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse openAccount(Long userId, CreateAccountRequest request) {
        AccountType type;
        try {
            type = AccountType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown account type: " + request.getType());
        }
        BankAccount account;
        if (type == AccountType.DEBIT) {
            account = new DebitAccount(userId, "user" + userId, 0);
        } else {
            account = new CreditAccount(userId, "user" + userId, 20000);
        }
        account = accountRepository.save(account);
        return toAccountResponse(account);
    }

    public List<AccountResponse> getAccountsByUserId(Long userId) {
        return accountRepository.findAllByUserId(userId).stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }

    public AccountResponse getAccountById(Long accountId) {
        BankAccount account = accountRepository.findById(accountId);
        if (account == null) {
            throw new AccountNotFoundException("Account not found with id: " + accountId);
        }
        return toAccountResponse(account);
    }

    public AccountResponse deposit(Long accountId, long amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Amount must be positive");
        BankAccount account = accountRepository.findById(accountId);
        if (account == null) throw new AccountNotFoundException("Account not found");
        account.deposit(amount);
        return toAccountResponse(account);
    }

    public AccountResponse withdraw(Long accountId, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) throw new InvalidAmountException("Amount must be positive");
        BankAccount account = accountRepository.findById(accountId);
        if (account == null) throw new AccountNotFoundException("Account not found");
        if (!account.withdraw(amount)) {
            throw new NotEnoughMoneyException("Not enough funds");
        }
        return toAccountResponse(account);
    }

    public TransferResponse transfer(Long fromAccountId, Long toAccountId, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive");
        BankAccount from = accountRepository.findById(fromAccountId);
        BankAccount to = accountRepository.findById(toAccountId);
        if (from == null || to == null) {
            throw new AccountNotFoundException("One or both accounts not found");
        }
        if (!from.withdraw(amount)) {
            throw new NotEnoughMoneyException("Insufficient funds on source account");
        }
        to.deposit(amount);
        return new TransferResponse(fromAccountId, toAccountId, amount, "SUCCESS");
    }

    public SummaryResponse getAccountsSummary(Long userId) {
        List<BankAccount> accounts = accountRepository.findAllByUserId(userId);
        long totalBalance = accounts.stream().mapToLong(BankAccount::getBalance).sum();
        long totalAvailable = accounts.stream().mapToLong(BankAccount::getAvailableFunds).sum();
        return new SummaryResponse(userId, totalBalance, totalAvailable, accounts.size());
    }

    private AccountResponse toAccountResponse(BankAccount account) {
        Long creditLine = null;
        if (account instanceof CreditAccount) {
            creditLine = ((CreditAccount) account).getCreditLine();
        }
        return new AccountResponse(account.getId(),
                account.getAccountType().name(),
                account.getBalance(),
                creditLine,
                account.getAvailableFunds());
    }

}