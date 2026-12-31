package edu.skku.map.finalproject

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {
    @Test
    fun phasesMatchKnownDates() {
        val known = mapOf(
            "2023-10-14" to MoonPhase.NEW, // solar eclipse
            "2024-04-08" to MoonPhase.NEW, // solar eclipse
            "2022-11-08" to MoonPhase.FULL, // lunar eclipse
            "2025-03-14" to MoonPhase.FULL, // lunar eclipse
            "1999-08-11" to MoonPhase.NEW, // solar eclipse, before the reference date
        )
        for ((date, phase) in known) assertEquals(date, phase, MoonPhase.on(LocalDate.parse(date)))
    }
}
