package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.entities.AcademicRecord;
import vn.edu.it3120.registration.domain.entities.Student;

import java.util.List;
import java.util.Optional;

public interface IStudentRepository {
    Optional<Student> findById(String studentId);

    Optional<Student> findByIdForUpdate(String studentId);

    List<AcademicRecord> findAcademicRecords(String studentId);
}
