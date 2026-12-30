package com.sjioa2.taskflow.infrastructure.user;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    @EntityGraph(attributePaths = "roles")
    List<UserEntity> findAllByOrderByEmailAsc();

    Optional<UserEntity> findByEmail(String email);
}
