package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.SpaStudioDTO;
import com.spawellness.dto.CreateUpdateSpaStudioDTO;
import com.spawellness.service.SpaStudioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Create/delete are admin only (SecurityConfig); a receptionist may edit only their own studio. */
@RestController
@RequestMapping("api/spa-studio/")
public class SpaStudioController {
    private final SpaStudioService spaStudioService;

    public SpaStudioController(SpaStudioService spaStudioService) {
        this.spaStudioService = spaStudioService;
    }

    @GetMapping("all")
    public List<SpaStudioDTO> getSpaStudios() {
        return spaStudioService.getAllStudios();
    }

    @GetMapping("{id}")
    public SpaStudioDTO getSpaStudioById(@PathVariable("id") Long id) {
        return spaStudioService.getSpaStudioById(id);
    }

    @PutMapping("{id}")
    @PreAuthorize("@access.studio(authentication.principal, #id)")
    public ResponseEntity<ApiResponse> updateStudio(@PathVariable("id") Long id,
                                                    @RequestBody CreateUpdateSpaStudioDTO spaStudioDTO) {
        spaStudioService.update(id, spaStudioDTO);
        return ResponseEntity.ok(new ApiResponse("Спа център е ъпдейтнан успешно!"));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        spaStudioService.deleteById(id);
        return ResponseEntity.ok(new ApiResponse("Спа център е изтрит успешно"));
    }

    @PostMapping("create")
    public ResponseEntity<ApiResponse> create(@RequestBody CreateUpdateSpaStudioDTO spaStudioDTO) {
        spaStudioService.create(spaStudioDTO);
        return ResponseEntity.ok(new ApiResponse("Спа център е създаден успешно!"));
    }
}
