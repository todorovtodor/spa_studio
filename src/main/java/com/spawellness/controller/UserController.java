package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.CreateSpecialistDTO;
import com.spawellness.dto.SpecialistDTO;
import com.spawellness.dto.UserDTO;
import com.spawellness.enums.Role;
import com.spawellness.security.AuthUser;
import com.spawellness.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/user/")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Admin only, enforced in SecurityConfig. */
    @GetMapping("all")
    public List<UserDTO> getUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("{id}")
    @PreAuthorize("@access.user(authentication.principal, #id)")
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
    @PreAuthorize("@access.studio(authentication.principal, #specialistDTO.spaStudioId())")
    public ResponseEntity<ApiResponse> createSpecialist(@RequestBody CreateSpecialistDTO specialistDTO) {
        userService.createSpecialist(specialistDTO);
        return ResponseEntity.ok(new ApiResponse("Потребителят е създаден успешно!"));
    }

    @PutMapping("specialist/{id}")
    @PreAuthorize("@access.specialist(authentication.principal, #id)")
    public ResponseEntity<ApiResponse> updateSpecialist(@PathVariable("id") Long id,
                                                        @RequestBody SpecialistDTO specialistDTO) {
        userService.updateSpecialist(id, specialistDTO);
        return ResponseEntity.ok(new ApiResponse("Потребителят е ъпдейтнат успешно!"));
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id()")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable("id") Long id,
                                                  @RequestBody UserDTO userDTO,
                                                  @AuthenticationPrincipal AuthUser actor) {
        userService.update(id, userDTO, actor.role() == Role.ADMIN);
        return ResponseEntity.ok(new ApiResponse("Потребителят е ъпдейтнат успешно!"));
    }

    /** Admins delete anyone; a receptionist only specialists of their own studio. */
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('RECEPTIONIST') and @access.specialist(authentication.principal, #id))")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return ResponseEntity.ok(new ApiResponse("Потребителят е изтрит успешно!"));
    }
}
