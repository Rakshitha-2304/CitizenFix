package com.citizenfix.insights_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateRecorded;

    @Column(nullable = false)
    private Long complaintsCrated;

    @Column(nullable = false)
    private Long complaintsResolved;

    @Column(nullable = false)
    private Long complaintsEscalated;

    @Column
    private Double averageResolutionTime;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}