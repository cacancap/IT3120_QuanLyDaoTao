package vn.edu.it3120.registration.api.dto;

public record DropResultDTO(
        String sectionId,
        int remainingCredits,
        int minCredits,
        boolean belowMinCredits,
        String warningMessage,
        int enrolledCount,
        int remainingSlots
) {
}
