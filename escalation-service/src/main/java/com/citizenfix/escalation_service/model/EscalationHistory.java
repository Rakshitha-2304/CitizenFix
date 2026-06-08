package com.citizenfix.escalation_service.model;

import com.citizenfix.escalation_service.enums.EscalationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "escalation_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EscalationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long escalationId;

    @Column(nullable = false)
    private Long complaintId;

    @Column(nullable = false)
    private String action;  // Status change or action taken

    @Column(nullable = false)
    private EscalationStatus oldStatus;

    @Column(nullable = false)
    private EscalationStatus newStatus;

    @Column
    private String remarks;

    @Column
    private Long changedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime changedAt;

    @PrePersist
    protected void onCreate() {
        changedAt = LocalDateTime.now();
    }
}