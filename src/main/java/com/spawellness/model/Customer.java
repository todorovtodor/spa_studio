package com.spawellness.model;

import com.spawellness.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class Customer extends User {
    @OneToMany(mappedBy = "customer")
    private final List<Appointment> appointments = new ArrayList<Appointment>();

    public Customer() {
    }

    public Customer(String name, String email, String password, String phone) {
        super(name, email, password, phone, Role.CUSTOMER);
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
        appointment.setCustomer(this);
    }
}
