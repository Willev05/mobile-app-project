package com.example.mobileappproject

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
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
    private var mediaURI: Uri? = null
    private lateinit var postDAO: PostDAO

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            mediaURI = uri
            ivImage.setImageURI(uri)
            ivImage.visibility = View.VISIBLE
        }
        else {
            ivImage.visibility = View.INVISIBLE
            mediaURI = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_post)
        postDAO = PostDAO(this)

        etCaption = findViewById(R.id.etCaption)
        btnUpload = findViewById(R.id.btnUpload)
        btnPost = findViewById(R.id.btnPost)
        btnBack = findViewById(R.id.btnBack)
        ivImage = findViewById(R.id.ivImage)

        val username = intent.getStringExtra(EXTRA_USERNAME)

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

            if (mediaURI == null) {
                postDAO.insert(FeedPost(
                    authorUsername = username ?: "MissingUsername",
                    caption = etCaption.text.toString(), //Will be not null since it is required on the other side.
                    mediaURL = "",
                    mediaType = "None"
                ), {isComplete ->
                    if (isComplete) {
                        Toast.makeText(this, "Post Saved!", Toast.LENGTH_SHORT).show()
                    }
                    else {
                        Toast.makeText(this, "Post was not saved.", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            else {
                postDAO.insert(FeedPost(
                    authorUsername = username ?: "MissingUsername",
                    caption = etCaption.text.toString(), //Will be not null since it is required on the other side.
                    mediaURL = "",
                    mediaType = "Image"
                ), mediaURI!!, { isComplete ->
                    if (isComplete) {
                        Toast.makeText(this, "Post Saved!", Toast.LENGTH_SHORT).show()
                    }
                    else {
                        Toast.makeText(this, "Post was not saved.", Toast.LENGTH_SHORT).show()
                    }
                })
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

    companion object {
        const val EXTRA_USERNAME = "EXTRA_USERNAME"
    }
}