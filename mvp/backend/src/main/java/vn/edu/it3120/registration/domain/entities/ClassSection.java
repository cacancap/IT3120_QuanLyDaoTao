package vn.edu.it3120.registration.domain.entities;

import vn.edu.it3120.registration.domain.enums.SectionStatus;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ClassSection {

    private final String sectionId;
    private final RegistrationPeriod period;
    private final Course course;
    private String approvedBy;
    private String instructorName;
    private int minSlots;
    private int maxSlots;
    private int enrolledCount;
    private SectionStatus status;
    private List<ScheduleSlot> scheduleSlots;

    public ClassSection(
            String sectionId,
            RegistrationPeriod period,
            Course course,
            String approvedBy,
            String instructorName,
            int minSlots,
            int maxSlots,
            int enrolledCount,
            SectionStatus status,
            List<ScheduleSlot> scheduleSlots) {
        this.sectionId = sectionId;
        this.period = period;
        this.course = course;
        this.approvedBy = approvedBy;
        this.instructorName = instructorName;
        this.minSlots = minSlots;
        this.maxSlots = maxSlots;
        this.enrolledCount = enrolledCount;
        this.status = status;
        this.scheduleSlots = scheduleSlots == null
                ? List.of()
                : Collections.unmodifiableList(scheduleSlots);
    }

    public String getSectionId() {
        return sectionId;
    }

    public RegistrationPeriod getPeriod() {
        return period;
    }

    public Course getCourse() {
        return course;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public int getMinSlots() {
        return minSlots;
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public SectionStatus getStatus() {
        return status;
    }

    public List<ScheduleSlot> getScheduleSlots() {
        return scheduleSlots;
    }

    public boolean hasAvailableSlot() {
        return status == SectionStatus.OPEN && enrolledCount < maxSlots;
    }

    public int getRemainingSlots() {
        return Math.max(0, maxSlots - enrolledCount);
    }

    public void incrementEnrollment() {
        if (!hasAvailableSlot()) {
            throw new IllegalStateException("Section " + sectionId + " has no available slots");
        }
        this.enrolledCount++;
    }

    public void decrementEnrollment() {
        if (this.enrolledCount <= 0) {
            throw new IllegalStateException("Section " + sectionId + " enrollment cannot be negative");
        }
        this.enrolledCount--;
    }

    public boolean isUnderEnrolled() {
        return enrolledCount < minSlots;
    }

    public void updateMaxCapacity(int newMax) {
        if (newMax < enrolledCount || newMax <= 0) {
            throw new IllegalArgumentException("newMax must be > 0 and >= enrolledCount");
        }
        this.maxSlots = newMax;
    }

    public void updateDetails(String instructorName, int minSlots, int maxSlots, List<ScheduleSlot> scheduleSlots) {
        if (minSlots < 0 || maxSlots <= 0 || maxSlots < enrolledCount) {
            throw new IllegalArgumentException("Invalid slot bounds for section " + sectionId);
        }
        if (scheduleSlots == null || scheduleSlots.isEmpty()) {
            throw new IllegalArgumentException("Section must have at least one schedule slot");
        }
        this.instructorName = instructorName;
        this.minSlots = minSlots;
        this.maxSlots = maxSlots;
        this.scheduleSlots = Collections.unmodifiableList(scheduleSlots);
    }

    public void confirmOpen() {
        this.status = SectionStatus.CONFIRMED;
    }

    public void confirmOpen(String staffId) {
        this.approvedBy = staffId;
        this.status = SectionStatus.CONFIRMED;
    }

    public void cancelSection() {
        this.status = SectionStatus.CANCELLED;
    }

    public void cancelSection(String staffId) {
        this.approvedBy = staffId;
        this.status = SectionStatus.CANCELLED;
    }

    public boolean hasScheduleConflict(ClassSection other) {
        return findConflictSlot(other).isPresent();
    }

    public Optional<ScheduleSlot> findConflictSlot(ClassSection other) {
        if (other == null || this.scheduleSlots.isEmpty() || other.scheduleSlots.isEmpty()) {
            return Optional.empty();
        }
        for (ScheduleSlot slotA : this.scheduleSlots) {
            for (ScheduleSlot slotB : other.scheduleSlots) {
                if (slotA.conflictsWith(slotB)) {
                    return Optional.of(slotA);
                }
            }
        }
        return Optional.empty();
    }
}
