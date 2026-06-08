package com.citizenfix.complaint_service.service;

import com.citizenfix.complaint_service.dto.*;
import com.citizenfix.complaint_service.enums.ComplaintStatus;
import com.citizenfix.complaint_service.events.ComplaintCreatedEvent;
import com.citizenfix.complaint_service.events.ComplaintStatusUpdatedEvent;
import com.citizenfix.complaint_service.exception.ComplaintNotFoundException;
import com.citizenfix.complaint_service.exception.InvalidComplaintException;
import com.citizenfix.complaint_service.mapper.ComplaintMapper;
import com.citizenfix.complaint_service.model.Complaint;
import com.citizenfix.complaint_service.repository.ComplaintRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final ComplaintMapper complaintMapper;
    private final KafkaProducerService kafkaProducerService;

    @Transactional
    public ComplaintResponse createComplaint(CreateComplaintRequest request, Long citizenId){
        log.info("Creating complaint for citizen: {}", citizenId);
        try{
            Complaint complaint = complaintMapper.createRequestToComplaint(request, citizenId);

            Complaint savedComplaint = complaintRepository.save(complaint);
            log.info("Complaint created successfully with ID: {}", savedComplaint.getId());
            ComplaintCreatedEvent event = ComplaintCreatedEvent.builder()
                    .complaintId(savedComplaint.getId())
                    .title(savedComplaint.getTitle())
                    .description(savedComplaint.getDescription())
                    .location(savedComplaint.getLocation())
                    .latitude(savedComplaint.getLatitude())
                    .longitude(savedComplaint.getLongitude())
                    .category(savedComplaint.getCategory())
                    .priority(savedComplaint.getPriority())
                    .citizenId(savedComplaint.getCitizenId())
                    .createdAt(savedComplaint.getCreatedAt())
                    .build();
            kafkaProducerService.publishComplaintCreatedEvent(event);
            return complaintMapper.complaintToResponse(savedComplaint);
        } catch (Exception e) {
            log.error("Error creating complaint: {}", e.getMessage(), e);
            throw new InvalidComplaintException("Failed to create complaint");
        }
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long id){
        log.info("Fetching complaint with ID: {}", id);
        Complaint complaint=complaintRepository.findById(id)
                .orElseThrow(()->{
                    log.warn("Complaint not found with ID: {}", id);
                    return new ComplaintNotFoundException("Complaint not found");
                });
        return complaintMapper.complaintToResponse(complaint);
    }

    @Transactional(readOnly = true)
    public ComplaintListResponse getMyComplaints(Long citizenId, int page, int size){
        log.info("Fetching complaints for citizen: {}", citizenId);
        Pageable pageable= PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Complaint> complaints=complaintRepository.findByCitizenId(citizenId, pageable);
        Page<ComplaintResponse> responses=complaints.map(complaintMapper::complaintToResponse);
        return ComplaintListResponse.formPage(responses);
    }

    @Transactional(readOnly = true)
    public ComplaintListResponse getAssignedComplaints(Long officialId, int page, int size){
        log.info("Fetching assigned complaints for official: {}", officialId);
        Pageable pageable=PageRequest.of(page,size, Sort.by("createdAt").descending());
        Page<Complaint> complaints=complaintRepository.findByAssignedOfficialId(officialId, pageable);
        Page<ComplaintResponse> responses=complaints.map(complaintMapper::complaintToResponse);
        return ComplaintListResponse.formPage(responses);
    }

    @Transactional(readOnly = true)
    public ComplaintListResponse getAllComplaints(int page, int size){
        log.info("Fetching all complaints - Page: {}, Size: {}",page, size);
        Pageable pageable=PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Complaint> complaints=complaintRepository.findAll(pageable);
        Page<ComplaintResponse> responses=complaints.map(complaintMapper::complaintToResponse);
        return ComplaintListResponse.formPage(responses);
    }

    @Transactional
    public ComplaintResponse updateComplaintStatus(Long id, UpdateStatusRequest request, Long userId, String userRole){
        log.info("Updating complaint status for complaint ID: {} by user: {} with role: {}", id, userId, userRole);
        Complaint complaint=complaintRepository.findById(id)
                .orElseThrow(()->{
                    log.warn("Complaint not found with Id: {}", id);
                    return new ComplaintNotFoundException("Complaint not found");
                });

        // Allow ADMIN to bypass assignment check, or check if official is assigned
        boolean isAdmin = "ADMIN".equalsIgnoreCase(userRole);
        if(!isAdmin && complaint.getAssignedOfficialId()!=null && !complaint.getAssignedOfficialId().equals(userId)){
            log.warn("Official {} is not assigned to complaint {}", userId, id);
            throw new InvalidComplaintException("You are not assigned to this complaint");
        }

        validateStatusTransition(complaint.getStatus(), request.getStatus());
        ComplaintStatus oldStatus=complaint.getStatus();
        complaint.setStatus(request.getStatus());

        if(request.getStatus()==ComplaintStatus.RESOLVED){
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);
        log.info("Complaint status updated successfully from {} to {}", oldStatus, request.getStatus());

        ComplaintStatusUpdatedEvent event= ComplaintStatusUpdatedEvent.builder()
                .complaintId(updatedComplaint.getId())
                .oldStatus(oldStatus)
                .newStatus(updatedComplaint.getStatus())
                .assignedOfficialId(updatedComplaint.getAssignedOfficialId())
                .updatedAt(updatedComplaint.getUpdatedAt())
                .build();
        kafkaProducerService.publishComplaintStatusUpdatedEvent(event);
        return complaintMapper.complaintToResponse(updatedComplaint);
    }

    @Transactional(readOnly = true)
    public ComplaintListResponse filterComplaints(ComplaintFilterRequest filter){
        log.info("Filtering complaints with filters: {}", filter);
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), Sort.by(filter.getSortBy()).descending());
        Page<Complaint> complaints;

        if(filter.getStatus()!=null && filter.getCategory()!=null){
            complaints=complaintRepository.findByStatusAndCategory(filter.getStatus(), filter.getCategory(), pageable);
        }else if(filter.getStatus()!=null){
            complaints=complaintRepository.findByStatus(filter.getStatus(), pageable);
        }else if(filter.getCategory()!=null){
            complaints=complaintRepository.findByCategory(filter.getCategory(), pageable);
        }else{
            complaints=complaintRepository.findAll(pageable);
        }
        Page<ComplaintResponse> responses = complaints.map(complaintMapper::complaintToResponse);
        return ComplaintListResponse.formPage(responses);
    }

    private void validateStatusTransition(ComplaintStatus currentStatus, ComplaintStatus newStatus){
        if(currentStatus==newStatus) return;

        switch (currentStatus) {
            case OPEN:
                if (newStatus == ComplaintStatus.ASSIGNED || newStatus == ComplaintStatus.IN_PROGRESS || newStatus == ComplaintStatus.CLOSED) return;
                break;
            case ASSIGNED:
                if (newStatus == ComplaintStatus.IN_PROGRESS || newStatus == ComplaintStatus.CLOSED) return;
                break;
            case IN_PROGRESS:
                if (newStatus == ComplaintStatus.RESOLVED || newStatus == ComplaintStatus.CLOSED) return;
                break;
            case RESOLVED:
                if (newStatus == ComplaintStatus.CLOSED) return;
                break;
            case CLOSED:
                // No transitions allowed from CLOSED
                break;
        }

        log.warn("Invalid status transition from {} to {}", currentStatus, newStatus);
        throw new InvalidComplaintException("Invalid status transition from " + currentStatus + " to " + newStatus);
    }

}
