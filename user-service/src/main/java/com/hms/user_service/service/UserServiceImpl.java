package com.hms.user_service.service;
import com.hms.user_service.dto.*;
import com.hms.user_service.entity.UserProfile;
import com.hms.user_service.enums.Role;
import com.hms.user_service.exception.ResourceNotFoundException;
import com.hms.user_service.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserProfileRepository repo;
    public UserServiceImpl(UserProfileRepository repo) { this.repo = repo; }

    @Override
    public UserResponse create(CreateUserRequest req) {
        if (repo.existsByUsername(req.getUsername())) throw new IllegalArgumentException("Username exists");
        if (repo.existsByEmail(req.getEmail())) throw new IllegalArgumentException("Email exists");

        UserProfile e = UserProfile.builder()
                .authUserId(req.getAuthUserId())
                .fullName(req.getFullName())
                .username(req.getUsername())
                .email(req.getEmail())
                .phone(req.getPhone())
                .age(req.getAge())
                .gender(req.getGender())
                .address(req.getAddress())
                .role(req.getRole() != null ? req.getRole() : Role.ROLE_PATIENT)
                .build();
        return toDto(repo.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        UserProfile e = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return toDto(e);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getByUsername(String username) {
        UserProfile e = repo.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return toDto(e);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public UserResponse update(Long id, UpdateUserRequest req) {
        UserProfile e = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        e.setFullName(req.getFullName());
        e.setPhone(req.getPhone());
        e.setAge(req.getAge());
        e.setGender(req.getGender());
        e.setAddress(req.getAddress());
        return toDto(repo.save(e));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("User not found: " + id);
        repo.deleteById(id);
    }

    private UserResponse toDto(UserProfile e) {
        return UserResponse.builder()
                .id(e.getId())
                .authUserId(e.getAuthUserId())
                .fullName(e.getFullName())
                .username(e.getUsername())
                .email(e.getEmail())
                .phone(e.getPhone())
                .age(e.getAge())
                .gender(e.getGender())
                .address(e.getAddress())
                .build();
    }
}
