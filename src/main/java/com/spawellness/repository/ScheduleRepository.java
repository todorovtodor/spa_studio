package com.spawellness.repository;

import com.spawellness.model.Schedule;
import com.spawellness.model.Specialist;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findBySpecialist_IdOrderByDateAscStartTimeAsc(Long id);

    List<Schedule> findByDateAndSpecialist(LocalDate date, Specialist specialist);

    /** Row lock: concurrent bookings of the same schedule are serialized, so the overlap check is race-free. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Schedule s where s.specialist = :specialist and s.date = :date "
            + "and s.startTime <= :start and s.endTime >= :end")
    Optional<Schedule> findCoveringForUpdate(@Param("specialist") Specialist specialist, @Param("date") LocalDate date,
                                             @Param("start") LocalTime start, @Param("end") LocalTime end);

    List<Schedule> findBySpecialist(Specialist specialist);
}
