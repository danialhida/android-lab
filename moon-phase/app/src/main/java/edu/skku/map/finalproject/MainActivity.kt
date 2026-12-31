package edu.skku.map.finalproject

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.format.DateTimeParseException

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val dateInput = findViewById<EditText>(R.id.dateInput)
        findViewById<Button>(R.id.searchButton).setOnClickListener {
            val date = try {
                LocalDate.parse(dateInput.text.toString().trim())
            } catch (e: DateTimeParseException) {
                null
            }
            findViewById<TextInputLayout>(R.id.dateLayout).error =
                if (date == null) "Enter a real date such as 2024-04-08" else null
            show(date)
        }

        if (savedInstanceState == null) dateInput.setText(LocalDate.now().toString())
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        // start with a moon on screen; after a rotation the typed date is only back by now
        findViewById<Button>(R.id.searchButton).performClick()
    }

    /** Shows no moon when there is no valid date. */
    private fun show(date: LocalDate?) {
        val phase = date?.let(MoonPhase::on)
        findViewById<TextView>(R.id.textView).text = phase?.label
        findViewById<ImageView>(R.id.imageView).apply {
            setImageResource(phase?.drawable ?: 0)
            contentDescription = phase?.label
        }
    }
}
