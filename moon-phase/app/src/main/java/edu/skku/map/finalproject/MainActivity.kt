package edu.skku.map.finalproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.facebook.*
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.*

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXT_ID = "extra_key_user"
        const val USER_INFO_FILE = "user_info.json"
    }

    private lateinit var infoUser: List<DataModel>
    private lateinit var callbackManager: CallbackManager
    private lateinit var loginManager: LoginManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.page_login)

        // Initialize Facebook SDK
        FacebookSdk.sdkInitialize(applicationContext)
        callbackManager = CallbackManager.Factory.create()
        loginManager = LoginManager.getInstance()

        // Check and load user info data from internal storage or raw resource
        if (loadUserInfoFromInternalStorage()) {
            setupLoginViews()
        } else {
            Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupLoginViews() {
        val typeid = findViewById<EditText>(R.id.login_email)
        val typepass = findViewById<EditText>(R.id.login_password)
        val typesignup = findViewById<TextView>(R.id.signUpRedirectText)
        val button = findViewById<Button>(R.id.login_button)
        val fbbutton = findViewById<Button>(R.id.login_button_facebook)

        typesignup.setOnClickListener {
            startActivity(Intent(this, SignUpPage::class.java))
        }

        fbbutton.setOnClickListener {
            loginManager.logInWithReadPermissions(this, listOf("public_profile", "email"))
            loginManager.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
                override fun onCancel() {
                    Toast.makeText(applicationContext, "Facebook Login Cancelled", Toast.LENGTH_SHORT).show()
                }

                override fun onError(error: FacebookException) {
                    Toast.makeText(applicationContext, "Facebook Login Error Occurred...", Toast.LENGTH_SHORT).show()
                    Log.d("onError", "error : ${error.message}")
                }

                override fun onSuccess(result: LoginResult) {
                    val graphRequest = GraphRequest.newMeRequest(result.accessToken) { f_object, response ->
                        val gson = Gson()
                        val facebookUser = gson.fromJson(f_object.toString(), FacebookUser::class.java)
                        val facebookInfo = FacebookUser(
                            id = facebookUser.id ?: "",
                            name = facebookUser.name ?: ""
                        )

                        // Check if the user exists in the internal list
                        val matchingUser = infoUser.find { it.id == facebookInfo.id }
                        if (matchingUser != null) {
                            val intent = Intent(this@MainActivity, SecondActivity::class.java).apply {
                                putExtra(EXT_ID, matchingUser.info?.name)
                            }
                            startActivity(intent)
                            Toast.makeText(applicationContext, "Login Successful", Toast.LENGTH_SHORT).show()
                        } else {
                            // Add new Facebook user to the user list and save to internal storage
                            if (addNewUser(facebookInfo.id, "")) {
                                val intent = Intent(this@MainActivity, SecondActivity::class.java).apply {
                                    putExtra(EXT_ID, facebookInfo.name)
                                }
                                startActivity(intent)
                                Toast.makeText(applicationContext, "Login Successful", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(applicationContext, "Failed to save new Facebook user", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    val parameters = Bundle()
                    parameters.putString("fields", "id,name,email")
                    graphRequest.parameters = parameters
                    graphRequest.executeAsync()
                }
            })
        }

        button.setOnClickListener {
            val user = typeid.text.toString()
            val pass = typepass.text.toString()

            val matchingUser = infoUser.find { it.id == user && it.passwd == pass }
            if (matchingUser != null) {
                val userInfo = matchingUser.info

                if (userInfo != null) {
                    Toast.makeText(applicationContext, "Login Successful", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, SecondActivity::class.java).apply {
                        putExtra(EXT_ID, userInfo.name)
                    }

                    startActivity(intent)
                }

            } else {
                Toast.makeText(applicationContext, "Login Unsuccessful", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun addNewUser(userid: String?, password: String?): Boolean {
        return try {
            val file = File(filesDir, USER_INFO_FILE)
            val usersArray: JSONArray

            if (!file.exists()) {
                // If the file doesn't exist, create a new JSON array and save it
                usersArray = JSONArray()
                file.writeText(usersArray.toString())
            } else {
                // Read the existing JSON array from the file
                val content = file.readText()
                usersArray = JSONArray(content)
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
                    put("name", "")
                    put("age", 0)
                    put("gender", "")
                })
                put("ordered", JSONArray())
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

    private fun loadUserInfoFromInternalStorage(): Boolean {
        try {
            val userInfoFile = File(filesDir, USER_INFO_FILE)

            // Check if the file exists in internal storage
            if (!userInfoFile.exists()) {
                // File does not exist in internal storage, so read from raw resource and save to internal storage
                val inputStream = resources.openRawResource(R.raw.user_info)
                inputStream.use { input ->
                    userInfoFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }

            // Read JSON data from internal storage
            val text = userInfoFile.readText()
            val typeToken = object : TypeToken<List<DataModel>>() {}.type
            infoUser = Gson().fromJson(text, typeToken)

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }
}

// Data class for Facebook User
data class FacebookUser(
    val id: String?,
    val name: String?
)