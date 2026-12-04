package com.gsc.bm.calendar;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

/**
 * CA-0f, F5 (DC12, DC27 (6)): the periods of the rewards. The day starts at midnight in Rome (Europe/Rome, with daylight saving time) and
 * the week on Monday; something that happens at an instant belongs to the day and the week of that instant in Rome (a match: the instant it
 * ends). Pure functions, shared by the careers and the economy (EC-1), so both count the same days.
 */
public final class RomeCalendar {

    public static final ZoneId ZONE = ZoneId.of("Europe/Rome");

    private RomeCalendar() {}

    /** The day in Rome at {@code instant}. */
    public static LocalDate day(Instant instant) { return instant.atZone(ZONE).toLocalDate(); }

    /** The Monday of the week in Rome at {@code instant}. */
    public static LocalDate week(Instant instant) { return day(instant).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)); }
}
