package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.TreatmentDTO;
import com.spawellness.service.TreatmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Writes: admin, or a receptionist when all the treatment's specialists are in their studio (AccessRules). */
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
    @PreAuthorize("@access.treatment(authentication.principal, null, #treatmentDTO)")
    public ResponseEntity<ApiResponse> create(@RequestBody TreatmentDTO treatmentDTO) {
        treatmentService.create(treatmentDTO);
        return ResponseEntity.ok(new ApiResponse("Лечението е създадено успешно!"));
    }

    @PutMapping("{id}")
    @PreAuthorize("@access.treatment(authentication.principal, #id, #treatmentDTO)")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                              @RequestBody TreatmentDTO treatmentDTO) {
        treatmentService.update(id, treatmentDTO);
        return ResponseEntity.ok(new ApiResponse("Лечението е ъпдейтнато успешно!"));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("@access.treatment(authentication.principal, #id, null)")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        treatmentService.delete(id);
        return ResponseEntity.ok(new ApiResponse("Лечението е изтрито успешно"));
    }
}
