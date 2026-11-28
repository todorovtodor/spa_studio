package com.spawellness.controller;

import com.spawellness.dto.ApiResponse;
import com.spawellness.dto.AppointmentDTO;
import com.spawellness.dto.FreeTimeSlotsDTO;
import com.spawellness.enums.Role;
import com.spawellness.security.AuthUser;
import com.spawellness.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    @PreAuthorize("@access.specialist(authentication.principal, #id)")
    public List<AppointmentDTO> getSpecialistAppointment(@PathVariable Long id){
        return appointmentService.getAppointmentsForSpecialist(id);
    }

    @GetMapping("customer/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id()")
    public List<AppointmentDTO> getCustomerAppointment(@PathVariable Long id){
        return appointmentService.getAppointmentsForCustomer(id);
    }

    /** A customer books for themselves; a receptionist for anyone, but only with their studio's specialists. */
    @PostMapping("create")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER') or "
            + "(hasRole('RECEPTIONIST') and @access.specialist(authentication.principal, #appointment.specialistId))")
    public ResponseEntity<ApiResponse> createAppointment(@RequestBody AppointmentDTO appointment,
                                                         @AuthenticationPrincipal AuthUser actor) {
        if (actor.role() == Role.CUSTOMER && !actor.email().equalsIgnoreCase(appointment.getCustomerEmail())) {
            throw new AccessDeniedException("Клиентите могат да резервират само за себе си");
        }
        appointmentService.create(appointment);
        return ResponseEntity.ok(new ApiResponse("Резервацията е създадена успешно"));
    }

    @PatchMapping("/{appointmentId}/status")
    @PreAuthorize("@access.appointment(authentication.principal, #appointmentId)")
    public ResponseEntity<ApiResponse> updateStatus(
            @PathVariable Long appointmentId,
            @RequestBody String status,
            @AuthenticationPrincipal AuthUser actor
    ) {
        appointmentService.updateStatus(appointmentId, status, actor);
        return ResponseEntity.ok(new ApiResponse("Статусът е обновен успешно"));
    }
}
