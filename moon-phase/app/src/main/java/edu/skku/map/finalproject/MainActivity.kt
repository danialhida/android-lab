package edu.skku.map.finalproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginResult
import com.facebook.login.widget.LoginButton
import java.io.File

class MainActivity : AppCompatActivity() {

    companion object {
        const val USER_FILE = "users.json"
    }

    private val callbackManager = CallbackManager.Factory.create()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.page_login)

        val id = findViewById<EditText>(R.id.login_email)
        val password = findViewById<EditText>(R.id.login_password)

        findViewById<TextView>(R.id.signUpRedirectText).setOnClickListener {
            startActivity(Intent(this, SignUpPage::class.java))
        }
        findViewById<Button>(R.id.login_button).setOnClickListener {
            // read the file each time, so an account made on the sign up page works at once
            if (users().login(id.text.toString().trim(), password.text.toString()) != null) {
                password.text.clear()
                openMoonPage()
            } else {
                toast("Wrong ID or password")
            }
        }
        setUpFacebook(findViewById(R.id.login_button_facebook))
    }

    private fun setUpFacebook(button: LoginButton) {
        if (getString(R.string.facebook_app_id) == "0") {
            button.visibility = View.GONE // no Facebook keys in local.properties
            return
        }
        button.setPermissions("public_profile")
        button.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
            override fun onCancel() = toast("Facebook login cancelled")

            override fun onError(error: FacebookException) {
                Log.w("MainActivity", "Facebook login failed", error)
                toast("Facebook login failed")
            }

            override fun onSuccess(result: LoginResult) {
                val request = GraphRequest.newMeRequest(result.accessToken) { profile, _ ->
                    val facebookId = profile?.optString("id").orEmpty()
                    if (facebookId.isEmpty()) {
                        toast("Facebook login failed")
                    } else {
                        // the prefix keeps Facebook accounts apart from IDs typed on the sign up page
                        users().add("facebook:$facebookId", null, UserInfo(profile?.optString("name").orEmpty()))
                        openMoonPage()
                    }
                }
                request.parameters = Bundle().apply { putString("fields", "id,name") }
                request.executeAsync()
            }
        })
    }

    private fun users() = UserStore(File(filesDir, USER_FILE))

    private fun openMoonPage() = startActivity(Intent(this, SecondActivity::class.java))

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    @Deprecated("The Facebook SDK still needs this callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }
}
