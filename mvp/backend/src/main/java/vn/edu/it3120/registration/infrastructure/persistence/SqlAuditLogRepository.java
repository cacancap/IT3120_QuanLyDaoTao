package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.repositories.IAuditLogRepository;

@Repository
public class SqlAuditLogRepository implements IAuditLogRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SqlAuditLogRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(String actorId, String actorRole, String action, String targetId, String resultCode, String detail) {
        String sql = """
                INSERT INTO audit_logs (actor_id, actor_role, action, target_id, result_code, detail)
                VALUES (:actorId, :actorRole, :action, :targetId, :resultCode, :detail)
                """;
        jdbc.update(sql, new MapSqlParameterSource()
                .addValue("actorId", actorId)
                .addValue("actorRole", actorRole)
                .addValue("action", action)
                .addValue("targetId", targetId)
                .addValue("resultCode", resultCode)
                .addValue("detail", detail));
    }
}
