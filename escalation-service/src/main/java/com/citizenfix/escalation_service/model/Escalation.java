package com.citizenfix.escalation_service.model;

import com.citizenfix.escalation_service.enums.EscalationLevel;
import com.citizenfix.escalation_service.enums.EscalationReason;
import com.citizenfix.escalation_service.enums.EscalationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "escalations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Escalation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long complaintId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EscalationLevel escalationLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EscalationReason reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EscalationStatus status;

    @Column(nullable = false)
    private Long escalatedBy;  // User who escalated

    @Column
    private Long assignedToUser;  // User handling the escalation

    @Column(nullable = false)
    private String description;

    @Column
    private String resolutionNotes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime escalatedAt;

    @Column
    private LocalDateTime acknowledgedAt;

    @Column
    private LocalDateTime resolvedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        escalatedAt = LocalDateTime.now();
        status = EscalationStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}