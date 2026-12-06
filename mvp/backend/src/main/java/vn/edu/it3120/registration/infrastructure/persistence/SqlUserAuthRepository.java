package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.model.UserAuthRecord;
import vn.edu.it3120.registration.domain.repositories.IUserAuthRepository;

import java.util.List;
import java.util.Optional;

@Repository
public class SqlUserAuthRepository implements IUserAuthRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SqlUserAuthRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<UserAuthRecord> findByUserId(String userId) {
        String sql = """
                SELECT u.user_id, u.full_name, u.email, u.password_hash, u.role,
                       s.major, s.cohort, a.department
                FROM users u
                LEFT JOIN students s ON s.student_id = u.user_id
                LEFT JOIN academic_staff a ON a.staff_id = u.user_id
                WHERE u.user_id = :userId
                """;
        List<UserAuthRecord> rows = jdbc.query(
                sql,
                new MapSqlParameterSource("userId", userId),
                (rs, rowNum) -> new UserAuthRecord(
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("major"),
                        rs.getString("cohort"),
                        rs.getString("department")
                )
        );
        return rows.stream().findFirst();
    }
}
