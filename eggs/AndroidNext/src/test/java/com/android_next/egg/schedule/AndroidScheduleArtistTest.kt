package com.android_next.egg.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.Month

class AndroidScheduleArtistTest {

    @Test
    fun resolveCurrentMilestone_crossYearSchedule() {
        // Beta: 2026-12, Platform Stability: 2027-02, Final Release: 2027-06
        fun resolve(date: LocalDate): TimelineMilestone? {
            return resolveCurrentMilestone(
                currentDate = date,
                releaseYear = 2027,
                betaReleaseMonth = Month.DECEMBER,
                platformStabilityMonth = Month.FEBRUARY,
                releaseMonth = Month.JUNE,
            )
        }

        assertNull(resolve(LocalDate.of(2026, Month.NOVEMBER, 30)))
        assertEquals(TimelineMilestone.BetaReleases, resolve(LocalDate.of(2026, Month.DECEMBER, 1)))
        assertEquals(TimelineMilestone.BetaReleases, resolve(LocalDate.of(2026, Month.DECEMBER, 18)))
        assertEquals(TimelineMilestone.BetaReleases, resolve(LocalDate.of(2027, Month.JANUARY, 31)))
        assertEquals(TimelineMilestone.PlatformStability, resolve(LocalDate.of(2027, Month.FEBRUARY, 1)))
        assertEquals(TimelineMilestone.PlatformStability, resolve(LocalDate.of(2027, Month.MAY, 31)))
        assertEquals(TimelineMilestone.FinalRelease, resolve(LocalDate.of(2027, Month.JUNE, 1)))
        assertEquals(TimelineMilestone.FinalRelease, resolve(LocalDate.of(2027, Month.AUGUST, 15)))
    }

    @Test
    fun resolveCurrentMilestone_sameYearSchedule() {
        // Beta: 2026-02, Platform Stability: 2026-03, Final Release: 2026-06
        fun resolve(date: LocalDate): TimelineMilestone? {
            return resolveCurrentMilestone(
                currentDate = date,
                releaseYear = 2026,
                betaReleaseMonth = Month.FEBRUARY,
                platformStabilityMonth = Month.MARCH,
                releaseMonth = Month.JUNE,
            )
        }

        assertNull(resolve(LocalDate.of(2026, Month.JANUARY, 31)))
        assertEquals(TimelineMilestone.BetaReleases, resolve(LocalDate.of(2026, Month.FEBRUARY, 1)))
        assertEquals(TimelineMilestone.PlatformStability, resolve(LocalDate.of(2026, Month.MARCH, 1)))
        assertEquals(TimelineMilestone.FinalRelease, resolve(LocalDate.of(2026, Month.JUNE, 1)))
    }
}
