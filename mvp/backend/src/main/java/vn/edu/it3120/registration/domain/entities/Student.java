package vn.edu.it3120.registration.domain.entities;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Student extends User {

    private final String major;
    private final String cohort;
    private final List<AcademicRecord> academicRecords;

    public Student(
            String userId,
            String fullName,
            String email,
            String major,
            String cohort,
            List<AcademicRecord> academicRecords) {
        super(userId, fullName, email);
        this.major = major;
        this.cohort = cohort;
        this.academicRecords = academicRecords == null
                ? List.of()
                : Collections.unmodifiableList(academicRecords);
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    public String getMajor() {
        return major;
    }

    public String getCohort() {
        return cohort;
    }

    public List<AcademicRecord> getAcademicRecords() {
        return academicRecords;
    }

    public Set<String> getPassedCourseIds() {
        return academicRecords.stream()
                .filter(AcademicRecord::isPassed)
                .map(AcademicRecord::getCourseId)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean hasPassedCourse(String courseId) {
        return courseId != null && getPassedCourseIds().contains(courseId);
    }
}
