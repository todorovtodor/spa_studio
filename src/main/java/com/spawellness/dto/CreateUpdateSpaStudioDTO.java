package com.spawellness.dto;

public class CreateUpdateSpaStudioDTO {
    private String name;
    private String address;
    private String managerEmail;

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getManagerEmail() {
        return managerEmail;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setManager(String managerEmail) {
        this.managerEmail = managerEmail;
    }
}
