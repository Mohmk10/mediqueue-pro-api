package com.mediqueue.user.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.user.entity.Doctor;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByUserId(UUID userId);

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    List<Doctor> findByClinicId(UUID clinicId);

    List<Doctor> findBySpeciality(String speciality);

    @Query("SELECT d FROM Doctor d WHERE d.isAcceptingPatients = true")
    List<Doctor> findAllAcceptingPatients();

    @Query("SELECT d FROM Doctor d WHERE " +
            "LOWER(d.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(d.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(d.speciality) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Doctor> searchDoctors(@Param("search") String search, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.clinic.id = :clinicId AND d.isAcceptingPatients = true")
    List<Doctor> findByClinicIdAndAcceptingPatients(@Param("clinicId") UUID clinicId);

    @Query("SELECT DISTINCT d.speciality FROM Doctor d ORDER BY d.speciality")
    List<String> findAllSpecialities();

    boolean existsByUserId(UUID userId);

    boolean existsByLicenseNumber(String licenseNumber);

}
