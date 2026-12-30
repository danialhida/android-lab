package edu.skku.map.pa2

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.gson.Gson

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXT_ID = "extra_key_user"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.xml_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "LoginPage"
        toolbar.setBackgroundColor(Color.MAGENTA)

        val users = assets.open("user_info.json").reader().use { Gson().fromJson(it, Array<User>::class.java) }
        val id = findViewById<EditText>(R.id.editTextText)
        val password = findViewById<EditText>(R.id.editTextText2)

        findViewById<Button>(R.id.button).setOnClickListener {
            val user = users.find { it.id == id.text.toString().trim() && it.passwd == password.text.toString() }
            if (user == null) {
                Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show()
            } else {
                password.text.clear()
                startActivity(Intent(this, MainActivity2::class.java).putExtra(EXT_ID, user.id))
            }
        }
    }
}
