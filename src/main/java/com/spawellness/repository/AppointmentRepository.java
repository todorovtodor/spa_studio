package com.spawellness.repository;

import com.spawellness.enums.AppointmentStatus;
import com.spawellness.model.Appointment;
import com.spawellness.model.Customer;
import com.spawellness.model.Specialist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findBySpecialist(Specialist specialist);

    List<Appointment> findByCustomer(Customer customer);

    List<Appointment> findBySchedule_Id(Long id);

    @Query("select count(a) > 0 from Appointment a where a.specialist = :specialist and a.status not in :ignored "
            + "and a.startDateTime < :end and a.endDateTime > :start")
    boolean existsOverlapping(@Param("specialist") Specialist specialist,
                              @Param("ignored") Collection<AppointmentStatus> ignored,
                              @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<Appointment> findByisReminderSentIsFalseAndStartDateTimeBetween(LocalDateTime dateTime1,
                                                                    LocalDateTime dateTime2);
}
