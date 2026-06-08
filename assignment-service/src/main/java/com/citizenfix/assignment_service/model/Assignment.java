package com.citizenfix.assignment_service.model;

import com.citizenfix.assignment_service.enums.AssignmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long complaintId;

    @Column(nullable=false)
    private Long assignedOfficialId;

    @Column
    private Long previousOfficialId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;

    @Column
    private String category;

    @Column
    private String remarks;

    @Column(nullable=false, updatable=false)
    private LocalDateTime assignedAt;

    @Column
    private LocalDateTime acceptedAt;

    @Column
    private LocalDateTime rejectedAt;

    @Column
    private LocalDateTime reassignedAt;

    @Column
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
        status = AssignmentStatus.ASSIGNED;
    }
}
