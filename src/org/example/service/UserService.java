package org.example.service;

import org.example.domain.User;
import org.example.repository.UserRepository;
import org.example.exception.*;

/**
 * Сервис для управления пользователями (регистрация, аутентификация).
 * Обеспечивает консистентность данных: проверяет уникальность логина,
 * корректность пароля, существование пользователя.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Регистрация нового пользователя.
     * @param login    логин (должен быть уникальным, не null, не пустой)
     * @param password пароль (не null, не пустой)
     * @return зарегистрированный пользователь
     * @throws UserAlreadyExistsException если пользователь с таким логином уже существует
     * @throws InvalidLoginOrPasswordException если логин или пароль пустые
     */
    public User register(String login, String password)
            throws UserAlreadyExistsException, InvalidLoginOrPasswordException {

        if (login == null || login.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new InvalidLoginOrPasswordException("Login and password cannot be empty");
        }

        if (userRepository.existsByLogin(login)) {
            throw new UserAlreadyExistsException("User with login '" + login + "' already exists");
        }

        User user = new User(login, password);
        userRepository.save(user);
        return user;
    }

    /**
     * Аутентификация пользователя.
     * @param login    логин
     * @param password пароль
     * @return аутентифицированный пользователь
     * @throws UserLoginNotFoundException если пользователь с таким логином не найден
     * @throws InvalidPasswordException если пароль не совпадает
     */
    public User authenticate(String login, String password)
            throws UserLoginNotFoundException, InvalidPasswordException {

        User user = userRepository.findByLogin(login);
        if (user == null) {
            throw new UserLoginNotFoundException("User with login '" + login + "' not found");
        }

        if (!user.getPassword().equals(password)) {
            throw new InvalidPasswordException("Invalid password");
        }

        return user;
    }
}
// v.2