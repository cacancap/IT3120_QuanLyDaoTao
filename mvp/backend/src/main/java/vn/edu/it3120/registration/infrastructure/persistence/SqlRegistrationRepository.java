package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.Student;
import vn.edu.it3120.registration.domain.enums.RegistrationStatus;
import vn.edu.it3120.registration.domain.repositories.IRegistrationRepository;
import vn.edu.it3120.registration.domain.repositories.ISectionRepository;
import vn.edu.it3120.registration.domain.repositories.IStudentRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class SqlRegistrationRepository implements IRegistrationRepository {

    private final NamedParameterJdbcTemplate jdbc;
    private final IStudentRepository studentRepository;
    private final ISectionRepository sectionRepository;

    public SqlRegistrationRepository(
            NamedParameterJdbcTemplate jdbc,
            IStudentRepository studentRepository,
            ISectionRepository sectionRepository) {
        this.jdbc = jdbc;
        this.studentRepository = studentRepository;
        this.sectionRepository = sectionRepository;
    }

    @Override
    public List<Registration> findActiveByStudentAndPeriod(String studentId, String periodId) {
        String sql = """
                SELECT registration_id, student_id, section_id, registered_at, updated_at, status
                FROM registrations
                WHERE student_id = :studentId
                  AND period_id = :periodId
                  AND status = 'REGISTERED'
                ORDER BY registered_at ASC
                """;
        List<RegRow> rows = jdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("studentId", studentId)
                        .addValue("periodId", periodId),
                (rs, rowNum) -> new RegRow(
                        rs.getString("registration_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getTimestamp("registered_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        RegistrationStatus.valueOf(rs.getString("status"))
                )
        );
        if (rows.isEmpty()) {
            return List.of();
        }
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            return List.of();
        }
        List<Registration> result = new ArrayList<>(rows.size());
        for (RegRow r : rows) {
            Optional<ClassSection> sectionOpt = sectionRepository.findById(r.sectionId());
            if (sectionOpt.isPresent()) {
                result.add(new Registration(
                        r.registrationId(),
                        student,
                        sectionOpt.get(),
                        r.registeredAt(),
                        r.updatedAt(),
                        r.status()
                ));
            }
        }
        return result;
    }

    @Override
    public List<Registration> findActiveBySection(String sectionId) {
        String sql = """
                SELECT registration_id, student_id, section_id, registered_at, updated_at, status
                FROM registrations
                WHERE section_id = :sectionId
                  AND status = 'REGISTERED'
                ORDER BY registered_at ASC
                """;
        List<RegRow> rows = jdbc.query(
                sql,
                new MapSqlParameterSource("sectionId", sectionId),
                (rs, rowNum) -> new RegRow(
                        rs.getString("registration_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getTimestamp("registered_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        RegistrationStatus.valueOf(rs.getString("status"))
                )
        );
        if (rows.isEmpty()) {
            return List.of();
        }
        ClassSection section = sectionRepository.findById(sectionId).orElse(null);
        if (section == null) {
            return List.of();
        }
        Map<String, Student> studentCache = new HashMap<>();
        List<Registration> result = new ArrayList<>(rows.size());
        for (RegRow r : rows) {
            Student student = studentCache.computeIfAbsent(
                    r.studentId(),
                    id -> studentRepository.findById(id).orElse(null)
            );
            if (student != null) {
                result.add(new Registration(
                        r.registrationId(),
                        student,
                        section,
                        r.registeredAt(),
                        r.updatedAt(),
                        r.status()
                ));
            }
        }
        return result;
    }

    @Override
    public Optional<Registration> findActiveByStudentAndSection(String studentId, String sectionId) {
        String sql = """
                SELECT registration_id, student_id, section_id, registered_at, updated_at, status
                FROM registrations
                WHERE student_id = :studentId
                  AND section_id = :sectionId
                  AND status = 'REGISTERED'
                LIMIT 1
                """;
        List<RegRow> rows = jdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("studentId", studentId)
                        .addValue("sectionId", sectionId),
                (rs, rowNum) -> new RegRow(
                        rs.getString("registration_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getTimestamp("registered_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        RegistrationStatus.valueOf(rs.getString("status"))
                )
        );
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        RegRow r = rows.get(0);
        Optional<Student> studentOpt = studentRepository.findById(r.studentId());
        Optional<ClassSection> sectionOpt = sectionRepository.findById(r.sectionId());
        if (studentOpt.isEmpty() || sectionOpt.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Registration(
                r.registrationId(),
                studentOpt.get(),
                sectionOpt.get(),
                r.registeredAt(),
                r.updatedAt(),
                r.status()
        ));
    }

    @Override
    public Registration save(Registration registration) {
        String sql = """
                INSERT INTO registrations (
                    registration_id, student_id, section_id, period_id, registered_at, updated_at, status
                ) VALUES (
                    :registrationId, :studentId, :sectionId, :periodId, :registeredAt, :updatedAt, :status
                )
                ON CONFLICT (registration_id) DO UPDATE SET
                    status = EXCLUDED.status,
                    updated_at = EXCLUDED.updated_at
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("registrationId", registration.getRegistrationId())
                .addValue("studentId", registration.getStudent().getUserId())
                .addValue("sectionId", registration.getSection().getSectionId())
                .addValue("periodId", registration.getSection().getPeriod().getPeriodId())
                .addValue("registeredAt", Timestamp.valueOf(registration.getRegisteredAt()))
                .addValue("updatedAt", Timestamp.valueOf(registration.getUpdatedAt()))
                .addValue("status", registration.getStatus().name());
        jdbc.update(sql, params);
        return registration;
    }

    @Override
    public boolean markAsDroppedIfActive(String registrationId, LocalDateTime updatedAt) {
        String sql = """
                UPDATE registrations
                SET status = 'DROPPED',
                    updated_at = :updatedAt
                WHERE registration_id = :registrationId
                  AND status = 'REGISTERED'
                """;
        int updated = jdbc.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("registrationId", registrationId)
                        .addValue("updatedAt", Timestamp.valueOf(updatedAt))
        );
        return updated == 1;
    }

    @Override
    public int batchUpdateStatusBySection(String sectionId, RegistrationStatus status) {
        String sql = """
                UPDATE registrations
                SET status = :status,
                    updated_at = :updatedAt
                WHERE section_id = :sectionId
                  AND status = 'REGISTERED'
                """;
        return jdbc.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("sectionId", sectionId)
                        .addValue("status", status.name())
                        .addValue("updatedAt", Timestamp.valueOf(LocalDateTime.now()))
        );
    }

    private record RegRow(
            String registrationId,
            String studentId,
            String sectionId,
            LocalDateTime registeredAt,
            LocalDateTime updatedAt,
            RegistrationStatus status
    ) {
    }
}
