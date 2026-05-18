package org.example.domain;

import org.example.domain.enums.AccountType;

/**
 * Дебетовый счёт. Баланс не может уходить в минус.
 */
public class DebitAccount extends BankAccount {

    /**
     * Конструктор дебетового счёта.
     *
     * @param ownerName      имя владельца
     * @param initialBalance начальный баланс (0 для новых счетов)
     */
    public DebitAccount(String ownerName, long initialBalance) {
        super(ownerName, initialBalance);
    }

    /**
     * Снятие денег с дебетового счёта.
     * @param amount сумма снятия
     * @return true, если снятие выполнено успешно (сумма положительна и не превышает баланс)
     */
    @Override
    public boolean withdraw(long amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Тип счёта.
     * @return AccountType.DEBIT
     */
    @Override
    public AccountType getAccountType() {
        return AccountType.DEBIT;
    }

    /**
     * Доступная сумма для снятия или использования.
     * Для дебетового счёта это текущий баланс.
     * @return баланс счёта
     */
    @Override
    public long getAvailableFunds() {
        return balance;
    }
}
// v.2