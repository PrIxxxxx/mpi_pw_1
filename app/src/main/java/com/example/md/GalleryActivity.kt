package com.example.md

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import androidx.appcompat.widget.Toolbar
import android.widget.ImageButton
import androidx.appcompat.widget.PopupMenu
import android.content.Intent
import android.view.View


import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import android.widget.Toast
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent


import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent

class GalleryActivity : AppCompatActivity() {
    private lateinit var analytics: FirebaseAnalytics
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gallery)




// 1. Get the folder where you saved the photos in MainActivity
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, "MyPrivatePhotos")
        }
        // 2. Filter for actual files
        val photoFiles = mediaDir?.listFiles()?.filter { it.isFile }?.toList() ?: emptyList()

        // 3. Setup the Grid (3 photos wide)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewGallery)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = ImageAdapter(photoFiles)






        val toolbar = findViewById<Toolbar>(R.id.toolbar2)
        setSupportActionBar(toolbar)

        // Support for the popup menu on the button we put inside the toolbar
        val btnMenu = findViewById<ImageButton>(R.id.galleryToolbar)
        btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.image_menu, popup.menu)
            popup.show()

            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_show_images2 -> {
                        // This 'Intent' tells Android to open the GalleryActivity
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        true
                    }
                    R.id.action_audio2 -> {
                        val intent = Intent(this, AudioActivity::class.java)
                        startActivity(intent)
                        analytics.logEvent("go_audio") {
                            param("item_name", "audio")
                        }
                        true
                    }
                    R.id.action_delete2 -> {
                        deleteAllPhotos()
                        analytics.logEvent("delete_them_all") {
                            param("item_name", "delete")
                        }
                        true
                    }
                    else -> false
                }


            }
        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets


        }
    }

    private fun deleteAllPhotos() {
        val mediaDir = File(externalMediaDirs.firstOrNull(), "MyPrivatePhotos")

        if (mediaDir.exists()) {
            val files = mediaDir.listFiles()
            if (files != null && files.isNotEmpty()) {
                files.forEach { it.delete() }

                finish()
                startActivity(intent)

                Toast.makeText(this, "All photos deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "No photos to delete", Toast.LENGTH_SHORT).show()
            }
        }
    }

}

class ImageAdapter(private val files: List<File>) :
    RecyclerView.Adapter<ImageAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.ivPhoto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_photo, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = files[position]
        holder.imageView.setImageURI(Uri.fromFile(file))
    }

    override fun getItemCount(): Int = files.size
}