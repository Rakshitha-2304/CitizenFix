package com.citizenfix.insights_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "insight_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsightSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long totalComplaints;

    @Column(nullable = false)
    private Long openComplaints;

    @Column(nullable = false)
    private Long assignedComplaints;

    @Column(nullable = false)
    private Long inProgressComplaints;

    @Column(nullable = false)
    private Long resolvedComplaints;

    @Column(nullable = false)
    private Long closedComplaints;

    @Column(nullable = false)
    private Long escalatedComplaints;

    @Column
    private Double averageResolutionTime;  // in hours

    @Column
    private Double averageResponseTime;  // in hours

    @Column(nullable = false)
    private Double resolutionRate;  // percentage

    @Column(nullable = false, updatable = false)
    private LocalDateTime capturedAt;

    @PrePersist
    protected void onCreate() {
        capturedAt = LocalDateTime.now();
    }
}