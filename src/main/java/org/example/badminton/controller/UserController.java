package org.example.badminton.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.badminton.domain.User;
import org.example.badminton.dto.user.UserCreateRequest;
import org.example.badminton.dto.user.UserResponse;
import org.example.badminton.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    private static UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getCreatedAt()
        );
    }

    // 회원가입
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest req) {
        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .passwordHash(req.passwordHash())
                .build();

        User saved = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    // 전체 유저
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> list = userService.getAllUsers()
                .stream()
                .map(UserController::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    // id로 유저 조회
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(userService.getUserById(id)));
    }

    // email로 유저 조회
    @GetMapping("/by-email")
    public ResponseEntity<UserResponse> getUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(toResponse(userService.getUserByEmail(email)));
    }

    // 이름 검색
    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchByName(@RequestParam String keyword) {
        List<UserResponse> list = userService.searchUsersByName(keyword)
                .stream()
                .map(UserController::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }
}