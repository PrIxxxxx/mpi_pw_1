package com.example.md

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.media.MediaRecorder
import java.io.File

import android.widget.Toast
import android.widget.Button
import com.google.firebase.analytics.FirebaseAnalytics

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.os.Build


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent





class AudioActivity : AppCompatActivity() {

    private lateinit var adapter: AudioAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_audio)

        analytics = Firebase.analytics


//test
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, "test_id")
        bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "image")
        analytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle)


        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 0)
        }


        recyclerView = findViewById(R.id.recyclerAudio)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AudioAdapter(emptyList())
        recyclerView.adapter = adapter

        loadAudioFiles() // Initial load



        val toolbar = findViewById<Toolbar>(R.id.audioToolbar3)
        setSupportActionBar(toolbar)

        val btnMenu = findViewById<ImageButton>(R.id.btnMenu3)
        btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.audio_menu, popup.menu)
            popup.show()

            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {

                    R.id.action_image3 -> {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)

                        analytics.logEvent("go_photo") {
                            param("item_name", "show_images")
                        }

                        true
                    }
                    R.id.action_delete3-> {
                        deleteAllRecordings()

                        analytics.logEvent("delete_them_all") {
                            param("item_name", "delete")
                        }

                        true
                    }
                    else -> false
                }


            }
        }





        val btnRecord = findViewById<Button>(R.id.btnRecord)
        var isRecording = false

        btnRecord.setOnClickListener {
            if (!isRecording) {

                analytics.logEvent("recorder") {
                    param("item_name", "recording")
                }

                startRecording()

                btnRecord.text = "Stop"
                isRecording = true
                Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show()
            } else {

                stopRecording()

                analytics.logEvent("stop_recorder") {
                    param("item_name", "stop recording")
                }

                btnRecord.text = "Record"
                isRecording = false
                Toast.makeText(this, "Recording saved", Toast.LENGTH_SHORT).show()
                loadAudioFiles() // Refresh the list
            }
        }




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }







    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null

    private fun startRecording() {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, "MyPrivateAudio").apply { mkdirs() }
        }

        audioFile = File(mediaDir, "Record_${System.currentTimeMillis()}.mp3")

        mediaRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(audioFile?.absolutePath)
            prepare()
            start()
        }
    }

    private fun stopRecording() {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
    }


    private fun deleteAllRecordings() {
        // We use the exact same path logic as loadAudioFiles
        val mediaDir = File(externalMediaDirs.firstOrNull(), "MyPrivateAudio")

        if (mediaDir.exists()) {
            val files = mediaDir.listFiles()
            if (files != null && files.isNotEmpty()) {
                files.forEach { file ->
                    if (file.isFile) {
                        file.delete()
                    }
                }
                // This tells the Adapter the files are gone
                loadAudioFiles()
                Toast.makeText(this, "All recordings deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Folder is already empty", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "No folder found", Toast.LENGTH_SHORT).show()
        }
    }
    private fun loadAudioFiles() {
        val mediaDir = File(externalMediaDirs.firstOrNull(), "MyPrivateAudio")
        val audioFiles = if (mediaDir.exists()) {
            mediaDir.listFiles()?.filter { it.isFile }?.toList() ?: emptyList()
        } else {
            emptyList()
        }
        adapter.updateList(audioFiles)
    }


    }

class AudioAdapter(private var files: List<File>) : RecyclerView.Adapter<AudioAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvAudioName)
        val tvDate: TextView = view.findViewById(R.id.tvAudioDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_audio, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = files[position]
        holder.tvName.text = file.name

        val date = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(file.lastModified()))
        holder.tvDate.text = date
    }

    override fun getItemCount() = files.size

    fun updateList(newFiles: List<File>) {
        files = newFiles
        notifyDataSetChanged()
    }
}

