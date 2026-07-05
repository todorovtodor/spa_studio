package com.spawellness.dto;

import java.time.LocalDateTime;

public class FreeTimeSlotsDTO {
    private Long specialistId;
    private String specialistName;
    private LocalDateTime start;
    private LocalDateTime end;
    private String serviceName;
    private String servicePrice;
    private int serviceDuration;

    public FreeTimeSlotsDTO() {}

    public FreeTimeSlotsDTO(Long specialistId, String specialistName, LocalDateTime start, LocalDateTime end,
                            String serviceName, String servicePrice, int serviceDuration) {
        this.specialistId = specialistId;
        this.specialistName = specialistName;
        this.start = start;
        this.end = end;
        this.serviceName = serviceName;
        this.servicePrice = servicePrice;
        this.serviceDuration = serviceDuration;
    }

    public Long getSpecialistId() {
        return specialistId;
    }

    public String getSpecialistName() {
        return specialistName;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getServicePrice() {
        return servicePrice;
    }

    public void setSpecialistId(Long specialistId) {
        this.specialistId = specialistId;
    }

    public void setSpecialistName(String specialistName) {
        this.specialistName = specialistName;
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public int getServiceDuration() {
        return serviceDuration;
    }

    public void setServiceDuration(int serviceDuration) {
        this.serviceDuration = serviceDuration;
    }
}
