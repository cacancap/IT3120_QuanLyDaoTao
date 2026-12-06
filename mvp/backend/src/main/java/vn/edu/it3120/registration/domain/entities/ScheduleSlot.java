package vn.edu.it3120.registration.domain.entities;

import vn.edu.it3120.registration.domain.exception.InvalidScheduleFormatException;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record ScheduleSlot(
        int dayOfWeek,
        int startPeriod,
        int endPeriod,
        String weekPattern,
        String room
) {

    public ScheduleSlot {
        if (dayOfWeek < 2 || dayOfWeek > 8) {
            throw new InvalidScheduleFormatException("dayOfWeek không hợp lệ (2..8): " + dayOfWeek);
        }
        if (startPeriod < 1 || endPeriod < startPeriod || endPeriod > 12) {
            throw new InvalidScheduleFormatException(
                    "Khung tiết học không hợp lệ: " + startPeriod + "-" + endPeriod);
        }
        parseWeekSet(weekPattern);
        room = room == null ? "" : room.trim();
    }

    public boolean conflictsWith(ScheduleSlot other) {
        if (other == null || this.dayOfWeek != other.dayOfWeek) {
            return false;
        }
        boolean periodOverlap = (this.startPeriod <= other.endPeriod)
                && (other.startPeriod <= this.endPeriod);
        if (!periodOverlap) {
            return false;
        }
        Set<Integer> weeksA = parseWeekSet(this.weekPattern);
        Set<Integer> weeksB = parseWeekSet(other.weekPattern);
        for (Integer w : weeksA) {
            if (weeksB.contains(w)) {
                return true;
            }
        }
        return false;
    }

    public static Set<Integer> parseWeekSet(String pattern) {
        if (pattern == null || pattern.isBlank()) {
            throw new InvalidScheduleFormatException("weekPattern không được rỗng");
        }
        Set<Integer> weeks = new HashSet<>();
        String[] tokens = pattern.split(",");
        for (String rawToken : tokens) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                throw new InvalidScheduleFormatException("weekPattern sai định dạng: " + pattern);
            }
            if (token.contains("-")) {
                String[] bounds = token.split("-");
                if (bounds.length != 2) {
                    throw new InvalidScheduleFormatException("Khoảng tuần sai định dạng: " + token);
                }
                int start = parsePositiveInt(bounds[0].trim(), pattern);
                int end = parsePositiveInt(bounds[1].trim(), pattern);
                if (start > end || end > 53) {
                    throw new InvalidScheduleFormatException("Khoảng tuần không hợp lệ: " + token);
                }
                for (int w = start; w <= end; w++) {
                    weeks.add(w);
                }
            } else {
                int single = parsePositiveInt(token, pattern);
                if (single > 53) {
                    throw new InvalidScheduleFormatException("Số tuần không hợp lệ: " + token);
                }
                weeks.add(single);
            }
        }
        if (weeks.isEmpty()) {
            throw new InvalidScheduleFormatException("weekPattern không chứa tuần học nào: " + pattern);
        }
        return weeks;
    }

    private static int parsePositiveInt(String text, String fullPattern) {
        try {
            int val = Integer.parseInt(text);
            if (val <= 0) {
                throw new InvalidScheduleFormatException("Tuần học phải > 0 trong: " + fullPattern);
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new InvalidScheduleFormatException("weekPattern chứa ký tự không phải số: " + fullPattern, ex);
        }
    }

    public String toDisplayString() {
        String dayLabel = dayOfWeek == 8 ? "Chủ nhật" : "Thứ " + dayOfWeek;
        return String.format("%s (Tiết %d-%d, tuần %s, phòng %s)",
                dayLabel, startPeriod, endPeriod, weekPattern, Objects.toString(room, ""));
    }
}
