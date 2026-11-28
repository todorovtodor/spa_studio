package com.spawellness;

import com.spawellness.model.*;
import com.spawellness.repository.*;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Builds rows with unique emails/names, so tests can share one database without cleaning up. */
@TestComponent
public class TestData {

    public static final String PASSWORD = "Secret123!";

    private final UserRepository users;
    private final ProfessionRepository professions;
    private final SpaStudioRepository studios;
    private final TreatmentRepository treatments;
    private final ScheduleRepository schedules;
    private final PasswordEncoder encoder;

    public TestData(UserRepository users, ProfessionRepository professions, SpaStudioRepository studios,
                    TreatmentRepository treatments, ScheduleRepository schedules, PasswordEncoder encoder) {
        this.users = users;
        this.professions = professions;
        this.studios = studios;
        this.treatments = treatments;
        this.schedules = schedules;
        this.encoder = encoder;
    }

    public static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public Customer customer() {
        return users.save(new Customer("Client", unique("client") + "@test.bg", encoder.encode(PASSWORD), "0888000000"));
    }

    public Admin admin() {
        return users.save(new Admin("Boss", unique("admin") + "@test.bg", encoder.encode(PASSWORD), "0888000001"));
    }

    @Transactional // Specialist cascades PERSIST to its studio/profession, so they must still be managed here
    public Specialist specialist() {
        return specialistIn(studios.save(new SpaStudio(null, unique("Studio"), "Sofia", null)));
    }

    @Transactional
    public Specialist specialistIn(SpaStudio studio) {
        Profession profession = professions.save(new Profession(unique("Masseur")));
        return users.save(new Specialist("Spec", unique("spec") + "@test.bg", encoder.encode(PASSWORD), "0888000002",
                studios.findById(studio.getId()).orElseThrow(), profession));
    }

    @Transactional
    public Receptionist receptionistOf(SpaStudio studio) {
        return users.save(new Receptionist("Desk", unique("desk") + "@test.bg", encoder.encode(PASSWORD), "0888000003",
                studios.findById(studio.getId()).orElseThrow()));
    }

    public Treatment treatment(int minutes) {
        Treatment treatment = new Treatment(null, unique("Massage"), "test", minutes);
        treatment.setPrice(BigDecimal.TEN);
        return treatments.save(treatment);
    }

    public Schedule schedule(Specialist specialist, LocalDate date, String from, String to) {
        return schedules.save(new Schedule(date, LocalTime.parse(from), LocalTime.parse(to), specialist));
    }
}
