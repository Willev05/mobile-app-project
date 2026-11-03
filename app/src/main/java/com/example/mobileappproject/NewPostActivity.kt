package com.example.mobileappproject

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.FileOutputStream

class NewPostActivity : AppCompatActivity() {
    private lateinit var etCaption: EditText
    private lateinit var btnUpload: ImageButton
    private lateinit var ivImage: ImageView
    private lateinit var btnPost: Button
    private lateinit var btnBack: Button
    private var mediaURL: String? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaURL = saveImageToInternalStorage(uri)
            ivImage.setImageURI(uri)
            ivImage.visibility = View.VISIBLE
        }
        else {
            ivImage.visibility = View.VISIBLE
            mediaURL = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_post)

        etCaption = findViewById(R.id.etCaption)
        btnUpload = findViewById(R.id.btnUpload)
        btnPost = findViewById(R.id.btnPost)
        btnBack = findViewById(R.id.btnBack)
        ivImage = findViewById(R.id.ivImage)

        btnBack.setOnClickListener {
            finish()
        }

        btnPost.setOnClickListener {
            if (etCaption.text.toString().isBlank()) {
                etCaption.error = "Please enter a caption before posting."
                etCaption.requestFocus()
                return@setOnClickListener
            }

            val resultIntent = Intent()
            resultIntent.putExtra(EXTRA_CAPTION, etCaption.text.toString())
            if (mediaURL != null){
                resultIntent.putExtra(EXTRA_MEDIAURL, mediaURL)
            }

            setResult(RESULT_OK, resultIntent)
            finish()
        }

        btnUpload.setOnClickListener {
            pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null

            val fileName = "post_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)

            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)

            inputStream.close()
            outputStream.close()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        const val EXTRA_CAPTION = "caption"
        const val EXTRA_MEDIAURL = "mediaURL"
    }
}