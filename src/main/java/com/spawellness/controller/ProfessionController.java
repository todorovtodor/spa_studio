package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.ProfessionDTO;
import com.spawellness.service.ProfessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/profession/")
public class ProfessionController {
    private final ProfessionService professionService;

    public ProfessionController(ProfessionService professionService) {
        this.professionService = professionService;
    }

    @GetMapping("all")
    public List<ProfessionDTO> getProfessions() {
        return professionService.getAll();
    }

    @GetMapping("all/studio/{spaStudioId}")
    public List<ProfessionDTO> getProfessionsBySpaStudio(@PathVariable Long spaStudioId) {
        return professionService.getAllBySpaStudioId(spaStudioId);
    }

    @GetMapping("all/treatment/{treatmentId}")
    public List<ProfessionDTO> getProfessionsByTreatment(@PathVariable Long treatmentId) {
        return professionService.getAllByTreatmentId(treatmentId);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        try {
            professionService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse("Професията е изтрита успешно!"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@Valid @RequestBody ProfessionDTO professionDTO) {
        try {
            professionService.create(professionDTO);
            return ResponseEntity.ok(new ApiResponse("Професията е създадена успешно!"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage()));
        }
    }
}
