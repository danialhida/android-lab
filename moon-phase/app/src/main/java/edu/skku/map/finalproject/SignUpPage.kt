package edu.skku.map.finalproject

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class SignUpPage : AppCompatActivity() {

    private lateinit var signupName: EditText
    private lateinit var signupGender: RadioGroup
    private lateinit var signupAge: EditText
    private lateinit var signupEmail: EditText
    private lateinit var signupPassword: EditText
    private lateinit var signupButton: Button
    private lateinit var loginRedirectText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        signupName = findViewById(R.id.signup_name)
        signupGender = findViewById(R.id.signup_gender)
        signupAge = findViewById(R.id.signup_age)
        signupEmail = findViewById(R.id.signup_email)
        signupPassword = findViewById(R.id.signup_password)
        signupButton = findViewById(R.id.signup_button)
        loginRedirectText = findViewById(R.id.loginRedirectText)

        signupButton.setOnClickListener {
            val name = signupName.text.toString().trim()
            val selectedGenderId = signupGender.checkedRadioButtonId
            val genderRadioButton = findViewById<RadioButton>(selectedGenderId)
            val gender = genderRadioButton?.text.toString()
            val age = signupAge.text.toString().trim()
            val user = signupEmail.text.toString().trim()
            val pass = signupPassword.text.toString().trim()

            if (name.isEmpty()) {
                signupName.error = "Name cannot be empty"
            }
            if (selectedGenderId == -1) {
                Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show()
            }
            if (age.isEmpty()) {
                signupAge.error = "Age cannot be empty"
            }
            if (user.isEmpty()) {
                signupEmail.error = "Email cannot be empty"
            }
            if (pass.isEmpty()) {
                signupPassword.error = "Password cannot be empty"
            } else {
                if (saveUserCredentials(name, gender, age, user, pass)) {
                    Toast.makeText(this, "Signup Successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                } else {
                    Toast.makeText(this, "Signup Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        loginRedirectText.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun saveUserCredentials(name: String, gender: String, age: String, userid: String, password: String): Boolean {
        return try {
            val filename = "user_info.json"
            val file = File(filesDir, filename)
            val usersArray: JSONArray

            if (file.exists()) {
                // Read from internal storage if file exists
                val content = file.readText()
                usersArray = JSONArray(content)
            } else {
                // Read from res/raw and save to internal storage
                val inputStream = resources.openRawResource(R.raw.user_info)
                val bufferedReader = BufferedReader(InputStreamReader(inputStream))
                val content = bufferedReader.use { it.readText() }
                usersArray = JSONArray(content)
                file.writeText(usersArray.toString()) // Save initial content to internal storage
            }

            // Check if the user already exists
            for (i in 0 until usersArray.length()) {
                val user = usersArray.getJSONObject(i)
                if (user.getString("id") == userid) {
                    Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show()
                    return false
                }
            }

            // Add new user to the array
            val newUser = JSONObject().apply {
                put("id", userid)
                put("passwd", password)
                put("info", JSONObject().apply {
                    put("name", name)
                    put("age", age.toInt())
                    put("gender", gender)
                })
                put("ordered", JSONArray())
                put("reserved", JSONArray())
            }
            usersArray.put(newUser)

            // Save the updated array back to the internal storage file
            file.writeText(usersArray.toString())

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
