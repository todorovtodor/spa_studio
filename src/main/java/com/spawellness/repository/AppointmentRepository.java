package com.spawellness.repository;

import com.spawellness.model.Appointment;
import com.spawellness.model.Customer;
import com.spawellness.model.Specialist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findBySpecialist(Specialist specialist);

    List<Appointment> findByCustomer(Customer customer);

    List<Appointment> findBySchedule_Id(Long id);


    List<Appointment> findByisReminderSentIsFalseAndStartDateTimeBetween(LocalDateTime dateTime1,
                                                                    LocalDateTime dateTime2);
}
