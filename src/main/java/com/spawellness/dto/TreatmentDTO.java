package com.spawellness.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public class TreatmentDTO {
    private Long id;
    private String name;
    private String description;
    private int duration;
    private String price;

    @NotNull
    private List<SpecialistDTO> specialists;

    public TreatmentDTO(Long id, String name, String description, int duration, String price, List<SpecialistDTO> specialists) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.duration = duration;
        this.price = price;
        this.specialists = specialists;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public List<SpecialistDTO> getSpecialists() {
        return specialists;
    }

    public void setSpecialists(List<SpecialistDTO> specialists) {
        this.specialists = specialists;
    }
}
