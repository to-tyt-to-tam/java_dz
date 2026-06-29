package org.example.service;

import org.example.domain.*;
import org.example.domain.enums.AccountType;
import org.example.dto.request.CreateAccountRequest;
import org.example.dto.response.*;
import org.example.exception.*;
import org.example.repository.AccountRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AccountResponse openAccount(Long userId, CreateAccountRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        AccountType type;
        try {
            String typeStr = request.getType();
            if (typeStr == null || typeStr.isBlank()) {
                throw new IllegalArgumentException("Account type must be specified");
            }
            type = AccountType.valueOf(typeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown account type: " + request.getType());
        }

        BankAccount account;
        if (type == AccountType.DEBIT) {
            account = new DebitAccount(user, "user" + userId, 0);
        } else {
            account = new CreditAccount(user, "user" + userId, 20000);
        }
        account = accountRepository.save(account);
        return toAccountResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        return accountRepository.findAllByUserId(userId).stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long accountId) {
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse deposit(Long accountId, long amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Amount must be positive");
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        account.deposit(amount);
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse withdraw(Long accountId, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) throw new InvalidAmountException("Amount must be positive");
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        if (!account.withdraw(amount)) {
            throw new NotEnoughMoneyException("Not enough funds");
        }
        return toAccountResponse(account);
    }

    @Transactional
    public TransferResponse transfer(Long fromAccountId, Long toAccountId, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) throw new InvalidAmountException("Transfer amount must be positive");
        BankAccount from = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Source account not found"));
        BankAccount to = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Target account not found"));

        if (!from.withdraw(amount)) {
            throw new NotEnoughMoneyException("Insufficient funds on source account");
        }
        to.deposit(amount);
        return new TransferResponse(fromAccountId, toAccountId, amount, "SUCCESS");
    }

    @Transactional(readOnly = true)
    public SummaryResponse getAccountsSummary(Long userId) {
        List<BankAccount> accounts = accountRepository.findAllByUserId(userId);
        long totalBalance = accounts.stream().mapToLong(BankAccount::getBalance).sum();
        long totalAvailable = accounts.stream().mapToLong(BankAccount::getAvailableFunds).sum();
        return new SummaryResponse(userId, totalBalance, totalAvailable, accounts.size());
    }

    // Метод для проверки владельца счёта (используется в @PreAuthorize)
    @Transactional(readOnly = true)
    public boolean isOwner(Long accountId, Long userId) {
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
        return account.getUser().getId().equals(userId);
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