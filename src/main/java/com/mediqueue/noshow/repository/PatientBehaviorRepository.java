package com.mediqueue.noshow.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mediqueue.noshow.entity.PatientBehavior;

@Repository
public interface PatientBehaviorRepository extends JpaRepository<PatientBehavior, UUID> {

    Optional<PatientBehavior> findByPatientId(UUID patientId);

    boolean existsByPatientId(UUID patientId);

    @Query("SELECT pb FROM PatientBehavior pb WHERE pb.reliabilityScore < :threshold ORDER BY pb.reliabilityScore ASC")
    List<PatientBehavior> findLowReliabilityPatients(@Param("threshold") BigDecimal threshold);

    @Query("SELECT pb FROM PatientBehavior pb WHERE pb.noShows >= :minNoShows ORDER BY pb.noShows DESC")
    List<PatientBehavior> findFrequentNoShows(@Param("minNoShows") int minNoShows);

    @Query("SELECT AVG(pb.reliabilityScore) FROM PatientBehavior pb")
    BigDecimal getAverageReliabilityScore();

}
