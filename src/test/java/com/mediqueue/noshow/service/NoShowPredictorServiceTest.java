package com.mediqueue.noshow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.appointment.repository.AppointmentRepository;
import com.mediqueue.common.enums.AppointmentStatus;
import com.mediqueue.common.enums.UserRole;
import com.mediqueue.common.exception.ResourceNotFoundException;
import com.mediqueue.noshow.dto.NoShowPredictionDto;
import com.mediqueue.noshow.dto.PatientBehaviorDto;
import com.mediqueue.noshow.entity.NoShowPrediction;
import com.mediqueue.noshow.entity.PatientBehavior;
import com.mediqueue.noshow.mapper.NoShowMapper;
import com.mediqueue.noshow.repository.NoShowPredictionRepository;
import com.mediqueue.noshow.repository.PatientBehaviorRepository;
import com.mediqueue.security.entity.User;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;
import com.mediqueue.user.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
class NoShowPredictorServiceTest {

    @Mock
    private NoShowPredictionRepository predictionRepository;

    @Mock
    private PatientBehaviorRepository behaviorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private NoShowMapper mapper;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private NoShowPredictorService noShowPredictorService;

    private User testUser;
    private Patient testPatient;
    private Doctor testDoctor;
    private Appointment testAppointment;
    private PatientBehavior testBehavior;
    private NoShowPrediction testPrediction;
    private NoShowPredictionDto testPredictionDto;
    private PatientBehaviorDto testBehaviorDto;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("doctor@test.com")
                .role(UserRole.DOCTOR)
                .build();

        testPatient = Patient.builder()
                .id(UUID.randomUUID())
                .firstName("Jean")
                .lastName("Dupont")
                .build();

        testDoctor = Doctor.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .firstName("Dr")
                .lastName("Martin")
                .build();

        testAppointment = Appointment.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .doctor(testDoctor)
                .scheduledAt(LocalDateTime.now().plusDays(3).withHour(14).withMinute(0))
                .status(AppointmentStatus.SCHEDULED)
                .durationMinutes(30)
                .build();

        testBehavior = PatientBehavior.builder()
                .id(UUID.randomUUID())
                .patient(testPatient)
                .totalAppointments(10)
                .completedAppointments(8)
                .noShows(1)
                .cancellations(1)
                .reliabilityScore(BigDecimal.valueOf(0.8))
                .build();

        testPrediction = NoShowPrediction.builder()
                .id(UUID.randomUUID())
                .appointment(testAppointment)
                .riskScore(BigDecimal.valueOf(0.25))
                .riskLevel("LOW")
                .modelVersion("1.0.0-simple")
                .predictedAt(LocalDateTime.now())
                .build();

        testPredictionDto = NoShowPredictionDto.builder()
                .id(testPrediction.getId())
                .appointmentId(testAppointment.getId())
                .riskScore(BigDecimal.valueOf(0.25))
                .riskLevel("LOW")
                .build();

