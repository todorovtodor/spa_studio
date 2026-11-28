package com.spawellness.service;

import com.spawellness.dto.ForgotPasswordRequest;
import com.spawellness.dto.LoginRequest;
import com.spawellness.dto.LoginResponse;
import com.spawellness.dto.ResetPasswordRequest;
import com.spawellness.exception.BadCredentialsException;
import com.spawellness.model.User;
import com.spawellness.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private static final Logger logger = LoggerFactory.getLogger(LoginService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    private final String frontendUrl;

    public LoginService(AuthenticationManager authenticationManager, UserRepository userRepository,
                        JwtService jwtService, PasswordEncoder passwordEncoder, MailService mailService,
                        @Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    public LoginResponse authenticateUser(LoginRequest loginRequest) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        );

        try {
            authenticationManager.authenticate(token);
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Невалидни данни!"));

            String jwtToken = jwtService.generateToken(user);

            return new LoginResponse(jwtToken);
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Невалидни данни!");
        }
    }

    public void generateResetToken(ForgotPasswordRequest resetPasswordRequest) {
        String email = resetPasswordRequest.getEmail();

        // Same response whether or not the address exists, so the endpoint cannot be used to probe for accounts.
        userRepository.findByEmail(email).ifPresent(user -> {
            String resetToken = jwtService.generateResetPasswordToken(user);
            String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
            try {
                mailService.sendForgotPasswordEmail(email, resetLink);
            } catch (MailException ex) {
                logger.warn("Could not send password reset email: {}", ex.getMessage());
            }
        });
    }

    public void resetPassword(ResetPasswordRequest resetPasswordRequest) {
        String newPassword = resetPasswordRequest.getNewPassword();
        String token = resetPasswordRequest.getToken();

        try {
            if (!jwtService.isResetPasswordToken(token)) {
                throw new IllegalArgumentException("Невалиден токен за смяна на парола");
            }
        } catch (JwtException e) {
            throw new IllegalArgumentException("Невалиден или изтекъл токен");
        }

        String email = jwtService.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Невалиден или изтекъл токен"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}

