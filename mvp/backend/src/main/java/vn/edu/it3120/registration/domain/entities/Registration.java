package vn.edu.it3120.registration.domain.entities;

import vn.edu.it3120.registration.domain.enums.RegistrationStatus;

import java.time.LocalDateTime;

public class Registration {

    private final String registrationId;
    private final Student student;
    private final ClassSection section;
    private final LocalDateTime registeredAt;
    private LocalDateTime updatedAt;
    private RegistrationStatus status;

    public Registration(
            String registrationId,
            Student student,
            ClassSection section,
            LocalDateTime registeredAt,
            LocalDateTime updatedAt,
            RegistrationStatus status) {
        this.registrationId = registrationId;
        this.student = student;
        this.section = section;
        this.registeredAt = registeredAt;
        this.updatedAt = updatedAt == null ? registeredAt : updatedAt;
        this.status = status;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public Student getStudent() {
        return student;
    }

    public ClassSection getSection() {
        return section;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == RegistrationStatus.REGISTERED;
    }

    public void markAsDropped() {
        this.status = RegistrationStatus.DROPPED;
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsCancelledByAdmin() {
        this.status = RegistrationStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
}
