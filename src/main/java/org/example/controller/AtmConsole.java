package org.example.controller;

import org.example.domain.*;
import org.example.domain.enums.AccountType;
import org.example.domain.enums.Denomination;
import org.example.service.AccountService;
import org.example.service.UserService;
import org.example.exception.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;


@Component
public class AtmConsole {
    private final UserService userService;
    private final AccountService accountService;
    private final Scanner scanner;
    private User currentUser;


    public AtmConsole(UserService userService, AccountService accountService, Scanner scanner) {
        this.userService = userService;
        this.accountService = accountService;
        this.scanner = scanner;
    }


    public void start() {

        while (currentUser == null) {
            System.out.println("\n=== Welcome to ATM System ===");
            System.out.println("1. Sign in");
            System.out.println("2. Sign up");
            System.out.print("Choose option: ");

            int choice = readInt();

            switch (choice) {
                case 1 -> {
                    System.out.print("Login: ");
                    String login = scanner.nextLine();
                    System.out.print("Password: ");
                    String password = scanner.nextLine();
                    try {
                        currentUser = userService.authenticate(login, password);
                        System.out.println("Login successful! Welcome, " + login + ".");
                    } catch (UserLoginNotFoundException | InvalidPasswordException e) {
                        System.out.println("Authentication failed: " + e.getMessage());
                    }
                }
                case 2 -> {
                    System.out.print("Choose login: ");
                    String login = scanner.nextLine();
                    System.out.print("Choose password: ");
                    String password = scanner.nextLine();
                    try {
                        userService.register(login, password);
                        System.out.println("Registration successful! You can now sign in.");
                    } catch (UserAlreadyExistsException | InvalidLoginOrPasswordException e) {
                        System.out.println("Registration failed: " + e.getMessage());
                    }
                }
                default -> System.out.println("Invalid option. Please enter 1 or 2.");
            }
        }

        showMenu();
    }

    private void showMenu() {
        int choice;
        do {
            System.out.println("\n=== ATM Menu for " + currentUser.getLogin() + " ===");
            System.out.println("1. Check balance (all accounts)");
            System.out.println("2. Deposit money");
            System.out.println("3. Withdraw money");
            System.out.println("4. Open new account");
            System.out.println("5. Transfer money between accounts");
            System.out.println("6. Exit");
            System.out.print("Choose option: ");

            choice = readInt();
            switch (choice) {
                case 1 -> checkBalance();
                case 2 -> deposit();
                case 3 -> withdraw();
                case 4 -> openAccount();
                case 5 -> transfer();
                case 6 -> System.out.println("Goodbye, " + currentUser.getLogin() + "!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 6);
    }

    private void checkBalance() {
        List<BankAccount> accounts = currentUser.getAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You have no accounts. Please open an account first.");
            return;
        }

        System.out.println("\n--- Your accounts ---");
        for (BankAccount acc : accounts) {
            String type = acc.getAccountType() == AccountType.DEBIT ? "Debit" : "Credit";
            long available = acc.getAvailableFunds();
            long currentBalance = acc.getBalance();
            System.out.printf("%s account: balance = %d, available = %d%n", type, currentBalance, available);
        }
        long totalAvailable = accountService.getTotalAvailableBalance(accounts);
        System.out.println("Total available funds across all accounts: " + totalAvailable);
    }

    private void deposit() {
        BankAccount account = chooseAccount("deposit to");
        if (account == null) return;

        System.out.print("Enter amount to deposit: ");
        long amount = readLong();
        try {
            accountService.deposit(account, amount);
            System.out.println("Deposit successful. New balance: " + account.getBalance());
        } catch (InvalidAmountException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void withdraw() {
        BankAccount account = chooseAccount("withdraw from");
        if (account == null) return;

        System.out.print("Enter amount to withdraw: ");
        long amount = readLong();
        try {
            accountService.withdraw(account, amount);
            System.out.println("Withdrawal successful.");
            dispenseMoney(amount);
            System.out.println("New balance: " + account.getBalance());
        } catch (InvalidAmountException | NotEnoughMoneyException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void openAccount() {
        System.out.println("Select account type:");
        System.out.println("1. Debit account");
        System.out.println("2. Credit account");
        int typeChoice = readInt();
        AccountType type;
        if (typeChoice == 1) {
            type = AccountType.DEBIT;
        } else if (typeChoice == 2) {
            type = AccountType.CREDIT;
        } else {
            System.out.println("Invalid choice.");
            return;
        }

        try {
            accountService.openAccount(currentUser, type);
            System.out.println("Account opened successfully.");
        } catch (Exception e) {
            System.out.println("Failed to open account: " + e.getMessage());
        }
    }

    private void transfer() {
        List<BankAccount> accounts = currentUser.getAccounts();
        if (accounts.size() < 2) {
            System.out.println("You need at least two accounts to make a transfer.");
            return;
        }

        System.out.println("Select source account:");
        BankAccount from = chooseAccount("transfer from");
        if (from == null) return;
        System.out.println("Select destination account:");
        BankAccount to = chooseAccount("transfer to");
        if (to == null) return;
        if (from.equals(to)) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }

        System.out.print("Enter amount to transfer: ");
        long amount = readLong();
        try {
            accountService.transfer(from, to, amount);
            System.out.println("Transfer successful.");
        } catch (InvalidAmountException | NotEnoughMoneyException e) {
            System.out.println("Transfer error: " + e.getMessage());
        }
    }

    private BankAccount chooseAccount(String action) {
        List<BankAccount> accounts = currentUser.getAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts available. Please open an account first.");
            return null;
        }
        System.out.println("Select account to " + action + ":");
        for (int i = 0; i < accounts.size(); i++) {
            BankAccount acc = accounts.get(i);
            String type = acc.getAccountType() == AccountType.DEBIT ? "Debit" : "Credit";
            System.out.println((i + 1) + ". " + type + " account (balance: " + acc.getBalance() + ")");
        }
        int idx = readInt() - 1;
        if (idx >= 0 && idx < accounts.size()) {
            return accounts.get(idx);
        } else {
            System.out.println("Invalid selection.");
            return null;
        }
    }

    private void dispenseMoney(long amount) {
        System.out.println("Dispensing cash:");
        Denomination[] denominations = Denomination.values();
        for (Denomination denom : denominations) {
            int count = (int) (amount / denom.getValue());
            if (count > 0) {
                System.out.println(denom.getValue() + " x " + count);
                amount %= denom.getValue();
            }
        }
    }

    private int readInt() {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private long readLong() {
        while (!scanner.hasNextLong()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        long value = scanner.nextLong();
        scanner.nextLine();
        return value;
    }
}
