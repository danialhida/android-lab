package edu.skku.map.finalproject

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.format.DateTimeParseException

class SecondActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        val dateInput = findViewById<EditText>(R.id.dateInput)
        findViewById<Button>(R.id.searchButton).setOnClickListener {
            try {
                val phase = MoonPhase.on(LocalDate.parse(dateInput.text.toString().trim()))
                findViewById<TextView>(R.id.textView).text = getString(R.string.moon_phase, phase.label)
                findViewById<ImageView>(R.id.imageView).apply {
                    setImageResource(phase.drawable)
                    contentDescription = phase.label
                }
            } catch (e: DateTimeParseException) {
                dateInput.error = "Enter a real date such as 2024-04-08"
            }
        }
    }
}
