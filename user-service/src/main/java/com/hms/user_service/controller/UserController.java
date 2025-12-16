package com.hms.user_service.controller;

import com.hms.user_service.dto.*;
import com.hms.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ✅ Only ADMIN can create users
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userService.create(request));
    }

        // ✅ Admin, doctor, patient can view user details
        @GetMapping("/{id}")
        public ResponseEntity<UserResponse> getUser (@PathVariable Long id){
            return ResponseEntity.ok(userService.getById(id));
        }

        // ✅ Admin only - delete
        @DeleteMapping("/{id}")
        @PreAuthorize("hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<Void> deleteUser (@PathVariable Long id){
            userService.delete(id);
            return ResponseEntity.noContent().build();
        }

        // ✅ Admin can view all
        @GetMapping
        @PreAuthorize("hasAuthority('ROLE_ADMIN')")
        public ResponseEntity<List<UserResponse>> getAllUsers () {
            return ResponseEntity.ok(userService.getAll());
        }

        @GetMapping("/{username}")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<UserResponse> getByUsername (@PathVariable String username){
            return ResponseEntity.ok(userService.getByUsername(username));
        }

        // 2️⃣ Update user (self or Admin)
        @PutMapping("/{id}")
        public ResponseEntity<UserResponse> updateUser (
                @PathVariable Long id,
                @RequestBody UpdateUserRequest req){
            return ResponseEntity.ok(userService.update(id, req));
        }
    }

