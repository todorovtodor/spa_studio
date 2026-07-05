package com.spawellness.dto;

public class ReceptionistDTO extends UserDTO {
    private final String spaStudio;
    private final String spaStudioId;

    public ReceptionistDTO(String id, String name, String email, String phone,
                           String role, String spaStudio, String spaStudioId) {
        super(id, name, email, phone, role);
        this.spaStudio = spaStudio;
        this.spaStudioId = spaStudioId;
    }

    public String getSpaStudio() {
        return spaStudio;
    }

    public String getSpaStudioId() {
        return spaStudioId;
    }
}

