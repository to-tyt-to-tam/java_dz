package org.example.repository;

import org.example.domain.BankAccount;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class AccountRepository {

    private final Map<Long, BankAccount> accountsById = new HashMap<>();
    private final AtomicLong nextId = new AtomicLong(1L);

    public BankAccount save(BankAccount account) {
        if (account.getId() == null) {
            account.setId(nextId.getAndIncrement());
        }
        accountsById.put(account.getId(), account);
        return account;
    }

    public BankAccount findById(Long id) {
        return accountsById.get(id);
    }

    public List<BankAccount> findAllByUserId(Long userId) {
        return accountsById.values().stream()
                .filter(acc -> acc.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public boolean existsById(Long id) {
        return accountsById.containsKey(id);
    }

}