package com.example.md

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import android.widget.ImageButton
import androidx.appcompat.widget.PopupMenu
import android.content.Intent
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import android.widget.Toast
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
//import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import android.widget.Button
import com.google.firebase.analytics.FirebaseAnalytics


class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            Log.e("Camera", "Permission ")
        }
    }

    private var imageCapture: ImageCapture? = null

    private lateinit var analytics: FirebaseAnalytics

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        Firebase.analytics.setAnalyticsCollectionEnabled(true)

        Firebase.analytics.logEvent("manual_test_event", null)


        analytics = Firebase.analytics

        val btnCapture = findViewById<Button>(R.id.btnNavigate)
        btnCapture.setOnClickListener {
            takePhoto()
        }



        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.camera_menu, popup.menu)
            popup.show()

            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_show_images -> {
                        val intent = Intent(this, GalleryActivity::class.java)
                        startActivity(intent)

                        analytics.logEvent("go_photo") {
                            param("item_name", "show_images")
                        }

                        true
                    }
                    R.id.action_audio -> {
                        val intent = Intent(this, AudioActivity::class.java)
                        startActivity(intent)

                        analytics.logEvent("go_audio") {
                            param("item_name", "audio")
                        }

                        true
                    }
                    R.id.action_delete -> {
                        true
                    }
                    else -> false
                }


            }
        }







        previewView = findViewById(R.id.previewView)

        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
            == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            // Request the permission
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val extensionsManagerFuture = ExtensionsManager.getInstanceAsync(this, cameraProvider)

            extensionsManagerFuture.addListener({
                val extensionsManager = extensionsManagerFuture.get()
                val baseSelector = CameraSelector.DEFAULT_BACK_CAMERA

                val isNightSupported = extensionsManager.isExtensionAvailable(baseSelector, ExtensionMode.NIGHT)

                val finalSelector = if (isNightSupported) {
                    Log.d("CameraX", "N mode is working")
                    extensionsManager.getExtensionEnabledCameraSelector(baseSelector, ExtensionMode.NIGHT)
                } else {
                    Log.d("CameraX", "N mode is the problem")
                    baseSelector
                }

                try {
                    cameraProvider.unbindAll()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    imageCapture = ImageCapture.Builder().build()

                    cameraProvider.bindToLifecycle(
                        this,
                        finalSelector,
                        preview,
                        imageCapture
                    )
                } catch (e: Exception) {
                }
            }, ContextCompat.getMainExecutor(this))
        }, ContextCompat.getMainExecutor(this))
    }



    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, "MyPrivatePhotos").apply { mkdirs() }
        }

        val outputDirectory = if (mediaDir != null && mediaDir.exists()) mediaDir else filesDir

        val photoFile = File(
            outputDirectory,
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US).format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions, ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CameraApp", "Capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val msg = "Saved"

                    analytics.logEvent("photo_captured_successfully") {
                        param("file_path", photoFile.absolutePath)
                    }

                    Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }


}
