package vn.edu.it3120.registration.api.dto.admin;

public record SectionDecisionResultDTO(
        String sectionId,
        String newStatus,
        int affectedRegistrations
) {
}
