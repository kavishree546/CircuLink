package com.circulink.service;

import com.circulink.dto.UpdateProfileRequest;
import com.circulink.dto.UserProfileDto;
import com.circulink.exception.ResourceNotFoundException;
import com.circulink.model.CollectorUser;
import com.circulink.model.User;
import com.circulink.repository.UserRepository;
import com.circulink.util.ValidationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    public UserProfileDto getProfile(String username) {
        return toDto(getByUsername(username));
    }

    @Transactional
    public UserProfileDto updateProfile(String username, UpdateProfileRequest request) {
        User user = getByUsername(username);
        ValidationUtil.validatePhone(request.getPhone());

        user.setPhone(request.getPhone().trim());
        user.setZone(request.getZone().trim());
        user.setAddress(request.getAddress());

        if (user instanceof CollectorUser collector) {
            collector.setVehicleNumber(request.getVehicleNumber());
        }

        User saved = userRepository.save(user);
        auditService.log(saved.getId(), "PROFILE_UPDATED", "User", saved.getId(),
                "Updated profile and zone to " + saved.getZone());
        return toDto(saved);
    }

    public UserProfileDto toDto(User user) {
        String vehicle = (user instanceof CollectorUser collector) ? collector.getVehicleNumber() : null;
        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                user.getZone(),
                user.getAddress(),
                vehicle,
                user.getCapabilities(),
                user.getCreatedAt()
        );
    }
}
