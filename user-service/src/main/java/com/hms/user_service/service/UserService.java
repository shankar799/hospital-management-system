package com.hms.user_service.service;

import com.hms.user_service.dto.CreateUserRequest;
import com.hms.user_service.dto.UpdateUserRequest;
import com.hms.user_service.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse create(CreateUserRequest req);
    UserResponse getById(Long id);
    UserResponse getByUsername(String username);
    List<UserResponse> getAll();
    UserResponse update(Long id, UpdateUserRequest req);
    void delete(Long id);
}
