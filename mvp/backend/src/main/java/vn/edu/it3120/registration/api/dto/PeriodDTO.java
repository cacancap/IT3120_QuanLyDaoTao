package vn.edu.it3120.registration.api.dto;

import java.time.LocalDateTime;

public record PeriodDTO(
        String periodId,
        String semesterId,
        LocalDateTime openAt,
        LocalDateTime closeAt,
        int minCredits,
        int maxCredits,
        String status,
        boolean openNow,
        boolean readOnly
) {
}
