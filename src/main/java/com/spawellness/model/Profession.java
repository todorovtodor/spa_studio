package com.spawellness.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "professions")
public class Profession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "profession")
    private List<Specialist> specialists = new ArrayList<Specialist>();

    public Profession() {
    }

    public Profession(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Specialist> getSpecialists() {
        return specialists;
    }

    public void addSpecialist(Specialist specialist) {
        this.specialists.add(specialist);
        specialist.setProfession(this);
    }

    @Override
    public String toString() {
        return "Profession{" +
                "name='" + name + '\'' +
                '}';
    }
}