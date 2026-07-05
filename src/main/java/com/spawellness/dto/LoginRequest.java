package com.spawellness.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequest {

    @NotBlank(message = "Email не може да бъде празен")
    @Email(message = "Невалиден email формат")
    private String email;

    @NotBlank(message = "Паролата не може да бъде празна")
    @Size(min = 6, message = "Паролата трябва да бъде поне 6 символа")
    private String password;

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

