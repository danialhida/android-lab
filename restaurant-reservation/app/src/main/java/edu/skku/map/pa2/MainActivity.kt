package edu.skku.map.pa2

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import android.widget.Toast
import android.content.Intent

class MainActivity : AppCompatActivity() {

    companion object{
        const val EXT_ID = "extra_key_user"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.xml_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "LoginPage"
        toolbar.setBackgroundColor(Color.MAGENTA)

        val inputStream = applicationContext.assets.open("user_info.json")
        val text = inputStream.readBytes().toString(Charsets.UTF_8)
        val typeToken = object : TypeToken<List<DataModel>>() {}.type
        val InfoUser = Gson().fromJson<List<DataModel>>(text, typeToken)

        val typeid = findViewById<EditText>(R.id.editTextText)
        val typepass = findViewById<EditText>(R.id.editTextText2)
        val button = findViewById<Button>(R.id.button)

        button.setOnClickListener {
            try {
                val user = typeid.text.toString()
                val pass = typepass.text.toString()


                val matchingUser = InfoUser.find { it.id == user && it.passwd == pass }

                if (matchingUser != null) {
                    // User found, perform the necessary actions (e.g., show a toast and start an activity)
                    Toast.makeText(applicationContext, "Login Successful", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity2::class.java).apply {
                        putExtra(EXT_ID, typeid.text.toString())
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(applicationContext, "Login Failed", Toast.LENGTH_SHORT).show()
                }
            }
            catch(e: Exception) {
                Toast.makeText(
                    applicationContext,
                    "$e", Toast.LENGTH_SHORT
                ).show()
            }

        }
    }
}