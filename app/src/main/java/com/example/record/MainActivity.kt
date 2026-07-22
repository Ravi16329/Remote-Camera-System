package com.example.record

import com.google.firebase.firestore.ListenerRegistration

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.media.MediaPlayer
import android.content.Intent
import com.google.firebase.firestore.FirebaseFirestore


class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var btnSwitch: Button

    private lateinit var cameraExecutor: ExecutorService

    private var lensFacing = CameraSelector.LENS_FACING_BACK

    private val REQUEST_CAMERA_PERMISSION = 100

    private lateinit var btnRecord: Button

    private var recorder: MediaRecorder? = null

    private var isRecording = false

    private lateinit var currentFile: String
    private var mediaPlayer: MediaPlayer? = null
    private val db = FirebaseFirestore.getInstance()
    private var commandListener: ListenerRegistration? = null

    companion object {
        private const val REQUEST_RECORD_AUDIO_PERMISSION = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        listenForCommands()
        createDeviceDocument()

        previewView = findViewById(R.id.previewView)
        btnSwitch = findViewById(R.id.btnSwitch)
        btnRecord = findViewById(R.id.btnRecord)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        val btnShow = findViewById<Button>(R.id.btnShow)

        cameraExecutor = Executors.newSingleThreadExecutor()

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            startCamera()

        } else {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                ),
                REQUEST_CAMERA_PERMISSION
            )

        }

        btnSwitch.setOnClickListener {

            lensFacing =
                if (lensFacing == CameraSelector.LENS_FACING_BACK)
                    CameraSelector.LENS_FACING_FRONT
                else
                    CameraSelector.LENS_FACING_BACK

            startCamera()

        }

        btnShow.setOnClickListener {

            val intent = Intent(this, RecordingsActivity::class.java)
            startActivity(intent)

        }

        btnRecord.setOnClickListener {

            if (!isRecording) {

                startRecording()

                btnRecord.text = "Stop Recording"

            } else {

                stopRecording()

                btnRecord.text = "Start Recording"

            }

        }

        btnPlay.setOnClickListener {

            if (::currentFile.isInitialized) {
                playLastRecording()
            } else {
                Toast.makeText(this, "No recording available", Toast.LENGTH_SHORT).show()
            }

        }

        val data = hashMapOf(
            "command" to "HELLO_FIREBASE"
        )

        db.collection("remote_control")
            .document("device1")
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Firebase Connected!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Firebase Error", Toast.LENGTH_SHORT).show()
            }

    }

    private fun startCamera() {

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()

            preview.surfaceProvider = previewView.surfaceProvider

            val cameraSelector =
                CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

            try {

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview
                )

            } catch (e: Exception) {

                Toast.makeText(
                    this,
                    "Camera Error",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun listenForCommands() {

        commandListener = db.collection("remote_control")
            .document("device1")
            .addSnapshotListener { snapshot, error ->

                if (error != null) return@addSnapshotListener
                if (snapshot == null || !snapshot.exists()) return@addSnapshotListener

                val command = snapshot.getString("command") ?: "NONE"

                when (command) {

                    "START_RECORDING" -> {

                        if (!isRecording) {

                            startRecording()

                            btnRecord.text = "Stop Recording"

                            Toast.makeText(this, "Remote Start", Toast.LENGTH_SHORT).show()

                        }

                    }

                    "STOP_RECORDING" -> {

                        if (isRecording) {

                            stopRecording()

                            btnRecord.text = "Start Recording"

                            Toast.makeText(this, "Remote Stop", Toast.LENGTH_SHORT).show()

                        }

                    }

                    "FRONT_CAMERA" -> {

                        lensFacing = CameraSelector.LENS_FACING_FRONT

                        startCamera()

                    }

                    "BACK_CAMERA" -> {

                        lensFacing = CameraSelector.LENS_FACING_BACK

                        startCamera()

                    }

                }

            }

    }

    private fun startRecording() {

        val folder = getExternalFilesDir(Environment.DIRECTORY_MUSIC)

        if (!folder!!.exists())
            folder.mkdirs()

        val time = SimpleDateFormat(
            "yyyyMMdd_HHmmss",
            Locale.getDefault()
        ).format(Date())

        currentFile = File(
            folder,
            "Recording_$time.mp4"
        ).absolutePath

        recorder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                MediaRecorder(this)
            else
                @Suppress("DEPRECATION")
                MediaRecorder()

        recorder?.apply {

            setAudioSource(MediaRecorder.AudioSource.MIC)

            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)

            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)

            setOutputFile(currentFile)

            prepare()

            start()

        }

        isRecording = true

        Toast.makeText(
            this,
            "Recording Started",
            Toast.LENGTH_SHORT
        ).show()

    }

    private fun stopRecording() {

        try {

            recorder?.stop()

            recorder?.release()

            recorder = null

            isRecording = false

            Toast.makeText(
                this,
                "Recording Saved",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {

            e.printStackTrace()

        }

    }

    private fun playLastRecording() {

        try {

            mediaPlayer?.release()

            mediaPlayer = MediaPlayer().apply {

                setDataSource(currentFile)

                prepare()

                start()

            }

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Unable to play recording",
                Toast.LENGTH_SHORT
            ).show()

            e.printStackTrace()
        }

    }

    private fun createDeviceDocument() {

        val data = hashMapOf(
            "command" to "NONE"
        )

        db.collection("remote_control")
            .document("device1")
            .set(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Device registered", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Firebase Error", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CAMERA_PERMISSION) {

            if (grantResults.isNotEmpty()
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                startCamera()

            } else {

                Toast.makeText(
                    this,
                    "Camera Permission Denied",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }
    }
    override fun onDestroy() {
        commandListener?.remove()
        super.onDestroy()

        recorder?.release()
        mediaPlayer?.release()
        cameraExecutor.shutdown()
    }
}