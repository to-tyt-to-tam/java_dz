package org.example.service;

import org.example.domain.User;
import org.example.dto.request.LoginRequest;
import org.example.dto.request.RegisterRequest;
import org.example.dto.response.UserResponse;
import org.example.exception.*;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse register(RegisterRequest request)
            throws UserAlreadyExistsException, InvalidLoginOrPasswordException {
        String login = request.getLogin();
        String password = request.getPassword();
        if (login == null || login.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new InvalidLoginOrPasswordException("Login and password cannot be empty");
        }
        if (userRepository.existsByLogin(login)) {
            throw new UserAlreadyExistsException("User with login '" + login + "' already exists");
        }
        User user = new User(login, password);
        user = userRepository.save(user);
        return new UserResponse(user.getId(), user.getLogin());
    }

    @Transactional(readOnly = true)
    public UserResponse authenticate(LoginRequest request)
            throws UserLoginNotFoundException, InvalidPasswordException {
        String login = request.getLogin();
        String password = request.getPassword();
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new UserLoginNotFoundException("User with login '" + login + "' not found"));
        if (!user.getPassword().equals(password)) {
            throw new InvalidPasswordException("Invalid password");
        }
        return new UserResponse(user.getId(), user.getLogin());
    }
}