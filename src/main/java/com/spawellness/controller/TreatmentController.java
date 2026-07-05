package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.TreatmentDTO;
import com.spawellness.service.TreatmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/treatment/")
public class TreatmentController {

    private final TreatmentService treatmentService;

    public TreatmentController(TreatmentService treatmentService) {
        this.treatmentService = treatmentService;
    }

    @GetMapping("all/studio/{studioId}")
    public List<TreatmentDTO> getTreatmentsByStudio(@PathVariable Long studioId) {
        return treatmentService.getAllTreatmentsByStudioId(studioId);
    }

    @GetMapping("all/specialist/{specialistId}")
    public List<TreatmentDTO> getTreatmentsBySpecialist(@PathVariable Long specialistId) {
        return treatmentService.getAllTreatmentsBySpecialistId(specialistId);
    }

    @GetMapping("all/studio/{studioId}/profession/{professionId}")
    public List<TreatmentDTO> getTreatmentsByProfession(@PathVariable Long studioId,@PathVariable Long professionId) {
        return treatmentService.getAllTreatmentsByStudioIdAndProfessionId(studioId ,professionId);
    }

    @PostMapping("create")
    public ResponseEntity<ApiResponse> create(@RequestBody TreatmentDTO treatmentDTO) {
        try {
            treatmentService.create(treatmentDTO);
            return ResponseEntity.ok(new ApiResponse("Лечението е създадено успешно!"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @PutMapping("{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                              @RequestBody TreatmentDTO treatmentDTO) {
        try {
            treatmentService.update(id, treatmentDTO);
            return ResponseEntity.ok(new ApiResponse("Лечението е ъпдейтнато успешно!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        try {
            treatmentService.delete(id);
            return ResponseEntity.ok(new ApiResponse("Лечението е изтрито успешно"));
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }
}
