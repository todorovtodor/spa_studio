package com.spawellness.model;

import com.spawellness.enums.Role;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Specialist extends User {
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "spa_studio_id")
    private SpaStudio spaStudio;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profession_id", nullable = false)
    private Profession profession;

    @OneToMany(mappedBy = "specialist")
    private final List<Appointment> appointments = new ArrayList<>();

    @ManyToMany(mappedBy = "specialists")
    private List<Treatment> treatments = new ArrayList<>();

    public Specialist() {
    }

    public Specialist(String name, String email, String password, String phone,
                      SpaStudio spaStudio, Profession profession) {
        super(name, email, password, phone, Role.SPECIALIST);
        this.spaStudio = spaStudio;
        this.profession = profession;
    }

    public SpaStudio getSpaStudio() {
        return spaStudio;
    }

    public void setSpaStudio(SpaStudio spaStudio) {
        this.spaStudio = spaStudio;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
    }

    public List<Treatment> getServices() {
        return treatments;
    }

    public void addService(Treatment treatment) {
        if (!this.treatments.contains(treatment)) {
            this.treatments.add(treatment);
            treatment.addSpecialist(this);
        }
    }

    public Profession getProfession() {
        return profession;
    }

    public void setProfession(Profession profession) {
        this.profession = profession;
    }
}
