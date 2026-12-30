package edu.skku.map.finalproject

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class SecondActivity : AppCompatActivity() {

    private lateinit var dateInput: EditText
    private lateinit var searchButton: Button
    private lateinit var imageView: ImageView
    private lateinit var textView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        // Initialize views
        dateInput = findViewById(R.id.dateInput)
        searchButton = findViewById(R.id.searchButton)
        imageView = findViewById(R.id.imageView)
        textView = findViewById(R.id.textView)

        // Set click listener for the search button
        searchButton.setOnClickListener {
            fetchMoonPhaseForDate()
        }

    }

    private fun fetchMoonPhaseForDate() {
        val inputDateStr = dateInput.text.toString().trim()

        if (inputDateStr.isEmpty()) {
            dateInput.error = "Please enter a date"
            return
        }

        try {
            // Parse input date
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = dateFormat.parse(inputDateStr)

            // Calculate moon phase
            val phase = calculateMoonPhase(date)

            // Get moon phase description
            val moonPhaseText = getMoonPhaseText(phase)
            textView.setText("Moon Phase: "+moonPhaseText)

            // Update UI with moon phase description
            val drawableId = getMoonPhaseDrawableId(moonPhaseText)
            imageView.setImageResource(drawableId)

        } catch (e: Exception) {
            e.printStackTrace()
            textView.text = "Error: ${e.message}"
        }
    }

    private fun calculateMoonPhase(date: Date): Int {
        val calendar = Calendar.getInstance()
        calendar.time = date

        // Calculate day of the year
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        // Calculate moon phase (0 to 7)
        val phase = (dayOfYear / 29.53).toInt() % 8

        return phase
    }

    private fun getMoonPhaseText(phase: Int): String {
        return when (phase) {
            0 -> "New Moon"
            1 -> "Waxing Crescent"
            2 -> "First Quarter"
            3 -> "Waxing Gibbous"
            4 -> "Full Moon"
            5 -> "Waning Gibbous"
            6 -> "Last Quarter"
            7 -> "Waning Crescent"
            else -> "Unknown"
        }
    }

    private fun getMoonPhaseDrawableId(moonPhaseText: String): Int {
        return when (moonPhaseText) { // Trim here to ensure no trailing whitespace affects matching
            "New Moon" -> R.drawable.moon_new
            "Waxing Crescent" -> R.drawable.waxing_crescent
            "First Quarter" -> R.drawable.first_quarter
            "Waxing Gibbous" -> R.drawable.waxing_gibbous
            "Full Moon" -> R.drawable.moon_full
            "Waning Gibbous" -> R.drawable.waning_gibbous
            "Last Quarter" -> R.drawable.last_quarter
            "Waning Crescent" -> R.drawable.waning_crescent
            else -> R.drawable.ic_launcher_background
        }
    }
}
