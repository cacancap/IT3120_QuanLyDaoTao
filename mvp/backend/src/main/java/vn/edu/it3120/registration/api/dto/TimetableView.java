package vn.edu.it3120.registration.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TimetableView(
        String periodId,
        String semesterId,
        String periodStatus,
        LocalDateTime openAt,
        LocalDateTime closeAt,
        boolean readOnly,
        String readOnlyCode,
        int totalCredits,
        int minCredits,
        int maxCredits,
        boolean belowMinCredits,
        String creditWarningMessage,
        List<RegistrationDTO> items
) {
}
