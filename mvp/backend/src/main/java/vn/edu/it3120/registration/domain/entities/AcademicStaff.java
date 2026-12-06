package vn.edu.it3120.registration.domain.entities;

public class AcademicStaff extends User {

    private final String department;

    public AcademicStaff(String userId, String fullName, String email, String department) {
        super(userId, fullName, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "ACADEMIC_STAFF";
    }

    public String getDepartment() {
        return department;
    }
}
