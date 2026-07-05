package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.CreateSpecialistDTO;
import com.spawellness.dto.SpecialistDTO;
import com.spawellness.dto.UserDTO;
import com.spawellness.exception.SpaStudioNotFoundException;
import com.spawellness.exception.ProfessionNotFoundException;
import com.spawellness.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/user/")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("all")
    public List<UserDTO> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("{id}")
    public UserDTO getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @GetMapping("specialists/{spaStudioId}")
    public List<SpecialistDTO> getSpecialistsBySpaStudio(@PathVariable("spaStudioId") Long spaStudioId) {
        return userService.findAllSpecialistBySpaStudio(spaStudioId);
    }

    @GetMapping("specialists/treatment/{treatmentId}")
    public List<SpecialistDTO> getSpecialistsByTreatment(@PathVariable("treatmentId") Long id) {
        return userService.findAllSpecialistByTreatment(id);
    }

    @GetMapping("specialists/profession/{professionId}")
    public List<SpecialistDTO> getSpecialistsByProfession(@PathVariable("professionId") Long id) {
        return userService.findAllSpecialistByProfession(id);
    }

    @PostMapping("specialist")
    public ResponseEntity<ApiResponse> createSpecialist(@RequestBody CreateSpecialistDTO specialistDTO) {
        try {
            userService.createSpecialist(specialistDTO);
            return ResponseEntity.ok(new ApiResponse("Потребителят е създаден успешно!"));
        } catch (ProfessionNotFoundException | SpaStudioNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @PutMapping("specialist/{id}")
    public ResponseEntity<ApiResponse> updateSpecialist(@PathVariable("id") Long id,
                                                        @RequestBody SpecialistDTO specialistDTO) {
        try {
            userService.updateSpecialist(id, specialistDTO);
            return ResponseEntity.ok(new ApiResponse("Потребителят е ъпдейтнат успешно!"));
        } catch (UsernameNotFoundException | ProfessionNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }


    @PutMapping("{id}")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable("id") Long id,
                                                  @RequestBody UserDTO userDTO) {
        try {
            userService.update(id, userDTO);
            return ResponseEntity.ok(new ApiResponse("Потребителят е ъпдейтнат успешно!"));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage()));
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        try {
            userService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse("Потребителят е изтрит успешно!"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage()));
        }
    }
}
