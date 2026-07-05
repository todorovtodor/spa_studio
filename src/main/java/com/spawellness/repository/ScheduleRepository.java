package com.spawellness.repository;

import com.spawellness.model.Schedule;
import com.spawellness.model.Specialist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findBySpecialist_IdOrderByDateAscStartTimeAsc(Long id);

    List<Schedule> findByDateAndSpecialist(LocalDate date, Specialist specialist);

    Optional<Schedule> findBySpecialistAndDateAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            Specialist specialist, LocalDate date, LocalTime startTime, LocalTime endTime);


    List<Schedule> findBySpecialist(Specialist specialist);
}
