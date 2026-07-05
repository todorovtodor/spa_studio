package com.spawellness.dto;

public class AppointmentDTO {
    private Long id;
    private String startDateTime;
    private String endDateTime;
    private String customerEmail;
    private Long serviceId;
    private String serviceName;
    private Long specialistId;
    private String spaStudioName;
    private String specialistName;
    private String customerName;
    private String customerPhone;
    private String status;

    public AppointmentDTO() {
    }

    public Long getId() {
        return id;
    }

    public String getStartDateTime() {
        return startDateTime;
    }

    public String getEndDateTime() {
        return endDateTime;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public Long getSpecialistId() {
        return specialistId;
    }

    public String getSpaStudioName() {
        return spaStudioName;
    }

    public String getSpecialistName() {
        return specialistName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setStartDateTime(String startDateTime) {
        this.startDateTime = startDateTime;
    }

    public void setEndDateTime(String endDateTime) {
        this.endDateTime = endDateTime;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public void setSpecialistId(Long specialistId) {
        this.specialistId = specialistId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSpecialistName(String specialistName) {
        this.specialistName = specialistName;
    }

    public void setSpaStudioName(String spaStudioName) {
        this.spaStudioName = spaStudioName;
    }
}
