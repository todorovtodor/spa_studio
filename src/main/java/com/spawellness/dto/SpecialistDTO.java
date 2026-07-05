package com.spawellness.dto;

public class SpecialistDTO extends UserDTO {
    private String spaStudio;
    private String profession;

    public SpecialistDTO(String id, String name, String email, String phone, String role,
                         String spaStudio, String profession) {
        super(id, name, email, phone, role);
        this.spaStudio = spaStudio;
        this.profession = profession;
    }

    public String getSpaStudio() {
        return spaStudio;
    }

    public void setSpaStudio(String spaStudio) {
        this.spaStudio = spaStudio;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }
}
