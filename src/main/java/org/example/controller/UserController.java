package org.example.controller;

import org.example.dto.request.RegisterRequest;
import org.example.dto.response.UserResponse;
import org.example.exception.InvalidLoginOrPasswordException;
import org.example.exception.UserAlreadyExistsException;
import org.example.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request)
            throws UserAlreadyExistsException, InvalidLoginOrPasswordException {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }
}