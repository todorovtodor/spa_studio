package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.RegisterRequest;
import com.spawellness.service.RegisterService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/register")
@CrossOrigin(origins = "*")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        registerService.register(request);
        return ResponseEntity.ok(new ApiResponse("Registration successful!"));
    }
}