        testBehaviorDto = PatientBehaviorDto.builder()
                .patientId(testPatient.getId())
                .totalAppointments(10)
                .completedAppointments(8)
                .noShows(1)
                .reliabilityScore(BigDecimal.valueOf(0.8))
                .build();
    }

    private void setupSecurityContext() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        SecurityContextHolder.setContext(securityContext);
    }

    @Nested
    @DisplayName("predictNoShow")
    class PredictNoShowTests {

        @Test
        @DisplayName("should create new prediction")
        void shouldCreateNewPrediction() throws Exception {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(predictionRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(objectMapper.writeValueAsString(any())).thenReturn("{}");
            when(predictionRepository.save(any(NoShowPrediction.class))).thenReturn(testPrediction);
            when(mapper.toDto(testPrediction)).thenReturn(testPredictionDto);

            NoShowPredictionDto result = noShowPredictorService.predictNoShow(testAppointment.getId());

            assertThat(result).isNotNull();
            assertThat(result.getRiskLevel()).isEqualTo("LOW");
            verify(predictionRepository).save(any(NoShowPrediction.class));
        }

        @Test
        @DisplayName("should return existing prediction")
        void shouldReturnExistingPrediction() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(predictionRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testPrediction));
            when(mapper.toDto(testPrediction)).thenReturn(testPredictionDto);

            NoShowPredictionDto result = noShowPredictorService.predictNoShow(testAppointment.getId());

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testPrediction.getId());
        }

        @Test
        @DisplayName("should throw exception when appointment not found")
        void shouldThrowExceptionWhenAppointmentNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(appointmentRepository.findById(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> noShowPredictorService.predictNoShow(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("should create behavior if not exists")
        void shouldCreateBehaviorIfNotExists() throws Exception {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(predictionRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.empty());
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.empty());
            when(behaviorRepository.save(any(PatientBehavior.class))).thenReturn(testBehavior);
            when(objectMapper.writeValueAsString(any())).thenReturn("{}");
            when(predictionRepository.save(any(NoShowPrediction.class))).thenReturn(testPrediction);
            when(mapper.toDto(testPrediction)).thenReturn(testPredictionDto);

            NoShowPredictionDto result = noShowPredictorService.predictNoShow(testAppointment.getId());

            assertThat(result).isNotNull();
            verify(behaviorRepository).save(any(PatientBehavior.class));
        }
    }

    @Nested
    @DisplayName("getPrediction")
    class GetPredictionTests {

        @Test
        @DisplayName("should return prediction when found")
        void shouldReturnPredictionWhenFound() {
            when(predictionRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testPrediction));
            when(mapper.toDto(testPrediction)).thenReturn(testPredictionDto);

            NoShowPredictionDto result = noShowPredictorService.getPrediction(testAppointment.getId());

            assertThat(result).isNotNull();
            assertThat(result.getRiskScore()).isEqualTo(BigDecimal.valueOf(0.25));
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(predictionRepository.findByAppointmentId(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> noShowPredictorService.getPrediction(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getHighRiskAppointments")
    class GetHighRiskAppointmentsTests {

        @Test
        @DisplayName("should return high risk appointments for doctor")
        void shouldReturnHighRiskAppointmentsForDoctor() {
            setupSecurityContext();

            NoShowPrediction highRiskPrediction = NoShowPrediction.builder()
                    .id(UUID.randomUUID())
                    .appointment(testAppointment)
                    .riskScore(BigDecimal.valueOf(0.75))
                    .riskLevel("HIGH")
                    .build();

            NoShowPredictionDto highRiskDto = NoShowPredictionDto.builder()
                    .riskScore(BigDecimal.valueOf(0.75))
                    .riskLevel("HIGH")
                    .build();

            when(doctorRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testDoctor));
            when(predictionRepository.findHighRiskByDoctorId(any(), any()))
                    .thenReturn(List.of(highRiskPrediction));
            when(mapper.toDto(highRiskPrediction)).thenReturn(highRiskDto);

            List<NoShowPredictionDto> result = noShowPredictorService.getHighRiskAppointments();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRiskLevel()).isEqualTo("HIGH");
        }
    }

    @Nested
    @DisplayName("getPatientBehavior")
    class GetPatientBehaviorTests {

        @Test
        @DisplayName("should return patient behavior")
        void shouldReturnPatientBehavior() {
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(mapper.toDto(testBehavior)).thenReturn(testBehaviorDto);

            PatientBehaviorDto result = noShowPredictorService.getPatientBehavior(testPatient.getId());

            assertThat(result).isNotNull();
            assertThat(result.getTotalAppointments()).isEqualTo(10);
            assertThat(result.getNoShows()).isEqualTo(1);
        }

        @Test
        @DisplayName("should throw exception when not found")
        void shouldThrowExceptionWhenNotFound() {
            UUID unknownId = UUID.randomUUID();
            when(behaviorRepository.findByPatientId(unknownId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> noShowPredictorService.getPatientBehavior(unknownId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateBehaviorOnAppointmentComplete")
    class UpdateBehaviorOnAppointmentCompleteTests {

        @Test
        @DisplayName("should increment completed appointments")
        void shouldIncrementCompletedAppointments() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(behaviorRepository.save(any(PatientBehavior.class))).thenReturn(testBehavior);

            noShowPredictorService.updateBehaviorOnAppointmentComplete(
                    testAppointment.getId(), AppointmentStatus.COMPLETED);

            verify(behaviorRepository).save(testBehavior);
        }

        @Test
        @DisplayName("should increment no shows")
        void shouldIncrementNoShows() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(behaviorRepository.save(any(PatientBehavior.class))).thenReturn(testBehavior);

            noShowPredictorService.updateBehaviorOnAppointmentComplete(
                    testAppointment.getId(), AppointmentStatus.NO_SHOW);

            verify(behaviorRepository).save(testBehavior);
        }

        @Test
        @DisplayName("should increment cancellations")
        void shouldIncrementCancellations() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(behaviorRepository.save(any(PatientBehavior.class))).thenReturn(testBehavior);

            noShowPredictorService.updateBehaviorOnAppointmentComplete(
                    testAppointment.getId(), AppointmentStatus.CANCELLED);

            verify(behaviorRepository).save(testBehavior);
        }

        @Test
        @DisplayName("should update prediction actual outcome")
        void shouldUpdatePredictionActualOutcome() {
            when(appointmentRepository.findById(testAppointment.getId()))
                    .thenReturn(Optional.of(testAppointment));
            when(behaviorRepository.findByPatientId(testPatient.getId()))
                    .thenReturn(Optional.of(testBehavior));
            when(behaviorRepository.save(any(PatientBehavior.class))).thenReturn(testBehavior);
            when(predictionRepository.findByAppointmentId(testAppointment.getId()))
                    .thenReturn(Optional.of(testPrediction));

            noShowPredictorService.updateBehaviorOnAppointmentComplete(
                    testAppointment.getId(), AppointmentStatus.COMPLETED);

            verify(predictionRepository).save(testPrediction);
        }
    }

    @Nested
    @DisplayName("getModelAccuracy")
    class GetModelAccuracyTests {

        @Test
        @DisplayName("should return model accuracy")
        void shouldReturnModelAccuracy() {
            when(predictionRepository.getAccuracyRate()).thenReturn(BigDecimal.valueOf(0.85));

            BigDecimal result = noShowPredictorService.getModelAccuracy();

            assertThat(result).isEqualTo(BigDecimal.valueOf(0.85));
        }

        @Test
        @DisplayName("should return zero when no data")
        void shouldReturnZeroWhenNoData() {
            when(predictionRepository.getAccuracyRate()).thenReturn(null);

            BigDecimal result = noShowPredictorService.getModelAccuracy();

            assertThat(result).isEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("evaluatePastPredictions")
    class EvaluatePastPredictionsTests {

        @Test
        @DisplayName("should evaluate completed predictions")
        void shouldEvaluateCompletedPredictions() {
            testAppointment.setStatus(AppointmentStatus.COMPLETED);
            testPrediction.setAppointment(testAppointment);

            when(predictionRepository.findPendingEvaluation(any(LocalDateTime.class)))
                    .thenReturn(List.of(testPrediction));

            noShowPredictorService.evaluatePastPredictions();

            verify(predictionRepository).save(testPrediction);
        }

        @Test
        @DisplayName("should not update predictions with pending status")
        void shouldNotUpdatePredictionsWithPendingStatus() {
            testAppointment.setStatus(AppointmentStatus.SCHEDULED);
            testPrediction.setAppointment(testAppointment);

            when(predictionRepository.findPendingEvaluation(any(LocalDateTime.class)))
                    .thenReturn(List.of(testPrediction));

            noShowPredictorService.evaluatePastPredictions();
        }
    }

}
