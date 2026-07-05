package com.spawellness.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSpecialistDTO(@NotBlank String name, @NotBlank String email,
                                  @NotBlank @Size(min = 6) String password, @NotBlank String phone,
                                  @NotBlank Long spaStudioId, @NotBlank String profession) {
    public CreateSpecialistDTO(String name, String email, String password, String phone, Long spaStudioId, String profession) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.spaStudioId = spaStudioId;
        this.profession = profession;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String email() {
        return email;
    }

    @Override
    public String password() {
        return password;
    }

    @Override
    public String phone() {
        return phone;
    }

    @Override
    public Long spaStudioId() {
        return spaStudioId;
    }

    @Override
    public String profession() {
        return profession;
    }
}
