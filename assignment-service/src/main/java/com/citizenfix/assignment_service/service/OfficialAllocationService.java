package com.citizenfix.assignment_service.service;

import com.citizenfix.assignment_service.client.UserServiceClient;
import com.citizenfix.assignment_service.dto.UserDTO;
import com.citizenfix.assignment_service.enums.AssignmentStatus;
import com.citizenfix.assignment_service.exception.NoAvailableOfficialException;
import com.citizenfix.assignment_service.repository.AssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OfficialAllocationService {

    private final AssignmentRepository assignmentRepository;
    private final UserServiceClient userServiceClient;

    public Long findLeastBusyOfficial(String category) {
        log.info("Finding least busy official for category: {}", category);

        try {
            ResponseEntity<List<UserDTO>> response = userServiceClient.getOfficialsByCategory(category);

            if (response.getBody() == null || response.getBody().isEmpty()) {
                log.warn("No officials found for category: {}", category);
                throw NoAvailableOfficialException.forCategory(category);
            }

            List<UserDTO> officials = response.getBody();

            Long leastBusyOfficialId = officials.stream()
                    .min(Comparator.comparingLong(official -> 
                        assignmentRepository.countByAssignedOfficialIdAndStatusIn(
                            official.getId(), 
                            java.util.List.of(AssignmentStatus.ASSIGNED, AssignmentStatus.ACCEPTED)
                        )))
                    .map(UserDTO::getId)
                    .orElseThrow(() -> NoAvailableOfficialException.forCategory(category));

            log.info("Found least busy official: {}", leastBusyOfficialId);

            return leastBusyOfficialId;

        } catch (Exception ex) {
            log.error("Error finding official for category {}: {}", category, ex.getMessage(), ex);
            throw NoAvailableOfficialException.forCategory(category);
        }
    }

    public boolean isOfficialAvailable(Long officialId, String category) {
        try {
            log.info("Verifying official {} for category: {}", officialId, category);

            ResponseEntity<List<UserDTO>> response = userServiceClient.getOfficialsByCategory(category);

            if (response.getBody() == null) {
                return false;
            }

            return response.getBody().stream()
                    .anyMatch(user -> user.getId().equals(officialId));

        } catch (Exception ex) {
            log.error("Error verifying official: {}", ex.getMessage(), ex);
            return false;
        }
    }

    public UserDTO getOfficialDetails(Long officialId) {
        try {
            log.info("Fetching official details: {}", officialId);

            ResponseEntity<UserDTO> response = userServiceClient.getUserById(officialId);

            if (response.getBody() == null) {
                throw new RuntimeException("Official not found: " + officialId);
            }

            return response.getBody();

        } catch (Exception ex) {
            log.error("Error fetching official details: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to fetch official details", ex);
        }
    }
}