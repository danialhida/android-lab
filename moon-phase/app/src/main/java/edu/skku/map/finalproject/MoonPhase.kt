package edu.skku.map.finalproject

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class MoonPhase(val label: String, val drawable: Int) {
    NEW("New Moon", R.drawable.moon_new),
    WAXING_CRESCENT("Waxing Crescent", R.drawable.waxing_crescent),
    FIRST_QUARTER("First Quarter", R.drawable.first_quarter),
    WAXING_GIBBOUS("Waxing Gibbous", R.drawable.waxing_gibbous),
    FULL("Full Moon", R.drawable.moon_full),
    WANING_GIBBOUS("Waning Gibbous", R.drawable.waning_gibbous),
    LAST_QUARTER("Last Quarter", R.drawable.last_quarter),
    WANING_CRESCENT("Waning Crescent", R.drawable.waning_crescent);

    companion object {
        private const val CYCLE_DAYS = 29.530588853
        private val KNOWN_NEW_MOON = LocalDateTime.of(2000, 1, 6, 18, 14) // UTC

        // shortcut: uses the average cycle, so it can be about half a day off; use an astronomy library for exact times
        fun on(date: LocalDate): MoonPhase {
            val days = Duration.between(KNOWN_NEW_MOON, date.atTime(LocalTime.NOON)).toMinutes() / 1440.0
            val position = (days / CYCLE_DAYS).mod(1.0) // 0 is a new moon, 0.5 is a full moon
            return entries[Math.round(position * entries.size).toInt() % entries.size]
        }
    }
}
