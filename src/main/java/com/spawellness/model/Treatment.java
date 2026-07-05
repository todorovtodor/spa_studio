package com.spawellness.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "treatment")
public class Treatment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, name = "duration_in_minutes")
    private int duration;

    @Column(nullable = false)
    private BigDecimal price;

    @ManyToMany
    @JoinTable(
            name = "service_specialist",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "specialist_id")
    )
    private List<Specialist> specialists = new ArrayList<>();

    @OneToMany(mappedBy = "treatment")
    private final List<Appointment> appointments = new ArrayList<>();

    public Treatment() {
    }

    public Treatment(Long id, String name, String description, int duration) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.duration = duration;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getDuration() {
        return duration;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public List<Specialist> getSpecialist() {
        return specialists;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void addSpecialist(Specialist specialist) {
        if (!this.specialists.contains(specialist)) {
            this.specialists.add(specialist);
            specialist.addService(this);
        }
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setSpecialists(List<Specialist> specialists) {
        this.specialists = specialists;
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
        appointment.setTreatment(this);
    }
}
