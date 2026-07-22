package com.example.record

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val btnCamera = findViewById<Button>(R.id.btnCamera)
        val btnController = findViewById<Button>(R.id.btnController)

        // Open Camera Device Screen
        btnCamera.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Open Controller Screen
        btnController.setOnClickListener {
            startActivity(Intent(this, ControllerActivity::class.java))
        }
    }
}