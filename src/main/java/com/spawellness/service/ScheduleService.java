package com.spawellness.service;

import com.spawellness.exception.ConflictException;
import com.spawellness.exception.NotFoundException;
import com.spawellness.dto.ScheduleDTO;
import com.spawellness.exception.UserNotFound;
import com.spawellness.model.Appointment;
import com.spawellness.model.Schedule;
import com.spawellness.model.Specialist;
import com.spawellness.repository.AppointmentRepository;
import com.spawellness.repository.ScheduleRepository;
import com.spawellness.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    ScheduleService(ScheduleRepository scheduleRepository, UserRepository userRepository, AppointmentRepository appointmentRepository) {
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    private void validateSchedule(Specialist specialist, ScheduleDTO scheduleDTO, List<ScheduleDTO> schedulesWithErrors,
                                  List<Schedule> schedules) {
        LocalDate date = LocalDate.parse(scheduleDTO.getDate());
        LocalTime startTime = LocalTime.parse(scheduleDTO.getStartTime());
        LocalTime endTime = LocalTime.parse(scheduleDTO.getEndTime());

        if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
            schedulesWithErrors.add(scheduleDTO);
        }
        List<Schedule> existingSchedules = scheduleRepository.findByDateAndSpecialist(date, specialist);

        if (existingSchedules.isEmpty()) {
            schedules.add(new Schedule(date, startTime, endTime, specialist));
        }
        for (Schedule existing : existingSchedules) {
            if (startTime.isBefore(existing.getEndTime()) &&
                    endTime.isAfter(existing.getStartTime())) {
                schedulesWithErrors.add(scheduleDTO);
            } else {
                schedules.add(new Schedule(date, startTime, endTime, specialist));
            }
        }
    }

    private void handleErrors(List<ScheduleDTO> schedulesWithErrors, Specialist specialist) {
        if (!schedulesWithErrors.isEmpty()) {
            StringBuilder generatedError = new StringBuilder("Не може да бъде създаден график за специалист " +
                    specialist.getName());
            for (ScheduleDTO scheduleDTO : schedulesWithErrors) {
                generatedError.append(" за дата ")
                        .append(scheduleDTO.getDate())
                        .append(" и период ")
                        .append(scheduleDTO.getStartTime())
                        .append(" - ")
                        .append(scheduleDTO.getEndTime());
            }
            throw new IllegalArgumentException(generatedError.toString());
        }
    }

    public List<ScheduleDTO> getAllSchedulesBySpecialist(Long specialistId) {
        List<Schedule> schedules = scheduleRepository.findBySpecialist_IdOrderByDateAscStartTimeAsc(specialistId);
        List<ScheduleDTO> scheduleDTOList = new ArrayList<>();
        for (Schedule schedule : schedules) {
            scheduleDTOList.add(new ScheduleDTO(schedule.getId(),
                    schedule.getDate().toString(), schedule.getStartTime().toString(), schedule.getEndTime().toString()));
        }
        return scheduleDTOList;
    }

    public void update(Long id, ScheduleDTO scheduleDTO) {
        Schedule schedule = scheduleRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Не е намерен график с id " + id));

        LocalTime startTime = LocalTime.parse(scheduleDTO.getStartTime());
        LocalTime endTime = LocalTime.parse(scheduleDTO.getEndTime());

        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Крайният час трябва да е след началния.");
        }

        List<Appointment> appointments = appointmentRepository.findBySchedule_Id(id);
        for (Appointment appointment : appointments) {
            LocalTime appointmentStartTime = appointment.getStartDateTime().toLocalTime();
            LocalTime appointmentEndTime = appointment.getEndDateTime().toLocalTime();

            if (appointmentStartTime.isBefore(startTime) || appointmentEndTime.isAfter(endTime)) {
                throw new ConflictException(
                        "Графикът не може да бъде променен, защото има резервация, която не попада в новите работни часове на специалиста.");
            }
        }

        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);

        scheduleRepository.save(schedule);
    }

    public void delete(Long id) {
        Schedule schedule = scheduleRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Не е намерен график с id " + id));

        List<Appointment> appointments = appointmentRepository.findBySchedule_Id(id);
        if(!appointments.isEmpty()) {
            throw new ConflictException(
                    "Графикът не може да бъде изтрит, защото има резервации за този ден.");
        }

        scheduleRepository.delete(schedule);
    }

    public void create(Long specialistId, List<ScheduleDTO> scheduleDTOs) {
        Specialist specialist = (Specialist) userRepository.findById(specialistId)
                .orElseThrow(() -> new UserNotFound("Не е намерен специалист с id " + specialistId));

        List<Schedule> schedules = new ArrayList<>();
        List<ScheduleDTO> schedulesWithErrors = new ArrayList<>();

        for (ScheduleDTO scheduleDTO : scheduleDTOs) {
            validateSchedule(specialist, scheduleDTO, schedulesWithErrors, schedules);
        }

        handleErrors(schedulesWithErrors, specialist);

        scheduleRepository.saveAll(schedules);
    }
}
