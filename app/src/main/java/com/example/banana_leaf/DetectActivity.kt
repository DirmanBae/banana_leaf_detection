package com.example.banana_leaf

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class DetectActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var tvResult: TextView
    private lateinit var tfLiteHelper: TFLiteHelper

    private lateinit var photoUri: Uri
    private lateinit var currentPhotoPath: String

    // ================= PERMISSION =================
    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(
                    this,
                    "Izin kamera ditolak",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // ================= GALLERY =================
    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                val bitmap =
                    MediaStore.Images.Media.getBitmap(
                        contentResolver,
                        it
                    )
                imageView.setImageBitmap(bitmap)
                processImage(bitmap)
            }
        }

    // ================= CAMERA =================
    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success) {
                val bitmap =
                    BitmapFactory.decodeFile(currentPhotoPath)

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    processImage(bitmap)
                } else {
                    Toast.makeText(
                        this,
                        "Gagal memuat gambar kamera",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    // ================= ON CREATE =================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detect)

        imageView = findViewById(R.id.imgPreview)
        tvResult = findViewById(R.id.tvResult)

        val btnCamera = findViewById<Button>(R.id.btnCamera)
        val btnGallery = findViewById<Button>(R.id.btnGallery)

        tfLiteHelper = TFLiteHelper(this)

        btnCamera.setOnClickListener {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                openCamera()
            } else {
                cameraPermissionLauncher.launch(
                    Manifest.permission.CAMERA
                )
            }
        }

        btnGallery.setOnClickListener {
            openGallery()
        }
    }

    // ================= OPEN =================
    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun openCamera() {
        try {
            val photoFile = createImageFile()

            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                photoFile
            )

            cameraLauncher.launch(photoUri)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Error membuka kamera",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createImageFile(): File {
        val timeStamp =
            SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
            ).format(Date())

        val storageDir =
            getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        val file = File.createTempFile(
            "IMG_$timeStamp",
            ".jpg",
            storageDir
        )

        currentPhotoPath = file.absolutePath
        return file
    }

    // ================= TFLITE =================
    private fun processImage(bitmap: Bitmap) {
        try {
            val result = tfLiteHelper.classify(bitmap)

            val labels = arrayOf(
                "Healthy",
                "Cordana",
                "Pestalotiopsis",
                "Sigatoka"
            )

            tvResult.text =
                "Hasil: ${labels[result.first]}\n" +
                        "Akurasi: ${(result.second * 100).toInt()}%"

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Gagal memproses gambar",
                Toast.LENGTH_LONG
            ).show()
        }
    }

}
