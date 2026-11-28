package com.spawellness;

import com.spawellness.dto.FreeTimeSlotsDTO;
import com.spawellness.enums.AppointmentStatus;
import com.spawellness.model.*;
import com.spawellness.repository.*;
import com.spawellness.service.AppointmentService;
import com.spawellness.service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Pure unit test (no Spring, no database) of the free-slot calculation. */
class AvailableSlotsTest {

    private final LocalDate day = LocalDate.now().plusDays(1);
    private AppointmentService service;
    private Specialist specialist;
    private Schedule schedule; // 10:00 - 12:00
    private Treatment massage; // 60 minutes

    @BeforeEach
    void setUp() {
        SpecialistRepository specialists = mock(SpecialistRepository.class);
        TreatmentRepository treatments = mock(TreatmentRepository.class);
        ScheduleRepository schedules = mock(ScheduleRepository.class);

        specialist = new Specialist();
        specialist.setId(1L);
        massage = new Treatment(2L, "Massage", "d", 60);
        massage.setPrice(BigDecimal.TEN);
        schedule = new Schedule(day, LocalTime.of(10, 0), LocalTime.of(12, 0), specialist);

        when(specialists.findById(1L)).thenReturn(Optional.of(specialist));
        when(treatments.findById(2L)).thenReturn(Optional.of(massage));
        when(schedules.findBySpecialist(specialist)).thenReturn(List.of(schedule));

        service = new AppointmentService(specialists, treatments, schedules, mock(AppointmentRepository.class),
                mock(UserRepository.class), mock(MailService.class));
    }

    private void book(String from, String to, AppointmentStatus status) {
        schedule.getAppointments().add(new Appointment(
                LocalDateTime.of(day, LocalTime.parse(from)), LocalDateTime.of(day, LocalTime.parse(to)),
                null, massage, specialist, schedule, status, false));
    }

    private List<String> freeStarts() {
        return service.findAvailableSlots(2L, 1L).stream()
                .map(FreeTimeSlotsDTO::getStart).map(s -> s.toLocalTime().toString()).toList();
    }

    @Test
    void emptyScheduleOffersEveryQuarterHourThatStillFits() {
        assertEquals(List.of("10:00", "10:15", "10:30", "10:45", "11:00"), freeStarts());
    }

    @Test
    void bookedTimeIsNotOffered() {
        book("10:00", "11:00", AppointmentStatus.APPROVED);

        assertEquals(List.of("11:00"), freeStarts());
    }

    @Test
    void cancelledAndRejectedAppointmentsDoNotBlock() {
        book("10:00", "11:00", AppointmentStatus.CANCELLED);
        book("11:00", "12:00", AppointmentStatus.REJECTED);

        assertEquals(5, freeStarts().size());
    }
}
