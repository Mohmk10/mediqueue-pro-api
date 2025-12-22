package com.mediqueue.preconsultation.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.preconsultation.entity.FormTemplate;

@Repository
public interface FormTemplateRepository extends JpaRepository<FormTemplate, UUID> {

    List<FormTemplate> findByDoctorIdAndIsActiveTrue(UUID doctorId);

    List<FormTemplate> findBySpecialityAndIsActiveTrue(String speciality);

    @Query("SELECT ft FROM FormTemplate ft WHERE ft.isDefault = true AND ft.isActive = true")
    List<FormTemplate> findDefaultTemplates();

    @Query("SELECT ft FROM FormTemplate ft WHERE ft.speciality = :speciality AND ft.isDefault = true AND ft.isActive = true")
    Optional<FormTemplate> findDefaultBySpeciality(@Param("speciality") String speciality);

    @Query("SELECT ft FROM FormTemplate ft WHERE (ft.doctor.id = :doctorId OR (ft.speciality = :speciality AND ft.isDefault = true)) AND ft.isActive = true")
    List<FormTemplate> findAvailableTemplates(@Param("doctorId") UUID doctorId, @Param("speciality") String speciality);

    boolean existsByNameAndDoctorId(String name, UUID doctorId);

}
