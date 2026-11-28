package com.spawellness.scheduler;

import com.spawellness.model.Appointment;
import com.spawellness.repository.AppointmentRepository;
import com.spawellness.service.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ReminderScheduler.class);

    private final AppointmentRepository appointmentRepository;
    private final MailService mailService;

    public ReminderScheduler(AppointmentRepository appointmentRepository, MailService mailService) {
        this.appointmentRepository = appointmentRepository;
        this.mailService = mailService;
    }

    @Scheduled(fixedRate = 1000 * 60 * 5)
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in24Hours = now.plusHours(24);

        List<Appointment> upcomingAppointments =
                appointmentRepository.findByisReminderSentIsFalseAndStartDateTimeBetween(now, in24Hours);

        for (Appointment appointment : upcomingAppointments) {
            if (appointment.getCustomer() != null) {
                try {
                    mailService.sendReminderEmail(appointment);
                } catch (MailException ex) {
                    // not marked as sent -> retried on the next run; one bad address must not block the others
                    logger.warn("Reminder for appointment {} failed: {}", appointment.getId(), ex.getMessage());
                    continue;
                }
                appointment.setReminderSent(true);
                appointmentRepository.save(appointment);
            }
        }
    }
}
