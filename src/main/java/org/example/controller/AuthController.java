package org.example.controller;

import org.example.dto.request.LoginRequest;
import org.example.dto.response.UserResponse;
import org.example.exception.InvalidPasswordException;
import org.example.exception.UserLoginNotFoundException;
import org.example.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request)
            throws UserLoginNotFoundException, InvalidPasswordException {
        return ResponseEntity.ok(userService.authenticate(request));
    }
}
