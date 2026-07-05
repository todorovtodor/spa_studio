package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.SpaStudioDTO;
import com.spawellness.dto.CreateUpdateSpaStudioDTO;
import com.spawellness.exception.SpaStudioAlreadyExistsException;
import com.spawellness.service.SpaStudioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<ApiResponse> updateStudio(@PathVariable("id") Long id,
                                                    @RequestBody CreateUpdateSpaStudioDTO spaStudioDTO) {
        try {
            spaStudioService.update(id, spaStudioDTO);
            return ResponseEntity.ok(new ApiResponse("Спа център е ъпдейтнан успешно!"));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage()));
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        try {
            spaStudioService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse("Спа център е изтрит успешно"));
        } catch (SpaStudioAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage()));
        } catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @PostMapping("create")
    public ResponseEntity<ApiResponse> create(@RequestBody CreateUpdateSpaStudioDTO spaStudioDTO) {
        try {
            spaStudioService.create(spaStudioDTO);
            return ResponseEntity.ok(new ApiResponse("Спа център е създаден успешно!"));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        } catch (SpaStudioAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(e.getMessage()));
        }
    }
}
