package com.spawellness.dto;

public class SpaStudioDTO {
    private String id;
    private String name;
    private String address;
    private String manager;
    private final String displayName;

    public SpaStudioDTO(String id, String name, String address, String manager) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.manager = manager;
        this.displayName = name + " - " + address;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLocation(String location) {
        this.address = location;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getManager() {
        return manager;
    }

    public String getDisplayName() {
        return displayName;
    }
}
