package vn.edu.it3120.registration.domain.entities;

import vn.edu.it3120.registration.domain.enums.PeriodStatus;

import java.time.LocalDateTime;

public class RegistrationPeriod {

    private final String periodId;
    private final String staffId;
    private final String semesterId;
    private LocalDateTime openAt;
    private LocalDateTime closeAt;
    private int minCredits;
    private int maxCredits;
    private PeriodStatus status;

    public RegistrationPeriod(
            String periodId,
            String staffId,
            String semesterId,
            LocalDateTime openAt,
            LocalDateTime closeAt,
            int minCredits,
            int maxCredits,
            PeriodStatus status) {
        this.periodId = periodId;
        this.staffId = staffId;
        this.semesterId = semesterId;
        this.openAt = openAt;
        this.closeAt = closeAt;
        this.minCredits = minCredits;
        this.maxCredits = maxCredits;
        this.status = status;
    }

    public String getPeriodId() {
        return periodId;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getSemesterId() {
        return semesterId;
    }

    public LocalDateTime getOpenAt() {
        return openAt;
    }

    public LocalDateTime getCloseAt() {
        return closeAt;
    }

    public int getMinCredits() {
        return minCredits;
    }

    public int getMaxCredits() {
        return maxCredits;
    }

    public PeriodStatus getStatus() {
        return status;
    }

    public boolean isOpen(LocalDateTime atTime) {
        if (status != PeriodStatus.OPEN || atTime == null) {
            return false;
        }
        return !atTime.isBefore(openAt) && !atTime.isAfter(closeAt);
    }

    public boolean isFinalized() {
        return status == PeriodStatus.FINALIZED;
    }

    public boolean isWithinMaxCredits(int totalCredits) {
        return totalCredits <= maxCredits;
    }

    public boolean isWithinMinCredits(int totalCredits) {
        return totalCredits >= minCredits;
    }

    public void updateConfig(LocalDateTime openAt, LocalDateTime closeAt, int minCredits, int maxCredits) {
        if (status == PeriodStatus.FINALIZED) {
            throw new IllegalStateException("Cannot update finalized registration period");
        }
        this.openAt = openAt;
        this.closeAt = closeAt;
        this.minCredits = minCredits;
        this.maxCredits = maxCredits;
    }

    public void openPeriod() {
        if (status == PeriodStatus.FINALIZED) {
            throw new IllegalStateException("Cannot reopen finalized registration period");
        }
        this.status = PeriodStatus.OPEN;
    }

    public void closePeriod() {
        if (status == PeriodStatus.FINALIZED) {
            throw new IllegalStateException("Period already finalized");
        }
        this.status = PeriodStatus.CLOSED;
    }

    public void finalizePeriod() {
        if (status != PeriodStatus.CLOSED) {
            throw new IllegalStateException("Period must be CLOSED before finalizing");
        }
        this.status = PeriodStatus.FINALIZED;
    }
}
