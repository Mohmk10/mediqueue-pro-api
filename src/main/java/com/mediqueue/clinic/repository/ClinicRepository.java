package com.mediqueue.clinic.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.clinic.entity.Clinic;

@Repository
public interface ClinicRepository extends JpaRepository<Clinic, UUID> {

    List<Clinic> findByCity(String city);

    List<Clinic> findByIsActiveTrue();

    @Query("SELECT c FROM Clinic c WHERE " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.city) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.address) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Clinic> searchClinics(@Param("search") String search, Pageable pageable);

    @Query("SELECT DISTINCT c.city FROM Clinic c WHERE c.isActive = true ORDER BY c.city")
    List<String> findAllCities();

}
