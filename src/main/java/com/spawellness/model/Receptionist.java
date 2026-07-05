package com.spawellness.model;

import com.spawellness.enums.Role;
import jakarta.persistence.*;

@Entity
@Table
public class Receptionist extends User {
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "spa_studio_id")
    private SpaStudio spaStudio;

    public Receptionist() {
    }

    public Receptionist(String name, String email, String password, String phone, SpaStudio spaStudio) {
        super(name, email, password, phone, Role.RECEPTIONIST);
        this.spaStudio = spaStudio;
    }

    public SpaStudio getSpaStudio() {
        return spaStudio;
    }

    public void setSpaStudio(SpaStudio spaStudio) {
        this.spaStudio = spaStudio;
    }

    @Override
    public String toString() {
        return "Receptionist{" +
                super.toString() +
                "spaStudio=" + spaStudio +
                '}';
    }
}
