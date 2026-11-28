package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.ScheduleDTO;
import com.spawellness.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** A specialist edits only their own schedule, a receptionist those of their studio, an admin any. */
@RestController
@RequestMapping("api/schedule/")
public class ScheduleController {
    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("{specialistId}")
    public List<ScheduleDTO> schedule(@PathVariable Long specialistId) {
        return scheduleService.getAllSchedulesBySpecialist(specialistId);
    }

    @PutMapping("{id}")
    @PreAuthorize("@access.schedule(authentication.principal, #id)")
    public ResponseEntity<ApiResponse> updateSchedule(@PathVariable Long id,
                                                      @RequestBody ScheduleDTO scheduleDTO) {
        scheduleService.update(id, scheduleDTO);
        return ResponseEntity.ok(new ApiResponse("Графикът е ъпдейтнат успешно!"));
    }

    /** {id} is the specialist. */
    @PostMapping("{id}")
    @PreAuthorize("@access.specialist(authentication.principal, #id)")
    public ResponseEntity<ApiResponse> create(@PathVariable Long id,
                                              @RequestBody List<ScheduleDTO> scheduleDTOs) {
        scheduleService.create(id, scheduleDTOs);
        return ResponseEntity.ok(new ApiResponse("Графикът е създаден успешно!"));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("@access.schedule(authentication.principal, #id)")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return ResponseEntity.ok(new ApiResponse("Графикът е изтрит успешно"));
    }
}
