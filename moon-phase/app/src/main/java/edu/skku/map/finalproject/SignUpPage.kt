package edu.skku.map.finalproject

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class SignUpPage : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)
        findViewById<Button>(R.id.signup_button).setOnClickListener { signUp() }
        findViewById<TextView>(R.id.loginRedirectText).setOnClickListener { finish() }
    }

    private fun signUp() {
        val name = findViewById<EditText>(R.id.signup_name)
        val age = findViewById<EditText>(R.id.signup_age)
        val id = findViewById<EditText>(R.id.signup_email)
        val password = findViewById<EditText>(R.id.signup_password)
        val gender = findViewById<RadioGroup>(R.id.signup_gender).checkedRadioButtonId
        val years = age.text.toString().toIntOrNull()

        if (name.text.isBlank()) name.error = "Enter your name"
        if (years !in 1..130) age.error = "Enter an age from 1 to 130"
        if (id.text.isBlank() || ':' in id.text) id.error = "Enter an ID without a colon"
        if (password.text.length < 8) password.error = "Use at least 8 characters"
        if (gender == -1) toast("Please select a gender")
        if (gender == -1 || listOf(name, age, id, password).any { it.error != null }) return

        val info = UserInfo(name.text.toString().trim(), years, findViewById<RadioButton>(gender).text.toString())
        if (UserStore(File(filesDir, MainActivity.USER_FILE)).add(id.text.toString().trim(), password.text.toString(), info)) {
            toast("Account created. Please log in.")
            finish()
        } else {
            id.error = "This ID is already taken"
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
}
