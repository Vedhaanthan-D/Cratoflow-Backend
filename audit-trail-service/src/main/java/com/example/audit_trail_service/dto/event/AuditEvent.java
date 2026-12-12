package com.example.audit_trail_service.dto.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.bson.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    private String eventId;

    private String objectId;

    private String action;

    private String userName;

    private String description;

    private String currentStatus;

    private Instant timestamp;

    private Document newValue;

    private Document oldValue;
}
