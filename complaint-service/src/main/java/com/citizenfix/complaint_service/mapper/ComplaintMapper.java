package com.citizenfix.complaint_service.mapper;

import com.citizenfix.complaint_service.dto.ComplaintResponse;
import com.citizenfix.complaint_service.dto.CreateComplaintRequest;
import com.citizenfix.complaint_service.enums.ComplaintStatus;
import com.citizenfix.complaint_service.model.Complaint;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ComplaintMapper {
    //converting CreateComplaintRequest to Complaint entity
    public Complaint createRequestToComplaint(CreateComplaintRequest request, Long citizenId){
        return Complaint.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .category(request.getCategory())
                .priority(request.getPriority())
                .attachmentUrl(request.getAttachmentUrl())
                .citizenId(citizenId)
                .status(ComplaintStatus.OPEN)
                .build();
    }

    //converting complaint entity to complaintresponse
    public ComplaintResponse complaintToResponse(Complaint complaint){
        return ComplaintResponse.builder()
                .id(complaint.getId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .location(complaint.getLocation())
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .category(complaint.getCategory())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .citizenId(complaint.getCitizenId())
                .assignedOfficialId(complaint.getAssignedOfficialId())
                .attachmentUrl(complaint.getAttachmentUrl())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .resolvedAt(complaint.getResolvedAt())
                .build();
    }
}
