package com.example.moviebooking.auditservice.controller;

import com.example.moviebooking.auditservice.dto.AuditEventRequest;
import com.example.moviebooking.auditservice.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Called by the gateway only. Never routed publicly. */
@RestController
@RequestMapping("/internal/audit")
@RequiredArgsConstructor
public class InternalAuditController {

    private final AuditLogService auditLogService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void record(@RequestBody AuditEventRequest event) {
        auditLogService.log(event.getUsername(), event.getMethod(), event.getEndpoint(),
                event.getStatus(), event.getMessage());
    }
}