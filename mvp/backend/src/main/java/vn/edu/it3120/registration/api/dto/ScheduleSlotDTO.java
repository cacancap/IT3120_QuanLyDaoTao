package vn.edu.it3120.registration.api.dto;

public record ScheduleSlotDTO(
        int dayOfWeek,
        int startPeriod,
        int endPeriod,
        String weekPattern,
        String room,
        String display
) {
}
