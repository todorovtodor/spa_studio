package com.spawellness.model;

import com.spawellness.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table
public class Admin extends User {
    public Admin() {
    }

    public Admin(String name, String email, String password, String phone) {
        super(name, email, password, phone, Role.ADMIN);
    }
}
