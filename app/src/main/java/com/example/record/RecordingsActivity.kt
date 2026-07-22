package com.example.record

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Environment
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RecordingsActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recordings)

        listView = findViewById(R.id.listView)

        val folder = getExternalFilesDir(Environment.DIRECTORY_MUSIC)

        val files = folder?.listFiles()?.sortedByDescending { it.lastModified() }

        if (files == null || files.isEmpty()) {
            Toast.makeText(this, "No recordings found", Toast.LENGTH_SHORT).show()
            return
        }

        val names = files.map { it.name }

        listView.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            names
        )

        listView.setOnItemClickListener { _, _, position, _ ->

            mediaPlayer?.release()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(files[position].absolutePath)
                prepare()
                start()
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}