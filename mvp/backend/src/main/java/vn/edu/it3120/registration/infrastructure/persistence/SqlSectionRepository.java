package vn.edu.it3120.registration.infrastructure.persistence;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.enums.PeriodStatus;
import vn.edu.it3120.registration.domain.enums.SectionStatus;
import vn.edu.it3120.registration.domain.repositories.ISectionRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class SqlSectionRepository implements ISectionRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public SqlSectionRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<ClassSection> findById(String sectionId) {
        return findSection(sectionId, false);
    }

    @Override
    public Optional<ClassSection> findByIdForUpdate(String sectionId) {
        return findSection(sectionId, true);
    }

    private Optional<ClassSection> findSection(String sectionId, boolean forUpdate) {
        String sql = """
                SELECT cs.section_id, cs.approved_by, cs.instructor_name,
                       cs.min_slots, cs.max_slots, cs.enrolled_count, cs.status AS section_status,
                       rp.period_id, rp.staff_id, rp.semester_id, rp.open_at, rp.close_at,
                       rp.min_credits, rp.max_credits, rp.status AS period_status,
                       c.course_id, c.course_name, c.credits
                FROM class_sections cs
                JOIN registration_periods rp ON rp.period_id = cs.period_id
                JOIN courses c ON c.course_id = cs.course_id
                WHERE cs.section_id = :sectionId
                """ + (forUpdate ? " FOR UPDATE OF cs" : "");
        List<SectionRow> rows = querySectionRows(sql, new MapSqlParameterSource("sectionId", sectionId));
        List<ClassSection> hydrated = hydrateSections(rows);
        return hydrated.stream().findFirst();
    }

    @Override
    public List<ClassSection> searchOpenSections(String periodId, String keyword, boolean onlyAvailable) {
        StringBuilder sql = new StringBuilder("""
                SELECT cs.section_id, cs.approved_by, cs.instructor_name,
                       cs.min_slots, cs.max_slots, cs.enrolled_count, cs.status AS section_status,
                       rp.period_id, rp.staff_id, rp.semester_id, rp.open_at, rp.close_at,
                       rp.min_credits, rp.max_credits, rp.status AS period_status,
                       c.course_id, c.course_name, c.credits
                FROM class_sections cs
                JOIN registration_periods rp ON rp.period_id = cs.period_id
                JOIN courses c ON c.course_id = cs.course_id
                WHERE cs.period_id = :periodId
                  AND cs.status IN ('OPEN', 'CONFIRMED')
                """);
        MapSqlParameterSource params = new MapSqlParameterSource("periodId", periodId);
        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                      AND (LOWER(cs.section_id) LIKE :kw ESCAPE '\\'
                           OR LOWER(c.course_id) LIKE :kw ESCAPE '\\'
                           OR LOWER(c.course_name) LIKE :kw ESCAPE '\\'
                           OR LOWER(cs.instructor_name) LIKE :kw ESCAPE '\\')
                    """);
            params.addValue("kw", "%" + escapeLike(keyword.trim().toLowerCase()) + "%");
        }
        if (onlyAvailable) {
            sql.append("  AND cs.status = 'OPEN' AND cs.enrolled_count < cs.max_slots\n");
        }
        sql.append("ORDER BY c.course_id, cs.section_id");
        return hydrateSections(querySectionRows(sql.toString(), params));
    }

    @Override
    public List<ClassSection> findAllByPeriod(String periodId) {
        String sql = """
                SELECT cs.section_id, cs.approved_by, cs.instructor_name,
                       cs.min_slots, cs.max_slots, cs.enrolled_count, cs.status AS section_status,
                       rp.period_id, rp.staff_id, rp.semester_id, rp.open_at, rp.close_at,
                       rp.min_credits, rp.max_credits, rp.status AS period_status,
                       c.course_id, c.course_name, c.credits
                FROM class_sections cs
                JOIN registration_periods rp ON rp.period_id = cs.period_id
                JOIN courses c ON c.course_id = cs.course_id
                WHERE cs.period_id = :periodId
                ORDER BY c.course_id, cs.section_id
                """;
        return hydrateSections(querySectionRows(sql, new MapSqlParameterSource("periodId", periodId)));
    }

    @Override
    public List<ClassSection> findUnderEnrolledByPeriod(String periodId) {
        String sql = """
                SELECT cs.section_id, cs.approved_by, cs.instructor_name,
                       cs.min_slots, cs.max_slots, cs.enrolled_count, cs.status AS section_status,
                       rp.period_id, rp.staff_id, rp.semester_id, rp.open_at, rp.close_at,
                       rp.min_credits, rp.max_credits, rp.status AS period_status,
                       c.course_id, c.course_name, c.credits
                FROM class_sections cs
                JOIN registration_periods rp ON rp.period_id = cs.period_id
                JOIN courses c ON c.course_id = cs.course_id
                WHERE cs.period_id = :periodId
                  AND cs.status = 'OPEN'
                  AND cs.enrolled_count < cs.min_slots
                ORDER BY cs.enrolled_count ASC, cs.section_id
                """;
        return hydrateSections(querySectionRows(sql, new MapSqlParameterSource("periodId", periodId)));
    }

    @Override
    public boolean atomicIncrementEnrollment(String sectionId) {
        String sql = """
                UPDATE class_sections
                SET enrolled_count = enrolled_count + 1
                WHERE section_id = :sectionId
                  AND status = 'OPEN'
                  AND enrolled_count < max_slots
                """;
        int updated = jdbc.update(sql, new MapSqlParameterSource("sectionId", sectionId));
        return updated == 1;
    }

    @Override
    public boolean atomicDecrementEnrollment(String sectionId) {
        String sql = """
                UPDATE class_sections
                SET enrolled_count = enrolled_count - 1
                WHERE section_id = :sectionId
                  AND enrolled_count > 0
                """;
        int updated = jdbc.update(sql, new MapSqlParameterSource("sectionId", sectionId));
        return updated == 1;
    }

    @Override
    public void lockSectionsInOrder(List<String> sectionIds) {
        if (sectionIds == null || sectionIds.isEmpty()) {
            return;
        }
        List<String> sortedIds = sectionIds.stream()
                .filter(id -> id != null && !id.isBlank())
                .distinct()
                .sorted()
                .toList();
        if (sortedIds.isEmpty()) {
            return;
        }
        // Acquire row-level locks in deterministic section_id order to prevent switch deadlocks
        String sql = """
                SELECT section_id
                FROM class_sections
                WHERE section_id IN (:sectionIds)
                ORDER BY section_id
                FOR UPDATE
                """;
        jdbc.query(sql, new MapSqlParameterSource("sectionIds", sortedIds), (rs, rowNum) -> rs.getString("section_id"));
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    @Override
    public ClassSection save(ClassSection section) {
        String sql = """
                INSERT INTO class_sections (
                    section_id, period_id, course_id, approved_by, instructor_name,
                    min_slots, max_slots, enrolled_count, status
                ) VALUES (
                    :sectionId, :periodId, :courseId, :approvedBy, :instructorName,
                    :minSlots, :maxSlots, :enrolledCount, :status
                )
                ON CONFLICT (section_id) DO UPDATE SET
                    approved_by = EXCLUDED.approved_by,
                    instructor_name = EXCLUDED.instructor_name,
                    min_slots = EXCLUDED.min_slots,
                    max_slots = EXCLUDED.max_slots,
                    status = EXCLUDED.status
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("sectionId", section.getSectionId())
                .addValue("periodId", section.getPeriod().getPeriodId())
                .addValue("courseId", section.getCourse().getCourseId())
                .addValue("approvedBy", section.getApprovedBy())
                .addValue("instructorName", section.getInstructorName())
                .addValue("minSlots", section.getMinSlots())
                .addValue("maxSlots", section.getMaxSlots())
                .addValue("enrolledCount", section.getEnrolledCount())
                .addValue("status", section.getStatus().name());
        jdbc.update(sql, params);

        jdbc.update("DELETE FROM schedule_slots WHERE section_id = :sectionId",
                new MapSqlParameterSource("sectionId", section.getSectionId()));
        if (!section.getScheduleSlots().isEmpty()) {
            String insertSlotSql = """
                    INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room)
                    VALUES (:sectionId, :dayOfWeek, :startPeriod, :endPeriod, :weekPattern, :room)
                    """;
            MapSqlParameterSource[] batch = section.getScheduleSlots().stream()
                    .map(slot -> new MapSqlParameterSource()
                            .addValue("sectionId", section.getSectionId())
                            .addValue("dayOfWeek", slot.dayOfWeek())
                            .addValue("startPeriod", slot.startPeriod())
                            .addValue("endPeriod", slot.endPeriod())
                            .addValue("weekPattern", slot.weekPattern())
                            .addValue("room", slot.room()))
                    .toArray(MapSqlParameterSource[]::new);
            jdbc.batchUpdate(insertSlotSql, batch);
        }
        return section;
    }

    private List<SectionRow> querySectionRows(String sql, MapSqlParameterSource params) {
        return jdbc.query(sql, params, (rs, rowNum) -> {
            RegistrationPeriod period = new RegistrationPeriod(
                    rs.getString("period_id"),
                    rs.getString("staff_id"),
                    rs.getString("semester_id"),
                    rs.getTimestamp("open_at").toLocalDateTime(),
                    rs.getTimestamp("close_at").toLocalDateTime(),
                    rs.getInt("min_credits"),
                    rs.getInt("max_credits"),
                    PeriodStatus.valueOf(rs.getString("period_status"))
            );
            return new SectionRow(
                    rs.getString("section_id"),
                    period,
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("credits"),
                    rs.getString("approved_by"),
                    rs.getString("instructor_name"),
                    rs.getInt("min_slots"),
                    rs.getInt("max_slots"),
                    rs.getInt("enrolled_count"),
                    SectionStatus.valueOf(rs.getString("section_status"))
            );
        });
    }

    private List<ClassSection> hydrateSections(List<SectionRow> rows) {
        if (rows.isEmpty()) {
            return List.of();
        }
        Set<String> sectionIds = rows.stream().map(SectionRow::sectionId).collect(Collectors.toSet());
        Set<String> courseIds = rows.stream().map(SectionRow::courseId).collect(Collectors.toSet());

        Map<String, List<ScheduleSlot>> slotsBySection = loadScheduleSlots(sectionIds);
        Map<String, List<Course>> prereqsByCourse = loadPrerequisites(courseIds);

        Map<String, Course> courseCache = new LinkedHashMap<>();
        List<ClassSection> result = new ArrayList<>(rows.size());
        for (SectionRow r : rows) {
            Course course = courseCache.computeIfAbsent(r.courseId(), id -> new Course(
                    r.courseId(),
                    r.courseName(),
                    r.credits(),
                    prereqsByCourse.getOrDefault(r.courseId(), List.of())
            ));
            result.add(new ClassSection(
                    r.sectionId(),
                    r.period(),
                    course,
                    r.approvedBy(),
                    r.instructorName(),
                    r.minSlots(),
                    r.maxSlots(),
                    r.enrolledCount(),
                    r.status(),
                    slotsBySection.getOrDefault(r.sectionId(), List.of())
            ));
        }
        return result;
    }

    private Map<String, List<ScheduleSlot>> loadScheduleSlots(Set<String> sectionIds) {
        String sql = """
                SELECT section_id, day_of_week, start_period, end_period, week_pattern, room
                FROM schedule_slots
                WHERE section_id IN (:sectionIds)
                ORDER BY day_of_week, start_period
                """;
        Map<String, List<ScheduleSlot>> map = new HashMap<>();
        jdbc.query(sql, new MapSqlParameterSource("sectionIds", sectionIds), rs -> {
            String sectionId = rs.getString("section_id");
            ScheduleSlot slot = new ScheduleSlot(
                    rs.getInt("day_of_week"),
                    rs.getInt("start_period"),
                    rs.getInt("end_period"),
                    rs.getString("week_pattern"),
                    rs.getString("room")
            );
            map.computeIfAbsent(sectionId, k -> new ArrayList<>()).add(slot);
        });
        return map;
    }

    private Map<String, List<Course>> loadPrerequisites(Set<String> courseIds) {
        String sql = """
                SELECT cp.course_id, pc.course_id AS prereq_id, pc.course_name AS prereq_name, pc.credits AS prereq_credits
                FROM course_prerequisites cp
                JOIN courses pc ON pc.course_id = cp.prerequisite_course_id
                WHERE cp.course_id IN (:courseIds)
                ORDER BY pc.course_id
                """;
        Map<String, List<Course>> map = new HashMap<>();
        jdbc.query(sql, new MapSqlParameterSource("courseIds", courseIds), rs -> {
            String courseId = rs.getString("course_id");
            Course prereq = new Course(
                    rs.getString("prereq_id"),
                    rs.getString("prereq_name"),
                    rs.getInt("prereq_credits"),
                    List.of()
            );
            map.computeIfAbsent(courseId, k -> new ArrayList<>()).add(prereq);
        });
        return map;
    }

    private record SectionRow(
            String sectionId,
            RegistrationPeriod period,
            String courseId,
            String courseName,
            int credits,
            String approvedBy,
            String instructorName,
            int minSlots,
            int maxSlots,
            int enrolledCount,
            SectionStatus status
    ) {
    }
}
