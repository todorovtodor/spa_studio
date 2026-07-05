package com.spawellness.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "spa_studio")
public class SpaStudio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "manager_id")
    private User manager;

    @Transient
    private String displayName;

    @OneToMany(mappedBy = "spaStudio", cascade = CascadeType.PERSIST)
    private final List<Specialist> specialists = new ArrayList<>();

    @OneToMany(mappedBy = "spaStudio", cascade = CascadeType.PERSIST)
    private final List<Receptionist> receptionists = new ArrayList<>();

    public SpaStudio() {
    }

    public SpaStudio(Long id, String name, String address, User manager) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.manager = manager;
        this.displayName = name + " - " + address;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Specialist> getSpecialists() {
        return specialists;
    }

    public void addSpecialist(Specialist specialist) {
        this.specialists.add(specialist);
        specialist.setSpaStudio(this);
    }

    public List<Receptionist> getReceptionist() {
        return receptionists;
    }

    public void addReceptionist(Receptionist receptionist) {
        this.receptionists.add(receptionist);
        receptionist.setSpaStudio(this);
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public String getDisplayName() {
        return this.name + " - " + this.address;
    }

    @Override
    public String toString() {
        return "SpaStudio{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", manager=" + manager +
                '}';
    }

}
