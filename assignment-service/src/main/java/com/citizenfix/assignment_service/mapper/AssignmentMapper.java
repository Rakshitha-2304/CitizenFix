package com.citizenfix.assignment_service.mapper;

import com.citizenfix.assignment_service.dto.AssignmentResponse;
import com.citizenfix.assignment_service.model.Assignment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AssignmentMapper {
    public AssignmentResponse assignmentToResponse(Assignment assignment){
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaintId())
                .assignedOfficialId(assignment.getAssignedOfficialId())
                .previousOfficialId(assignment.getPreviousOfficialId())
                .status(assignment.getStatus())
                .category(assignment.getCategory())
                .remarks(assignment.getRemarks())
                .assignedAt(assignment.getAssignedAt())
                .acceptedAt(assignment.getAcceptedAt())
                .rejectedAt(assignment.getRejectedAt())
                .reassignedAt(assignment.getReassignedAt())
                .completedAt(assignment.getCompletedAt())
                .build();
    }
}
