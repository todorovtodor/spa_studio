package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.AppointmentDTO;
import com.spawellness.dto.FreeTimeSlotsDTO;
import com.spawellness.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/appointment/")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("available")
    public ResponseEntity<List<FreeTimeSlotsDTO>> getAvailableAppointments(
            @RequestParam Long serviceId,
            @RequestParam Long specialistId
    ) {
        List<FreeTimeSlotsDTO> slots = appointmentService.findAvailableSlots(serviceId, specialistId);
        return ResponseEntity.ok(slots);
    }

    @GetMapping("specialist/{id}")
    public List<AppointmentDTO> getSpecialistAppointment(@PathVariable Long id){
        return appointmentService.getAppointmentsForSpecialist(id);
    }

    @GetMapping("customer/{id}")
    public List<AppointmentDTO> getCustomerAppointment(@PathVariable Long id){
        return appointmentService.getAppointmentsForCustomer(id);
    }

    @PostMapping("create")
    public ResponseEntity<ApiResponse> createAppointment(@RequestBody AppointmentDTO appointment) {
        try {
            appointmentService.create(appointment);
            return ResponseEntity.ok(new ApiResponse("Резервацията е създадена успешно"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }

    @PatchMapping("/{appointmentId}/status")
    public ResponseEntity<ApiResponse> updateStatus(
            @PathVariable Long appointmentId,
            @RequestBody String status
    ) {
        try {
            appointmentService.updateStatus(appointmentId, status);
            return ResponseEntity.ok(new ApiResponse("Статусът е обновен успешно"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(e.getMessage()));
        }
    }
}
