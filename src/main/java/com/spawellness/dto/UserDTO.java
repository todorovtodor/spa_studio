package com.spawellness.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;

public class UserDTO {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String role;
    @Nullable
    private String spaStudio;
    @Nullable
    private String profession;
    @Nullable
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // accepted on update, never serialized
    private String password;

    public UserDTO() {}

    public UserDTO(String id, String name, String email, String phone, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    @Nullable
    public String getSpaStudio() {
        return spaStudio;
    }

    @Nullable
    public String getProfession() {
        return profession;
    }

    @Nullable
    public String getPassword() {
        return password;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setSpaStudio(@Nullable String spaStudio) {
        this.spaStudio = spaStudio;
    }

    public void setProfession(@Nullable String profession) {
        this.profession = profession;
    }
}
