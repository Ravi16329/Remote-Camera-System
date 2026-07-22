package com.example.record

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class ControllerActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_controller)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val btnFront = findViewById<Button>(R.id.btnFront)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnStart.setOnClickListener {
            sendCommand("START_RECORDING")
        }

        btnStop.setOnClickListener {
            sendCommand("STOP_RECORDING")
        }

        btnFront.setOnClickListener {
            sendCommand("FRONT_CAMERA")
        }

        btnBack.setOnClickListener {
            sendCommand("BACK_CAMERA")
        }
    }

    private fun sendCommand(command: String) {

        db.collection("remote_control")
            .document("device1")
            .update("command", command)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Command Sent",
                    Toast.LENGTH_SHORT
                ).show()

            }

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Firebase Error",
                    Toast.LENGTH_SHORT
                ).show()

            }
    }
}