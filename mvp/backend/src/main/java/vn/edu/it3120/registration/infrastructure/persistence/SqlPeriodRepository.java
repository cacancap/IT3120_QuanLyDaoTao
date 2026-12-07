package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.enums.PeriodStatus;
import vn.edu.it3120.registration.domain.repositories.IPeriodRepository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class SqlPeriodRepository implements IPeriodRepository {

    private static final RowMapper<RegistrationPeriod> PERIOD_MAPPER = (rs, rowNum) -> new RegistrationPeriod(
            rs.getString("period_id"),
            rs.getString("staff_id"),
            rs.getString("semester_id"),
            rs.getTimestamp("open_at").toLocalDateTime(),
            rs.getTimestamp("close_at").toLocalDateTime(),
            rs.getInt("min_credits"),
            rs.getInt("max_credits"),
            PeriodStatus.valueOf(rs.getString("status"))
    );

    private final NamedParameterJdbcTemplate jdbc;

    public SqlPeriodRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<RegistrationPeriod> findById(String periodId) {
        return findPeriod(periodId, "");
    }

    @Override
    public Optional<RegistrationPeriod> findByIdForUpdate(String periodId) {
        return findPeriod(periodId, " FOR UPDATE");
    }

    @Override
    public Optional<RegistrationPeriod> findByIdForShare(String periodId) {
        return findPeriod(periodId, " FOR SHARE");
    }

    private Optional<RegistrationPeriod> findPeriod(String periodId, String lockClause) {
        String sql = """
                SELECT period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status
                FROM registration_periods
                WHERE period_id = :periodId
                """ + lockClause;
        List<RegistrationPeriod> list = jdbc.query(sql, new MapSqlParameterSource("periodId", periodId), PERIOD_MAPPER);
        return list.stream().findFirst();
    }

    @Override
    public Optional<RegistrationPeriod> findActivePeriod() {
        String sql = """
                SELECT period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status
                FROM registration_periods
                WHERE status = 'OPEN'
                ORDER BY open_at DESC
                LIMIT 1
                """;
        List<RegistrationPeriod> list = jdbc.query(sql, new MapSqlParameterSource(), PERIOD_MAPPER);
        if (!list.isEmpty()) {
            return Optional.of(list.get(0));
        }
        String fallbackSql = """
                SELECT period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status
                FROM registration_periods
                ORDER BY open_at DESC
                LIMIT 1
                """;
        return jdbc.query(fallbackSql, new MapSqlParameterSource(), PERIOD_MAPPER).stream().findFirst();
    }

    @Override
    public List<RegistrationPeriod> findAll() {
        String sql = """
                SELECT period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status
                FROM registration_periods
                ORDER BY open_at DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource(), PERIOD_MAPPER);
    }

    @Override
    public RegistrationPeriod save(RegistrationPeriod period) {
        String sql = """
                INSERT INTO registration_periods (period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status)
                VALUES (:periodId, :staffId, :semesterId, :openAt, :closeAt, :minCredits, :maxCredits, :status)
                ON CONFLICT (period_id) DO UPDATE SET
                    staff_id = EXCLUDED.staff_id,
                    semester_id = EXCLUDED.semester_id,
                    open_at = EXCLUDED.open_at,
                    close_at = EXCLUDED.close_at,
                    min_credits = EXCLUDED.min_credits,
                    max_credits = EXCLUDED.max_credits,
                    status = EXCLUDED.status
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("periodId", period.getPeriodId())
                .addValue("staffId", period.getStaffId())
                .addValue("semesterId", period.getSemesterId())
                .addValue("openAt", Timestamp.valueOf(period.getOpenAt()))
                .addValue("closeAt", Timestamp.valueOf(period.getCloseAt()))
                .addValue("minCredits", period.getMinCredits())
                .addValue("maxCredits", period.getMaxCredits())
                .addValue("status", period.getStatus().name());
        jdbc.update(sql, params);
        return period;
    }
}
