package edu.skku.map.pa2

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class MainActivity2 : AppCompatActivity() {

    private lateinit var restaurants: List<Restaurant>
    private lateinit var adapter: ArrayAdapter<Reservation>
    private lateinit var file: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        val userId = intent.getStringExtra(MainActivity.EXT_ID)
        findViewById<TextView>(R.id.textView1).text = getString(R.string.user_id, userId)
        findViewById<ImageView>(R.id.imageView).setImageResource(R.drawable.food)

        restaurants = assets.open("restaurant_info.json").reader()
            .use { Gson().fromJson(it, Array<Restaurant>::class.java) }.toList()
        val user = assets.open("user_info.json").reader()
            .use { Gson().fromJson(it, Array<User>::class.java) }.first { it.id == userId }

        // the assets are read-only, so the full list is saved here after the first booking
        file = File(filesDir, "reservations_${user.id}.json")
        val saved = if (file.exists()) {
            Gson().fromJson(file.readText(), Array<Reservation>::class.java).toList()
        } else {
            user.reserved
        }

        adapter = object : ArrayAdapter<Reservation>(this, R.layout.reserve_layout, saved.toMutableList()) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = convertView ?: layoutInflater.inflate(R.layout.reserve_layout, parent, false)
                val reservation = getItem(position)!!
                row.findViewById<TextView>(R.id.RestaurantName).text =
                    restaurants.find { it.id == reservation.restaurantId }?.name
                row.findViewById<TextView>(R.id.NumberPeople).text =
                    resources.getQuantityString(R.plurals.people, reservation.people, reservation.people)
                row.findViewById<TextView>(R.id.TimeReserve).text =
                    getString(R.string.date_time, reservation.date, reservation.time)
                return row
            }
        }
        val list = findViewById<ListView>(R.id.listview)
        list.adapter = adapter
        list.emptyView = findViewById(R.id.empty)
        findViewById<Button>(R.id.button).setOnClickListener { chooseRestaurant() }
    }

    private fun chooseRestaurant() {
        AlertDialog.Builder(this)
            .setTitle("Choose a restaurant")
            .setItems(restaurants.map { it.name }.toTypedArray()) { _, index -> chooseDate(restaurants[index]) }
            .show()
    }

    private fun chooseDate(restaurant: Restaurant) {
        val first = LocalDateTime.now().plusHours(6).toLocalDate() // from 18:00 on, start with tomorrow
        val dialog = DatePickerDialog(this, { _, year, month, day ->
            chooseTime(restaurant, LocalDate.of(year, month + 1, day))
        }, first.year, first.monthValue - 1, first.dayOfMonth)
        dialog.datePicker.minDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun chooseTime(restaurant: Restaurant, date: LocalDate) {
        TimePickerDialog(this, { _, hour, minute ->
            val time = LocalTime.of(hour, minute)
            val problem = restaurant.problemWith(date, time, LocalDateTime.now())
            if (problem == null) {
                choosePeople(restaurant, date, time)
            } else {
                Toast.makeText(this, problem, Toast.LENGTH_LONG).show()
                chooseTime(restaurant, date)
            }
        }, 18, 0, true).show()
    }

    private fun choosePeople(restaurant: Restaurant, date: LocalDate, time: LocalTime) {
        val picker = NumberPicker(this).apply {
            minValue = 1
            maxValue = 20
            value = 2
        }
        AlertDialog.Builder(this)
            .setTitle("How many people?")
            .setView(picker)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Reserve") { _, _ ->
                picker.clearFocus() // keeps a number that was typed instead of scrolled
                adapter.add(Reservation(restaurant.id, picker.value, date.toString(), time.toString()))
                file.writeText(Gson().toJson(List(adapter.count) { adapter.getItem(it) }))
            }
            .show()
    }
}
