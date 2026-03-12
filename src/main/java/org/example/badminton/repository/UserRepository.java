package org.example.badminton.repository;

import org.example.badminton.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    // 이메일로 유저 조회 (로그인용)
    Optional<User> findByEmail(String email);

    // 이름으로 검색
    List<User> findByNameContaining(String name);

    // 이메일 존재 여부 확인 (회원가입 중복 체크용)
    boolean existsByEmail(String email);
}

