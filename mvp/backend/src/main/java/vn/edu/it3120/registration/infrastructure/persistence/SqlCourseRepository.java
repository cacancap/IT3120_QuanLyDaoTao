package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.repositories.ICourseRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class SqlCourseRepository implements ICourseRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SqlCourseRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Course> findAll() {
        String sql = "SELECT course_id, course_name, credits FROM courses ORDER BY course_id";
        List<CourseRow> rows = jdbc.query(sql, (rs, rowNum) -> new CourseRow(
                rs.getString("course_id"),
                rs.getString("course_name"),
                rs.getInt("credits")
        ));
        return hydrateCourses(rows);
    }

    @Override
    public Optional<Course> findById(String courseId) {
        String sql = "SELECT course_id, course_name, credits FROM courses WHERE course_id = :courseId";
        List<CourseRow> rows = jdbc.query(
                sql,
                new MapSqlParameterSource("courseId", courseId),
                (rs, rowNum) -> new CourseRow(
                        rs.getString("course_id"),
                        rs.getString("course_name"),
                        rs.getInt("credits")
                )
        );
        return hydrateCourses(rows).stream().findFirst();
    }

    private List<Course> hydrateCourses(List<CourseRow> rows) {
        if (rows.isEmpty()) {
            return List.of();
        }
        Set<String> courseIds = rows.stream().map(CourseRow::courseId).collect(Collectors.toSet());
        String sql = """
                SELECT cp.course_id, pc.course_id AS prereq_id, pc.course_name AS prereq_name, pc.credits AS prereq_credits
                FROM course_prerequisites cp
                JOIN courses pc ON pc.course_id = cp.prerequisite_course_id
                WHERE cp.course_id IN (:courseIds)
                ORDER BY pc.course_id
                """;
        Map<String, List<Course>> prereqMap = new HashMap<>();
        jdbc.query(sql, new MapSqlParameterSource("courseIds", courseIds), rs -> {
            String cid = rs.getString("course_id");
            Course prereq = new Course(
                    rs.getString("prereq_id"),
                    rs.getString("prereq_name"),
                    rs.getInt("prereq_credits"),
                    List.of()
            );
            prereqMap.computeIfAbsent(cid, k -> new ArrayList<>()).add(prereq);
        });

        return rows.stream()
                .map(r -> new Course(r.courseId(), r.courseName(), r.credits(), prereqMap.getOrDefault(r.courseId(), List.of())))
                .toList();
    }

    private record CourseRow(String courseId, String courseName, int credits) {
    }
}
