package de.hda.fbi.efussgaengerzone.domain.model.shop;

import java.time.DayOfWeek;

public record WeeklyOpeningHours(
        OpeningHours monday,
        OpeningHours tuesday,
        OpeningHours wednesday,
        OpeningHours thursday,
        OpeningHours friday,
        OpeningHours saturday
) {
    public OpeningHours getOpeningHoursForDay(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> monday;
            case TUESDAY -> tuesday;
            case WEDNESDAY -> wednesday;
            case THURSDAY -> thursday;
            case FRIDAY -> friday;
            case SATURDAY -> saturday;
            case SUNDAY -> null;
        };
    }
}
