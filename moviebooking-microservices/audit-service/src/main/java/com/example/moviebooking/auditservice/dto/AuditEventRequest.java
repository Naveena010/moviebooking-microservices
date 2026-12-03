package com.example.moviebooking.auditservice.dto;

import lombok.Data;

@Data
public class AuditEventRequest {
    private String username;
    private String method;
    private String endpoint;
    private int status;
    private String message;
}