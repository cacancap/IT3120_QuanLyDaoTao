package vn.edu.it3120.registration.domain;

import org.junit.jupiter.api.Test;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.exception.InvalidScheduleFormatException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleSlotTest {

    @Test
    void conflictsWith_sameDayOverlappingPeriodsAndWeeks_returnsTrue() {
        ScheduleSlot s1 = new ScheduleSlot(4, 1, 3, "25-32", "D9-301");
        ScheduleSlot s2 = new ScheduleSlot(4, 2, 4, "28-35", "TC-201");

        assertTrue(s1.conflictsWith(s2));
        assertTrue(s2.conflictsWith(s1));
    }

    @Test
    void conflictsWith_disjointWeeks_returnsFalse() {
        ScheduleSlot s1 = new ScheduleSlot(4, 1, 3, "25-32", "D9-301");
        ScheduleSlot s2 = new ScheduleSlot(4, 1, 3, "35-42", "D3-101");

        assertFalse(s1.conflictsWith(s2));
    }

    @Test
    void conflictsWith_commaSeparatedWeeks_detectsOverlap() {
        ScheduleSlot s1 = new ScheduleSlot(5, 7, 9, "25-28,31-34", "D9-302");
        ScheduleSlot s2 = new ScheduleSlot(5, 9, 10, "31,33", "B1-201");
        ScheduleSlot s3 = new ScheduleSlot(5, 7, 9, "29-30", "B1-202");

        assertEquals(Set.of(25, 26, 27, 28, 31, 32, 33, 34), ScheduleSlot.parseWeekSet("25-28,31-34"));
        assertTrue(s1.conflictsWith(s2));
        assertFalse(s1.conflictsWith(s3));
    }

    @Test
    void constructor_invalidWeekPattern_throwsInvalidScheduleFormatException() {
        assertThrows(InvalidScheduleFormatException.class,
                () -> new ScheduleSlot(2, 1, 3, "32-25", "D9-301"));
        assertThrows(InvalidScheduleFormatException.class,
                () -> new ScheduleSlot(2, 1, 3, "abc", "D9-301"));
    }
}
