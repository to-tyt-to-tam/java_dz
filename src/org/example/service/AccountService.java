package org.example.service;

import org.example.domain.*;
import org.example.domain.enums.AccountType;
import org.example.exception.*;

import java.util.List;

/**
 * Сервис для управления банковскими счетами пользователя.
 * Содержит бизнес-логику операций со счетами (открытие, пополнение, снятие, перевод).
 */
public class AccountService {


    public AccountService() {
        // Инициализация не требуется
    }

    /**
     * Открывает новый счёт для пользователя указанного типа.
     * @param user пользователь
     * @param type тип счёта (DEBIT или CREDIT)
     * @throws IllegalArgumentException если тип неизвестен
     */
    public void openAccount(User user, AccountType type) {
        BankAccount newAccount;
        if (type == AccountType.DEBIT) {
            newAccount = new DebitAccount(user.getLogin(), 0);
        } else if (type == AccountType.CREDIT) {
            newAccount = new CreditAccount(user.getLogin(), 20000); // кредитная линия 20000
        } else {
            throw new IllegalArgumentException("Unknown account type");
        }
        user.addAccount(newAccount);
    }

    /**
     * Пополнение счёта.
     * @param user пользователь (не используется, но оставлен для единообразия)
     * @param account счёт для пополнения
     * @param amount сумма пополнения (должна быть > 0)
     * @throws InvalidAmountException если сумма <= 0
     */
    public void deposit(User user, BankAccount account, long amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }
        account.deposit(amount);
    }

    /**
     * Снятие денег со счёта.
     * @param user пользователь
     * @param account счёт для снятия
     * @param amount сумма снятия
     * @throws InvalidAmountException если сумма <= 0
     * @throws NotEnoughMoneyException если недостаточно средств (с учётом кредитной линии)
     */
    public void withdraw(User user, BankAccount account, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }
        boolean success = account.withdraw(amount);
        if (!success) {
            throw new NotEnoughMoneyException("Not enough funds (including credit line)");
        }
    }

    /**
     * Перевод денег между счетами одного пользователя.
     * @param user пользователь (для контекста)
     * @param fromAccount счёт-отправитель
     * @param toAccount счёт-получатель
     * @param amount сумма перевода
     * @throws InvalidAmountException если сумма <= 0
     * @throws NotEnoughMoneyException если на счету-отправителе недостаточно средств
     */
    public void transfer(User user, BankAccount fromAccount, BankAccount toAccount, long amount)
            throws InvalidAmountException, NotEnoughMoneyException {
        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be positive");
        }
        // Сначала пытаемся снять
        boolean withdrawn = fromAccount.withdraw(amount);
        if (!withdrawn) {
            throw new NotEnoughMoneyException("Insufficient funds on source account");
        }
        // Если снятие успешно, зачисляем
        toAccount.deposit(amount);
    }

    /**
     * Подсчитывает общую доступную сумму по всем счетам (с учётом кредитных линий).
     * Использует PECS: Producer Extends – мы только читаем из списка, поэтому <? extends BankAccount>.
     * @param accounts список счетов (любых наследников BankAccount)
     * @return сумма доступных средств
     */
    public long getTotalAvailableBalance(List<? extends BankAccount> accounts) {
        long total = 0;
        for (BankAccount acc : accounts) {
            total += acc.getAvailableFunds();
        }
        return total;
    }
}
// v.2