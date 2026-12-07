package vn.edu.it3120.registration.api.dto.admin;

import java.util.List;

public record FinalizePeriodResultDTO(
        String periodId,
        String status,
        int confirmedSections,
        int cancelledSections,
        int totalStudents,
        List<ClassRosterDTO> rosters
) {
}
