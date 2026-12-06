package vn.edu.it3120.registration.domain.entities;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Course {

    private final String courseId;
    private final String courseName;
    private final int credits;
    private final List<Course> prerequisites;

    public Course(String courseId, String courseName, int credits, List<Course> prerequisites) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.prerequisites = prerequisites == null
                ? List.of()
                : Collections.unmodifiableList(prerequisites);
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCredits() {
        return credits;
    }

    public List<Course> getPrerequisites() {
        return prerequisites;
    }

    public boolean checkPrerequisites(Set<String> passedCourseIds) {
        return findMissingPrerequisites(passedCourseIds).isEmpty();
    }

    public List<Course> findMissingPrerequisites(Set<String> passedCourseIds) {
        Set<String> passed = passedCourseIds == null ? Set.of() : passedCourseIds;
        return prerequisites.stream()
                .filter(prereq -> !passed.contains(prereq.getCourseId()))
                .toList();
    }
}
