package vn.edu.it3120.registration.api.dto.admin;

import vn.edu.it3120.registration.api.dto.PeriodDTO;

import java.util.List;

public record PeriodStatisticsDTO(
        PeriodDTO period,
        int totalSections,
        int openSections,
        int confirmedSections,
        int cancelledSections,
        int fullSections,
        int underEnrolledSections,
        int totalEnrollments,
        List<SectionStatDTO> sections
) {
}
