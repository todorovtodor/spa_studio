package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.ScheduleDTO;
import com.spawellness.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<ApiResponse> updateSchedule(@PathVariable Long id,
                                                      @RequestBody ScheduleDTO scheduleDTO) {
        try {
            scheduleService.update(id, scheduleDTO);
            return ResponseEntity.ok(new ApiResponse("Графикът е ъпдейтнат успешно!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @PostMapping("{id}")
    public ResponseEntity<ApiResponse> create(@PathVariable Long id,
                                              @RequestBody List<ScheduleDTO> scheduleDTOs) {
        try {
            scheduleService.create(id, scheduleDTOs);
            return ResponseEntity.ok(new ApiResponse("Графикът е създаден успешно!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        try {
            scheduleService.delete(id);
            return ResponseEntity.ok(new ApiResponse("Графикът е изтрит успешно"));
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }
}
