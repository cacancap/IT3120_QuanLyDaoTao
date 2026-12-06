package vn.edu.it3120.registration.domain.entities;

public class AcademicRecord {

    private final String recordId;
    private final Course course;
    private final String semesterId;
    private final double grade;
    private final boolean passed;

    public AcademicRecord(String recordId, Course course, String semesterId, double grade, boolean passed) {
        this.recordId = recordId;
        this.course = course;
        this.semesterId = semesterId;
        this.grade = grade;
        this.passed = passed;
    }

    public String getRecordId() {
        return recordId;
    }

    public Course getCourse() {
        return course;
    }

    public String getSemesterId() {
        return semesterId;
    }

    public double getGrade() {
        return grade;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getCourseId() {
        return course.getCourseId();
    }
}
