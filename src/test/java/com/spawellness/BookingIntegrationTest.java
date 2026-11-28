package com.spawellness;

import com.spawellness.dto.AppointmentDTO;
import com.spawellness.enums.AppointmentStatus;
import com.spawellness.exception.SlotUnavailableException;
import com.spawellness.model.Appointment;
import com.spawellness.model.Customer;
import com.spawellness.model.Specialist;
import com.spawellness.model.Treatment;
import com.spawellness.repository.AppointmentRepository;
import com.spawellness.service.AppointmentService;
import com.spawellness.service.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestData.class)
class BookingIntegrationTest extends PostgresTest {

    @Autowired AppointmentService appointments;
    @Autowired AppointmentRepository appointmentRepository;
    @Autowired TestData data;
    @MockitoBean MailService mailService;

    Specialist specialist;
    Treatment massage; // 60 minutes
    Customer customer;
    LocalDate day;

    @BeforeEach
    void setUp() {
        specialist = data.specialist();
        massage = data.treatment(60);
        customer = data.customer();
        day = LocalDate.now().plusDays(1);
        data.schedule(specialist, day, "10:00", "14:00");
    }

    private AppointmentDTO request(String from, int minutes) {
        LocalDateTime start = LocalDateTime.of(day, LocalTime.parse(from));
        AppointmentDTO dto = new AppointmentDTO();
        dto.setStartDateTime(start.toString());
        dto.setEndDateTime(start.plusMinutes(minutes).toString());
        dto.setCustomerEmail(customer.getEmail());
        dto.setServiceId(massage.getId());
        dto.setSpecialistId(specialist.getId());
        return dto;
    }

    @Test
    void concurrentRequestsForTheSameSlotBookItOnlyOnce() throws Exception {
        // several rounds, each on a fresh specialist: a missing lock shows up as a flaky double booking
        for (int round = 0; round < 10; round++) {
            setUp();
            raceForTheSameSlot(10);
        }
    }

    private void raceForTheSameSlot(int threads) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CyclicBarrier startTogether = new CyclicBarrier(threads);
        AtomicInteger booked = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                startTogether.await();
                try {
                    appointments.create(request("10:00", 60));
                    booked.incrementAndGet();
                } catch (SlotUnavailableException e) {
                    rejected.incrementAndGet();
                }
                return null;
            }));
        }
        for (Future<?> f : futures) f.get(30, TimeUnit.SECONDS);
        pool.shutdownNow();

        assertEquals(1, booked.get());
        assertEquals(threads - 1, rejected.get());
        assertEquals(1, appointmentRepository.findBySpecialist(specialist).size());
    }

    @Test
    void partiallyOverlappingSlotIsRejectedButBackToBackIsAllowed() {
        appointments.create(request("10:00", 60));

        assertThrows(SlotUnavailableException.class, () -> appointments.create(request("10:30", 60)));
        assertDoesNotThrow(() -> appointments.create(request("11:00", 60)));
    }

    @Test
    void cancelledAppointmentFreesTheSlot() {
        appointments.create(request("10:00", 60));
        Appointment existing = appointmentRepository.findBySpecialist(specialist).get(0);
        existing.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(existing);

        assertDoesNotThrow(() -> appointments.create(request("10:00", 60)));
    }

    @Test
    void durationMustMatchTheTreatment() {
        assertThrows(IllegalArgumentException.class, () -> appointments.create(request("10:00", 30)));
    }

    @Test
    void cannotBookInThePast() {
        data.schedule(specialist, LocalDate.now().minusDays(1), "10:00", "14:00");
        AppointmentDTO dto = request("10:00", 60);
        LocalDateTime yesterday = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.of(10, 0));
        dto.setStartDateTime(yesterday.toString());
        dto.setEndDateTime(yesterday.plusMinutes(60).toString());

        assertThrows(IllegalArgumentException.class, () -> appointments.create(dto));
    }

    @Test
    void slotOutsideTheScheduleIsRejected() {
        assertThrows(RuntimeException.class, () -> appointments.create(request("15:00", 60)));
    }
}
