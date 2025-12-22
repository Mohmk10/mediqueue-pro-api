package com.mediqueue.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mediqueue.user.entity.Secretary;

@Repository
public interface SecretaryRepository extends JpaRepository<Secretary, UUID> {

    Optional<Secretary> findByUserId(UUID userId);

    List<Secretary> findByClinicId(UUID clinicId);

    boolean existsByUserId(UUID userId);

}
