package edu.skku.map.pa2

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class User(
    val id: String,
    val passwd: String,
    val reserved: List<Reservation>
)

data class Reservation(
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("number_of_people") val people: Int,
    val date: String,
    val time: String
)

data class Restaurant(
    val id: Int,
    @SerializedName("restaurant") val name: String,
    val openingHours: Hours
) {
    data class Hours(val open: String, val close: String)

    /** Explains why this time cannot be booked, or returns null when it can. */
    fun problemWith(date: LocalDate, time: LocalTime, now: LocalDateTime): String? {
        val hours = DateTimeFormatter.ofPattern("H:mm")
        val open = LocalTime.parse(openingHours.open, hours)
        val close = LocalTime.parse(openingHours.close, hours)
        return when {
            !date.atTime(time).isAfter(now) -> "Please choose a time in the future"
            time < open || time >= close -> "$name is open from ${openingHours.open} to ${openingHours.close}"
            else -> null
        }
    }
}
