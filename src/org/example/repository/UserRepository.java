package org.example.repository;

import org.example.domain.User;
import java.util.HashMap;
import java.util.Map;

/**
 * Репозиторий для хранения пользователей в памяти (HashMap).
 * Обеспечивает базовые операции: поиск по логину, сохранение, проверка существования.
 */
public class UserRepository {

    private final Map<String, User> users = new HashMap<>();

    /**
     * Найти пользователя по логину.
     * @param login логин пользователя
     * @return пользователь или null, если не найден
     */
    public User findByLogin(String login) {
        return users.get(login);
    }

    /**
     * Сохранить пользователя (добавить или обновить).
     * @param user пользователь
     */
    public void save(User user) {
        users.put(user.getLogin(), user);
    }

    /**
     * Проверить, существует ли пользователь с таким логином.
     * @param login логин
     * @return true, если существует
     */
    public boolean existsByLogin(String login) {
        return users.containsKey(login);
    }

    /**
     * Опционально: удалить пользователя по логину.
     * @param login логин
     * @return true, если был удалён
     */
    public boolean deleteByLogin(String login) {
        return users.remove(login) != null;
    }

    /**
     * Опционально: получить всех пользователей (для отладки).
     * @return копия мапы
     */
    public Map<String, User> findAll() {
        return new HashMap<>(users);
    }
}
// v.2