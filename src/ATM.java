import java.util.Scanner;

public class ATM {
    private BankAccount account;
    private Scanner scanner;

    public ATM(BankAccount account) {
        this.account = account;
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {
        int choice;
        do {
            System.out.println("\n--- ATM Menu ---");
            System.out.println("1. Check balance");
            System.out.println("2. Deposit money");
            System.out.println("3. Withdraw money");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    checkBalance();
                    break;
                case 2:
                    depositMoney();
                    break;
                case 3:
                    withdrawMoney();
                    break;
                case 4:
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 4);
        scanner.close();
    }

    private void checkBalance() {
        System.out.println("Your balance: " + account.getBalance());
    }

    private void depositMoney() {
        System.out.print("Enter amount to deposit: ");
        long amount = scanner.nextLong();
        if (amount > 0) {
            account.deposit(amount);
            System.out.println("Deposit successful.");
        } else {
            System.out.println("Amount must be positive.");
        }
    }

    private void withdrawMoney() {
        System.out.print("How much money to withdraw? ");
        long amount = scanner.nextLong();
        if (amount <= 0) {
            System.out.println("Amount must be positive.");
            return;
        }
        if (account.withdraw(amount)) {
            System.out.println("Withdrawal successful.");
            dispenseMoney(amount);
        } else {
            System.out.println("Not enough money.");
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
}