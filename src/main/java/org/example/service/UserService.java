package org.example.service;

import org.example.domain.Role;
import org.example.domain.User;
import org.example.dto.request.LoginRequest;
import org.example.dto.request.RegisterRequest;
import org.example.dto.response.UserResponse;
import org.example.exception.*;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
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

        String encodedPassword = passwordEncoder.encode(password);

        User user = new User(login, encodedPassword);

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default role ROLE_USER not found"));
        user.addRole(userRole);

        user = userRepository.save(user);
        return new UserResponse(user.getId(), user.getLogin());
    }
}