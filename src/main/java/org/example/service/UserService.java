package org.example.service;

import org.example.domain.User;
import org.example.repository.UserRepository;
import org.example.exception.*;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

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
