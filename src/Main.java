public class Main {
    public static void main(String[] args) {
        BankAccount account = new BankAccount("User", 1000); // начальный баланс 1000
        ATM atm = new ATM(account);
        atm.showMenu();
    }
}