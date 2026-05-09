package com.postelian.www.domain.user.repository;

import com.postelian.www.domain.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Boolean existsByUsername(String username); // JPA 쿼리 메서드
    Optional<UserEntity> findByUsername(String username);
    void deleteByUsername(String username);

    default UserEntity getOrThrow(String username) {
        return findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다: " + username));
    }
}
