package com.sjioa2.taskflow.infrastructure.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    List<UserEntity> findAllByOrderByEmailAsc();

    Optional<UserEntity> findByEmail(String email);
}
