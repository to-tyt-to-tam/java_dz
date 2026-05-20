package org.example.repository;

import org.example.domain.User;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class UserRepository {

    private final Map<Long, User> usersById = new HashMap<>();
    private final Map<String, User> usersByLogin = new HashMap<>();
    private final AtomicLong nextId = new AtomicLong(1L);

    public User save(User user) {
        if (user.getId() == null) {
            user.setId(nextId.getAndIncrement());
        }
        usersById.put(user.getId(), user);
        usersByLogin.put(user.getLogin(), user);
        return user;
    }

    public User findById(Long id) {
        return usersById.get(id);
    }

    public User findByLogin(String login) {
        return usersByLogin.get(login);
    }

    public boolean existsByLogin(String login) {
        return usersByLogin.containsKey(login);
    }

}