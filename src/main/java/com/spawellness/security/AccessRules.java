package com.spawellness.security;

import com.spawellness.dto.SpecialistDTO;
import com.spawellness.dto.TreatmentDTO;
import com.spawellness.model.Receptionist;
import com.spawellness.model.SpaStudio;
import com.spawellness.model.Specialist;
import com.spawellness.repository.AppointmentRepository;
import com.spawellness.repository.ScheduleRepository;
import com.spawellness.repository.TreatmentRepository;
import com.spawellness.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.spawellness.enums.Role.*;

/**
 * Ownership rules used from @PreAuthorize as {@code @access.xxx(authentication.principal, ...)}.
 * Role-only rules stay in SecurityConfig; this class answers "is it *yours*?":
 * an admin may do everything, a receptionist only inside their own studio, a specialist only for themselves.
 * An unknown id is let through for admins (so they get the service's 404) and denied for everyone else.
 */
@Component("access")
@Transactional(readOnly = true)
public class AccessRules {

    private final UserRepository users;
    private final ScheduleRepository schedules;
    private final AppointmentRepository appointments;
    private final TreatmentRepository treatments;

    public AccessRules(UserRepository users, ScheduleRepository schedules,
                       AppointmentRepository appointments, TreatmentRepository treatments) {
        this.users = users;
        this.schedules = schedules;
        this.appointments = appointments;
        this.treatments = treatments;
    }

    /** Edit a studio or add staff to it: admin, or a receptionist of that studio. */
    public boolean studio(AuthUser user, Long studioId) {
        if (user.role() == ADMIN) return true;
        return user.role() == RECEPTIONIST && studioId != null && studioId.equals(receptionistStudioId(user));
    }

    /** Manage a specialist (profile, schedule, bookings): admin, the specialist, or a receptionist of their studio. */
    public boolean specialist(AuthUser user, Long specialistId) {
        if (user.role() == ADMIN) return true;
        if (user.role() == SPECIALIST) return user.id().equals(specialistId);
        if (user.role() != RECEPTIONIST || specialistId == null) return false;
        return users.findById(specialistId)
                .filter(Specialist.class::isInstance)
                .map(s -> studio(user, idOf(((Specialist) s).getSpaStudio())))
                .orElse(false);
    }

    /** Read a profile: yourself, or someone you manage. */
    public boolean user(AuthUser user, Long userId) {
        return user.id().equals(userId) || specialist(user, userId);
    }

    public boolean schedule(AuthUser user, Long scheduleId) {
        return schedules.findById(scheduleId)
                .map(s -> specialist(user, s.getSpecialist().getId()))
                .orElse(user.role() == ADMIN);
    }

    /** Change an appointment: its customer, or whoever manages its specialist. */
    public boolean appointment(AuthUser user, Long appointmentId) {
        return appointments.findById(appointmentId)
                .map(a -> (a.getCustomer() != null && a.getCustomer().getId().equals(user.id()))
                        || specialist(user, a.getSpecialist().getId()))
                .orElse(user.role() == ADMIN);
    }

    /**
     * Create, edit or delete a treatment. A treatment belongs to the studios of its specialists, so a receptionist
     * may touch it only when every specialist involved (current ones and the requested ones) works in their studio.
     */
    public boolean treatment(AuthUser user, Long treatmentId, TreatmentDTO changes) {
        if (user.role() == ADMIN) return true;
        if (user.role() != RECEPTIONIST) return false;

        List<Long> specialistIds = new ArrayList<>();
        if (treatmentId != null) {
            var treatment = treatments.findById(treatmentId);
            if (treatment.isEmpty()) return false;
            treatment.get().getSpecialist().forEach(s -> specialistIds.add(s.getId()));
        }
        if (changes != null && changes.getSpecialists() != null) {
            for (SpecialistDTO s : changes.getSpecialists()) {
                specialistIds.add(Long.valueOf(s.getId()));
            }
        }
        return !specialistIds.isEmpty() && specialistIds.stream().allMatch(id -> specialist(user, id));
    }

    private Long receptionistStudioId(AuthUser user) {
        return users.findById(user.id())
                .filter(Receptionist.class::isInstance)
                .map(r -> idOf(((Receptionist) r).getSpaStudio()))
                .orElse(null);
    }

    private static Long idOf(SpaStudio studio) {
        return studio == null ? null : studio.getId();
    }
}
