package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.entities.AcademicRecord;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.entities.Student;
import vn.edu.it3120.registration.domain.repositories.IStudentRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class SqlStudentRepository implements IStudentRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SqlStudentRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Student> findById(String studentId) {
        return findStudent(studentId, false);
    }

    @Override
    public Optional<Student> findByIdForUpdate(String studentId) {
        return findStudent(studentId, true);
    }

    private Optional<Student> findStudent(String studentId, boolean forUpdate) {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, s.major, s.cohort
                FROM users u
                JOIN students s ON s.student_id = u.user_id
                WHERE u.user_id = :studentId
                """ + (forUpdate ? " FOR UPDATE OF s" : "");
        List<StudentHeader> rows = jdbc.query(
                sql,
                new MapSqlParameterSource("studentId", studentId),
                (rs, rowNum) -> new StudentHeader(
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("major"),
                        rs.getString("cohort")
                )
        );
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        StudentHeader h = rows.get(0);
        List<AcademicRecord> records = findAcademicRecords(studentId);
        return Optional.of(new Student(h.userId(), h.fullName(), h.email(), h.major(), h.cohort(), records));
    }

    @Override
    public List<AcademicRecord> findAcademicRecords(String studentId) {
        String sql = """
                SELECT ar.record_id, ar.semester_id, ar.grade, ar.passed,
                       c.course_id, c.course_name, c.credits
                FROM academic_records ar
                JOIN courses c ON c.course_id = ar.course_id
                WHERE ar.student_id = :studentId
                ORDER BY ar.semester_id, c.course_id
                """;
        return jdbc.query(
                sql,
                new MapSqlParameterSource("studentId", studentId),
                (rs, rowNum) -> {
                    Course course = new Course(
                            rs.getString("course_id"),
                            rs.getString("course_name"),
                            rs.getInt("credits"),
                            List.of()
                    );
                    return new AcademicRecord(
                            rs.getString("record_id"),
                            course,
                            rs.getString("semester_id"),
                            rs.getDouble("grade"),
                            rs.getBoolean("passed")
                    );
                }
        );
    }

    private record StudentHeader(String userId, String fullName, String email, String major, String cohort) {
    }
}
