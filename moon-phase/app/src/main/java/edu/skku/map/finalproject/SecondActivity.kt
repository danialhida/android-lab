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
                show(LocalDate.parse(dateInput.text.toString().trim()))
            } catch (e: DateTimeParseException) {
                dateInput.error = "Enter a real date such as 2024-04-08"
            }
        }

        if (savedInstanceState == null) dateInput.setText(LocalDate.now().toString())
        findViewById<Button>(R.id.searchButton).performClick() // start with a moon on screen
    }

    private fun show(date: LocalDate) {
        val phase = MoonPhase.on(date)
        findViewById<TextView>(R.id.textView).text = phase.label
        findViewById<ImageView>(R.id.imageView).apply {
            setImageResource(phase.drawable)
            contentDescription = phase.label
        }
    }
}
