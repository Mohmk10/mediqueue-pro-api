package com.mediqueue.waitlist.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.mediqueue.appointment.entity.Appointment;
import com.mediqueue.common.enums.WaitlistStatus;
import com.mediqueue.user.entity.Doctor;
import com.mediqueue.user.entity.Patient;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "waitlist_entries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WaitlistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_dates", columnDefinition = "jsonb")
    @Builder.Default
    private String preferredDates = "[]";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferred_times", columnDefinition = "jsonb")
    @Builder.Default
    private String preferredTimes = "[]";

    @Column(name = "urgency_level")
    @Builder.Default
    private Integer urgencyLevel = 1;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private WaitlistStatus status = WaitlistStatus.WAITING;

    @Column(name = "notified_at")
    private LocalDateTime notifiedAt;

    @Column(name = "response_deadline")
    private LocalDateTime responseDeadline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_appointment_id")
    private Appointment assignedAppointment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void notify(LocalDateTime deadline) {
        this.status = WaitlistStatus.NOTIFIED;
        this.notifiedAt = LocalDateTime.now();
        this.responseDeadline = deadline;
    }

    public void assign(Appointment appointment) {
        this.status = WaitlistStatus.ASSIGNED;
        this.assignedAppointment = appointment;
    }

    public void expire() {
        this.status = WaitlistStatus.EXPIRED;
    }

    public void cancel() {
        this.status = WaitlistStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == WaitlistStatus.WAITING || status == WaitlistStatus.NOTIFIED;
    }

}
