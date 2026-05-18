package org.example.domain;

import org.example.domain.enums.AccountType;

/**
 * Кредитный счёт. Позволяет уходить в минус в пределах кредитной линии.
 */
public class CreditAccount extends BankAccount {

    private final long creditLine; // максимальный размер кредита (положительное число)

    /**
     * Конструктор кредитного счёта.
     *
     * @param ownerName  имя владельца
     * @param creditLine размер кредитной линии (например, 20000)
     */
    public CreditAccount(String ownerName, long creditLine) {
        super(ownerName, 0);          // начальный баланс 0
        this.creditLine = creditLine;
    }

    /**
     * Снятие денег с кредитного счёта.
     * Разрешено, если новая сумма долга не превышает кредитную линию.
     * @param amount сумма снятия
     * @return true, если снятие выполнено успешно (amount > 0 и balance - amount >= -creditLine)
     */
    @Override
    public boolean withdraw(long amount) {
        if (amount > 0 && (balance - amount) >= -creditLine) {
            balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Тип счёта.
     * @return AccountType.CREDIT
     */
    @Override
    public AccountType getAccountType() {
        return AccountType.CREDIT;
    }

    /**
     * Доступная сумма для снятия или использования.
     * Для кредитного счёта это баланс + кредитная линия.
     * @return общий доступный лимит (сколько всего можно потратить)
     */
    @Override
    public long getAvailableFunds() {
        return balance + creditLine;
    }

    /**
     * Геттер для кредитной линии (может понадобиться для отображения).
     */
    public long getCreditLine() {
        return creditLine;
    }
}
// v.2