package edu.skku.map.pa2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity2 : AppCompatActivity() {

    companion object{
        const val EXT_ID = "extra_key_user"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)
        val user = intent.getStringExtra(MainActivity.EXT_ID)

        val text1 = findViewById<TextView>(R.id.textView1)
        text1.setText("User ID: $user")
        var img1 = findViewById<ImageView>(R.id.imageView)
        img1.setImageResource(R.drawable.food)

        val btn = findViewById<Button>(R.id.button)

        val inputStream = applicationContext.assets.open("user_info.json")
        val text = inputStream.readBytes().toString(Charsets.UTF_8)
        val typeToken = object : TypeToken<List<DataModel>>() {}.type
        val InfoUser = Gson().fromJson<List<DataModel>>(text, typeToken)
        val matchingUser = InfoUser.find { it.id == user}

        if (matchingUser != null) {

        } else {

        }





        btn.setOnClickListener {
//
  //          val intent = Intent(this, MainActivity3::class.java).apply {
    //            putExtra(EXT_NAME, name)
       //         putExtra(EXT_SID, age)
         //   }
           // startActivity(intent)
        }

    }
}