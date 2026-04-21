package org.example.domain;

import org.example.domain.enums.AccountType;

import java.util.ArrayList;
import java.util.List;

/**
 * Пользователь системы. Содержит учётные данные (логин, пароль)
 * и список его банковских счетов (дебетовых/кредитных).
 */
public class User {
    private final String login;
    private final String password;     // в реальном проекте нужно хешировать
    private final List<BankAccount> accounts;

    /**
     * Конструктор пользователя.
     * @param login    уникальный логин
     * @param password пароль (в открытом виде для учебного примера)
     */
    public User(String login, String password) {
        this.login = login;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    /**
     * Добавляет новый счёт пользователю.
     * @param account счёт (DebitAccount или CreditAccount)
     */
    public void addAccount(BankAccount account) {
        accounts.add(account);
    }

    /**
     * Удаляет счёт (например, при закрытии). Опционально.
     * @param account счёт для удаления
     * @return true, если счёт был удалён
     */
    public boolean removeAccount(BankAccount account) {
        return accounts.remove(account);
    }

    /**
     * Находит первый счёт указанного типа.
     * @param type тип счёта (DEBIT или CREDIT)
     * @return счёт или null, если не найден
     */
    public BankAccount findAccountByType(AccountType type) {
        return accounts.stream()
                .filter(acc -> acc.getAccountType() == type)
                .findFirst()
                .orElse(null);
    }

    /**
     * Возвращает список счетов определённого типа.
     * @param type тип счёта
     * @return список счетов (может быть пустым)
     */
    public List<BankAccount> getAccountsByType(AccountType type) {
        return accounts.stream()
                .filter(acc -> acc.getAccountType() == type)
                .toList();
    }
}
// v.2