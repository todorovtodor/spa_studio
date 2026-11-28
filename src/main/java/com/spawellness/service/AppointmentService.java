package com.spawellness.service;

import com.spawellness.exception.NotFoundException;
import com.spawellness.dto.AppointmentDTO;
import com.spawellness.dto.FreeTimeSlotsDTO;
import com.spawellness.enums.AppointmentStatus;
import com.spawellness.enums.Role;
import com.spawellness.exception.SlotUnavailableException;
import com.spawellness.exception.UserNotFound;
import com.spawellness.model.*;
import com.spawellness.repository.*;
import com.spawellness.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    /** Statuses that no longer occupy the specialist's time. */
    private static final Set<AppointmentStatus> INACTIVE = EnumSet.of(AppointmentStatus.REJECTED, AppointmentStatus.CANCELLED);

    private final SpecialistRepository specialistRepository;
    private final TreatmentRepository treatmentRepository;
    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final MailService mailService;

    @Autowired
    public AppointmentService(SpecialistRepository specialistRepository, TreatmentRepository treatmentRepository,
                              ScheduleRepository scheduleRepository, AppointmentRepository appointmentRepository,
                              UserRepository userRepository, MailService mailService) {
        this.specialistRepository = specialistRepository;
        this.treatmentRepository = treatmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.mailService = mailService;
    }

    private List<Schedule> makeSchedulesFromSpecialistsAndDate(List<Specialist> specialists) {
        List<Schedule> schedules = new ArrayList<>();
        for (Specialist specialist : specialists) {
            schedules.addAll(scheduleRepository.findBySpecialist(specialist));
        }
        return schedules;
    }

    private List<FreeTimeSlotsDTO> generateSlots(List<Schedule> schedules, Treatment treatment) {
        List<FreeTimeSlotsDTO> slots = new ArrayList<>();
        int duration = treatment.getDuration();

        for (Schedule schedule : schedules) {
            Specialist specialist = schedule.getSpecialist();
            LocalDate date = schedule.getDate();
            LocalTime startTime = schedule.getStartTime();
            LocalTime endTime = schedule.getEndTime();

            LocalTime slotTime = startTime;
            while (!slotTime.plusMinutes(duration).isAfter(endTime)) {
                LocalDateTime slotStart = LocalDateTime.of(date, slotTime);
                LocalDateTime slotEnd = slotStart.plusMinutes(duration);

                if (slotStart.isBefore(LocalDateTime.now().plusHours(1))) {
                    slotTime = slotTime.plusMinutes(15);
                    continue;
                }

                boolean overlaps = schedule.getAppointments().stream()
                        .filter(app -> app.getStatus() != AppointmentStatus.REJECTED )
                        .filter(app -> app.getStatus() != AppointmentStatus.CANCELLED)
                        .anyMatch(app -> slotStart.isBefore(app.getEndDateTime()) &&
                                slotEnd.isAfter(app.getStartDateTime()));

                if (!overlaps) {
                    FreeTimeSlotsDTO freeTimeSlotsDTO = new FreeTimeSlotsDTO(
                            specialist.getId(),
                            specialist.getName(),
                            slotStart,
                            slotEnd,
                            treatment.getName(),
                            treatment.getPrice().toString(),
                            treatment.getDuration()
                    );
                    slots.add(freeTimeSlotsDTO);
                }

                slotTime = slotTime.plusMinutes(15);
            }

        }
        return slots;
    }

    private static AppointmentDTO getAppointmentDTO(Appointment appointment) {
        AppointmentDTO appointmentDTO = new AppointmentDTO();
        appointmentDTO.setId(appointment.getId());
        appointmentDTO.setStartDateTime(appointment.getStartDateTime().toString());
        appointmentDTO.setEndDateTime(appointment.getEndDateTime().toString());
        appointmentDTO.setCustomerName(appointment.getCustomer().getName());
        appointmentDTO.setCustomerPhone(appointment.getCustomer().getPhone());
        appointmentDTO.setStatus(appointment.getStatus().name());
        appointmentDTO.setServiceName(appointment.getService().getName());
        appointmentDTO.setSpaStudioName(appointment.getSpecialist().getSpaStudio().getDisplayName());
        appointmentDTO.setSpecialistName(appointment.getSpecialist().getName());
        return appointmentDTO;
    }

    public List<AppointmentDTO> getAppointmentsForSpecialist(Long specialistId) {
        Specialist specialist = specialistRepository.findById(specialistId).orElseThrow(
                () -> new UserNotFound("Не е намерен специалист с id " + specialistId));

        List<Appointment> appointments = appointmentRepository.findBySpecialist(specialist);
        List<AppointmentDTO> appointmentDTOS = new ArrayList<>();
        for (Appointment appointment : appointments) {
            AppointmentDTO appointmentDTO = getAppointmentDTO(appointment);
            appointmentDTOS.add(appointmentDTO);
        }
        return appointmentDTOS;
    }

    public List<AppointmentDTO> getAppointmentsForCustomer(Long customerId) {
        Customer customer = findCustomer(customerId);

        List<Appointment> appointments = appointmentRepository.findByCustomer(customer);
        List<AppointmentDTO> appointmentDTOS = new ArrayList<>();
        for (Appointment appointment : appointments) {
            AppointmentDTO appointmentDTO = getAppointmentDTO(appointment);
            appointmentDTOS.add(appointmentDTO);
        }
        return appointmentDTOS;
    }


    public List<FreeTimeSlotsDTO> findAvailableSlots(Long serviceId, Long specialistId) {
        List<FreeTimeSlotsDTO> availableSlots;

        List<Schedule> schedules;

        if (specialistId == null || serviceId == null) {
            throw new IllegalArgumentException("Полетата услуга и спецлиаст трябва да бъдат попълнени!");
        } else {
            Specialist specialist = specialistRepository.findById(specialistId).orElseThrow(
                    () -> new UserNotFound("Не е намерен специалист с id " + specialistId));
            schedules = makeSchedulesFromSpecialistsAndDate(Collections.singletonList(specialist));
            Treatment treatment = treatmentRepository.findById(serviceId).orElseThrow(
                    () -> new NotFoundException("Не е намерана услуга с id " + serviceId));
            availableSlots = generateSlots(schedules, treatment);

        }
        return availableSlots;
    }

    /** Customers can only be addressed by id/email as {@link Customer}; staff accounts are not bookable. */
    private Customer findCustomer(Long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFound("Не е намерен клиент с id " + id));
        if (user instanceof Customer customer) {
            return customer;
        }
        throw new IllegalArgumentException("Потребител с id " + id + " не е клиент");
    }

    @Transactional
    public void create(AppointmentDTO appointmentDTO) {
        LocalDateTime startDateTime;
        LocalDateTime endDateTime;
        try {
            startDateTime = LocalDateTime.parse(appointmentDTO.getStartDateTime());
            endDateTime = LocalDateTime.parse(appointmentDTO.getEndDateTime());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Невалидна дата или час на резервацията");
        }

        String customerEmail = appointmentDTO.getCustomerEmail();
        User user = userRepository.findByEmail(customerEmail).orElseThrow(
                () -> new UserNotFound("Не е намерен потребител с email: " + customerEmail));
        if (!(user instanceof Customer customer)) {
            throw new IllegalArgumentException("Потребител с email " + customerEmail + " не е клиент");
        }

        Long treatmentId = appointmentDTO.getServiceId();
        Treatment treatment = treatmentRepository.findById(treatmentId).orElseThrow(
                () -> new NotFoundException("Не е намерена услуга с id " + treatmentId));

        Long specialistId = appointmentDTO.getSpecialistId();
        Specialist specialist = specialistRepository.findById(specialistId).orElseThrow(
                () -> new UserNotFound("Не е намерен специалист с id " + specialistId));

        if (!endDateTime.isAfter(startDateTime)
                || Duration.between(startDateTime, endDateTime).toMinutes() != treatment.getDuration()) {
            throw new IllegalArgumentException("Продължителността не съвпада с избраната услуга");
        }
        if (startDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Не може да се резервира час в миналото");
        }

        LocalDate date = startDateTime.toLocalDate();
        LocalTime startTime = startDateTime.toLocalTime();
        LocalTime endTime = endDateTime.toLocalTime();
        // Locks the schedule row until commit, so two concurrent requests cannot both pass the overlap check.
        Schedule schedule = scheduleRepository.findCoveringForUpdate(specialist, date, startTime, endTime).orElseThrow(
                () -> new IllegalArgumentException("Не е намерен график за специалст " + specialist.getName() + " за дата "
                        + date.toString() + " и период " + startTime.toString() + " - " + endTime.toString()));

        if (appointmentRepository.existsOverlapping(specialist, INACTIVE, startDateTime, endDateTime)) {
            throw new SlotUnavailableException("Този час вече е зает. Моля, изберете друг.");
        }

        Appointment appointment = new Appointment(startDateTime, endDateTime, customer, treatment,
                specialist, schedule, AppointmentStatus.PENDING, false);
        appointmentRepository.save(appointment);
    }

    @Transactional
    public void updateStatus(Long appointmentId, String newStatus, AuthUser actor) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Не е намерена резервация с id " + appointmentId));

        String normalizedStatus = normalizeStatus(newStatus);
        AppointmentStatus status;
        try {
            status = AppointmentStatus.valueOf(normalizedStatus);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Невалиден статус: " + newStatus);
        }

        if (actor.role() == Role.CUSTOMER && status != AppointmentStatus.CANCELLED) {
            throw new AccessDeniedException("Клиентите могат само да отменят резервация");
        }
        if (status == appointment.getStatus()) {
            return; // nothing changed, no duplicate email
        }
        if (INACTIVE.contains(appointment.getStatus())) {
            // a freed slot may already be booked by someone else
            throw new IllegalArgumentException("Резервацията вече е отменена или отказана");
        }
        if (status == AppointmentStatus.PENDING) {
            throw new IllegalArgumentException("Невалиден статус: " + newStatus);
        }
        appointment.setStatus(status);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        try {
            mailService.sendAppointmentConfirmationEmail(savedAppointment);
        } catch (MailException ex) {
            logger.warn("Неуспешно изпращане на имейл за резервация {}: {}", savedAppointment.getId(), ex.getMessage());
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Статусът е задължителен");
        }

        String normalized = status.trim();
        if (normalized.length() >= 2 && normalized.startsWith("\"") && normalized.endsWith("\"")) {
            normalized = normalized.substring(1, normalized.length() - 1);
        }

        return normalized.trim().toUpperCase();
    }
}