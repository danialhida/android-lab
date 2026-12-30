package edu.skku.map.pa2

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ExampleUnitTest {
    private val restaurants = Gson().fromJson(File("src/main/assets/restaurant_info.json").readText(), Array<Restaurant>::class.java)
    private val users = Gson().fromJson(File("src/main/assets/user_info.json").readText(), Array<User>::class.java)

    @Test
    fun savedReservationsAreRead() {
        assertEquals(listOf(Reservation(1, 4, "2024-06-01", "18:00")), users.first { it.id == "skku" }.reserved)
        assertEquals(emptyList<Reservation>(), users.first { it.id == "agent1" }.reserved)
    }

    @Test
    fun onlyFutureTimesInsideOpeningHoursCanBeBooked() {
        val pizzaHut = restaurants.first { it.name == "Pizza Hut" } // open 9:00 to 20:00
        val now = LocalDateTime.of(2024, 6, 1, 12, 0)
        fun problem(day: Int, hour: Int, minute: Int = 0) =
            pizzaHut.problemWith(LocalDate.of(2024, 6, day), LocalTime.of(hour, minute), now)

        assertNull(problem(1, 13))
        assertNull(problem(2, 9))
        assertNull(problem(2, 19, 59))
        assertNotNull(problem(1, 11))
        assertNotNull(problem(2, 8, 59))
        assertNotNull(problem(2, 20))
    }
}
