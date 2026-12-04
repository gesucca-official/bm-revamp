package com.gsc.bm.calendar;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * CA-0f, F5 (DC12, DC27 (6)): the day starts at midnight in Rome, with daylight saving time, and the week on Monday. The assumptions of the
 * economy model (docs/economia/consegne.md): the day of a match is the day it ends, in Rome.
 */
class RomeCalendarTest {

    private static LocalDate day(String instant) { return RomeCalendar.day(Instant.parse(instant)); }

    private static LocalDate week(String instant) { return RomeCalendar.week(Instant.parse(instant)); }

    private static LocalDate d(String date) { return LocalDate.parse(date); }

    @Test
    void midnightInRomeInWinterAndInSummer() {
        // Winter: UTC+1.
        assertEquals(d("2026-01-14"), day("2026-01-14T22:59:59Z"));
        assertEquals(d("2026-01-15"), day("2026-01-14T23:00:00Z"));
        // Summer: UTC+2.
        assertEquals(d("2026-07-01"), day("2026-07-01T21:59:59Z"));
        assertEquals(d("2026-07-02"), day("2026-07-01T22:00:00Z"));
    }

    @Test
    void theDaysOfTheClockChangesLast23And25Hours() {
        // 29 March 2026: 02:00 becomes 03:00. The day goes from 23:00Z of the 28th to 22:00Z of the 29th.
        assertEquals(d("2026-03-28"), day("2026-03-28T22:59:59Z"));
        assertEquals(d("2026-03-29"), day("2026-03-28T23:00:00Z"));
        assertEquals(d("2026-03-29"), day("2026-03-29T00:59:59Z"));
        assertEquals(d("2026-03-29"), day("2026-03-29T01:00:00Z"));   // 03:00 summer time
        assertEquals(d("2026-03-29"), day("2026-03-29T21:59:59Z"));
        assertEquals(d("2026-03-30"), day("2026-03-29T22:00:00Z"));
        assertEquals(Duration.ofHours(23), Duration.between(Instant.parse("2026-03-28T23:00:00Z"), Instant.parse("2026-03-29T22:00:00Z")));
        // 25 October 2026: 03:00 becomes 02:00. The day goes from 22:00Z of the 24th to 23:00Z of the 25th.
        assertEquals(d("2026-10-24"), day("2026-10-24T21:59:59Z"));
        assertEquals(d("2026-10-25"), day("2026-10-24T22:00:00Z"));
        assertEquals(d("2026-10-25"), day("2026-10-25T00:30:00Z"));   // 02:30 summer time
        assertEquals(d("2026-10-25"), day("2026-10-25T01:30:00Z"));   // 02:30 again, winter time
        assertEquals(d("2026-10-25"), day("2026-10-25T22:59:59Z"));
        assertEquals(d("2026-10-26"), day("2026-10-25T23:00:00Z"));
    }

    @Test
    void theWeekStartsOnMondayInRome() {
        // Sunday 6 December 2026, 23:59:59 in Rome, is in the week of Monday 30 November; one second later the week of the 7th starts.
        assertEquals(d("2026-11-30"), week("2026-12-06T22:59:59Z"));
        assertEquals(d("2026-12-07"), week("2026-12-06T23:00:00Z"));
        assertEquals(d("2026-12-07"), day("2026-12-06T23:00:00Z"));
        // In UTC it is still Sunday: the week is that of Rome.
        assertEquals(d("2026-12-07"), week("2026-12-06T23:30:00Z"));
        // Across the change of October: Sunday 25 at 23:59:59 winter time, then Monday 26.
        assertEquals(d("2026-10-19"), week("2026-10-25T22:59:59Z"));
        assertEquals(d("2026-10-26"), week("2026-10-25T23:00:00Z"));
        // A Monday is its own week, from its first second.
        assertEquals(d("2026-11-30"), week("2026-11-29T23:00:00Z"));
    }

    @Test
    void aMatchBelongsToTheDayItEnds() {
        // Started at 23:50 of 4 December in Rome, ended at 00:10 of the 5th: the 5th (the facts take the end, CareerFactsTest).
        Instant started = Instant.parse("2026-12-04T22:50:00Z"), ended = Instant.parse("2026-12-04T23:10:00Z");
        assertEquals(d("2026-12-04"), RomeCalendar.day(started));
        assertEquals(d("2026-12-05"), RomeCalendar.day(ended));
    }
}
