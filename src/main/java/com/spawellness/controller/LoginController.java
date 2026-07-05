package com.spawellness.controller;

import com.spawellness.dto.ForgotPasswordRequest;
import com.spawellness.dto.LoginRequest;
import com.spawellness.dto.LoginResponse;
import com.spawellness.dto.ResetPasswordRequest;
import com.spawellness.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login/")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse response = loginService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        loginService.generateResetToken(request);
        return ResponseEntity.ok("Изпратен е имейл за възстановяване на парола");
    }

    @PostMapping("reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        loginService.resetPassword(request);
        return ResponseEntity.ok("Паролата е сменена успешно");
    }
}
