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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import android.content.ActivityNotFoundException
import android.os.PersistableBundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.savedstate.serialization.saved

class NewPostActivity : AppCompatActivity() {
    private lateinit var etCaption: EditText
    private lateinit var btnUpload: ImageButton
    private lateinit var ivImage: ImageView
    private lateinit var btnPost: Button
    private lateinit var btnBack: Button
    private lateinit var spinLocation: Spinner
    private var mediaURI: Uri? = null
    private var postDAO = PostDAO()
    private val locationDAO = LocationDAO()
    private var username: String? = null
    private var uploadDialog: AlertDialog? = null

    // The new preview controls from our XML.
    private lateinit var previewContainer: View
    private lateinit var btnPreviewVideo: Button
    private lateinit var btnRemoveMedia: Button

    // Describes the selected attachment.
    private var mediaType = "None"

    // Where the camera will save its captured photo/video.
    private var cameraURI: Uri? = null

    //The saved locations from Firebase.
    private lateinit var cachedLocations: List<Location>

    // Receives an existing photo or video chosen from the phone.
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        // Cancelling leaves the previous selection unchanged.
        if (uri != null) {
            val fileType = contentResolver.getType(uri)

            if (fileType?.startsWith("video/") == true) {
                showMedia(uri, "Video")
            } else if (fileType?.startsWith("image/") == true) {
                showMedia(uri, "Image")
            }
        }
    }

    // Receives the result after taking a photo.
    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->

        if (success) {
            cameraURI?.let { uri ->
                showMedia(uri, "Image")
            }
        }

        cameraURI = null
    }

    // Receives the result after recording a video.
    private val recordVideoLauncher = registerForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { success ->

        if (success) {
            cameraURI?.let { uri ->
                showMedia(uri, "Video")
            }
        }

        cameraURI = null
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
        spinLocation = findViewById(R.id.spinLocation)

        // Connect Kotlin variables to the views added in XML.
        previewContainer = findViewById(R.id.previewContainer)
        btnPreviewVideo = findViewById(R.id.btnPreviewVideo)
        btnRemoveMedia = findViewById(R.id.btnRemoveMedia)

        //Get the instance data, from either intent or saved instance.
        username = intent.getStringExtra(EXTRA_USERNAME)

        //Check the saved instance.
        val savedUsername = savedInstanceState?.getString(CURRENT_USERNAME)
        if (savedUsername != null) {
            username = savedUsername
        }
        val savedSpinnerSelection = savedInstanceState?.getInt(SPINNER_SELECTION) //Will have to be handled whenever spinner is populated.
        val savedMediaType = savedInstanceState?.getString(MEDIA_TYPE)
        if (savedMediaType != null) {
            mediaType = savedMediaType
        }
        val savedMediaURI = savedInstanceState?.getString(MEDIA_URI)
        if (!savedMediaURI.isNullOrBlank()) {
            Log.d("New Post", "Triggered with URI of: $savedMediaURI")
            mediaURI = savedMediaURI.toUri()
            showMedia(mediaURI!!, savedMediaType!!)
        }

        //Fill the spinner with data from Firestore.
        locationDAO.getLocations { locations ->
            cachedLocations = locations
            val locationNames = mutableListOf<String>()
            //Add a no location option if no location is wanted.
            locationNames.add("No Location")
            locationNames.addAll(locations.map{it.name})

            //Prepare the adapter and add it to the spinner.
            val adapter = ArrayAdapter(
                this,
                R.layout.item_spinner,
                locationNames
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinLocation.adapter = adapter

            //If there was a saved location, then set it again here.
            if (savedSpinnerSelection != null) {
                spinLocation.setSelection(savedSpinnerSelection)
            }
        }

        // Open our separate player to preview the selected video.
        btnPreviewVideo.setOnClickListener {
            mediaURI?.let { uri ->
                VideoPlayerActivity.open(this, uri.toString())
            }
        }

        // Clear the attachment while preserving the caption.
        btnRemoveMedia.setOnClickListener {
            mediaURI = null
            mediaType = "None"

            ivImage.setImageDrawable(null)
            previewContainer.visibility = View.GONE
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnPost.setOnClickListener {

            val caption = etCaption.text.toString().trim()

            // Keep the existing requirement for a caption.
            if (caption.isBlank()) {
                etCaption.error = "Please enter a caption before posting."
                etCaption.requestFocus()
                return@setOnClickListener
            }

            if (username.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    "Username missing. Please log in again.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            //Get the location spinner index. This will be used to either add the location, or set to null.
            val spinnerIndex = spinLocation.selectedItemPosition

            // Build the post information.
            // The DAO supplies the online media URL after uploading.
            val post = FeedPost(
                authorUsername = username!!,
                caption = caption,
                mediaType = mediaType,
                locationName = if (spinnerIndex == 0) null else cachedLocations[spinnerIndex - 1].name,
                latitude = if (spinnerIndex == 0) null else cachedLocations[spinnerIndex - 1].latitude,
                longitude = if (spinnerIndex == 0) null else cachedLocations[spinnerIndex - 1].longitude
            )

            // Prevent repeated submissions while Firebase is working.
            setUploading(true)

            // This callback runs when the DAO finishes saving.
            // All three submission methods use the same callback.
            val onComplete: (Boolean) -> Unit = { saved ->

                setUploading(false)

                if (saved) {
                    // Return to the feed only after saving succeeds.
                    setResult(RESULT_OK, Intent())
                    finish()
                } else {
                    // Keep the draft open so the user can try again.
                    Toast.makeText(
                        this,
                        "Post was not saved. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val uri = mediaURI

            // Choose the appropriate existing DAO method.
            when {
                uri == null -> {
                    // Caption-only post.
                    postDAO.insert(post, onComplete)
                }

                mediaType == "Video" -> {
                    // Video attachment.
                    postDAO.insertWithVideo(post, uri, onComplete)
                }

                else -> {
                    // Photo attachment.
                    postDAO.insert(post, uri, onComplete)
                }
            }
        }

        btnUpload.setOnClickListener {
            val options = arrayOf(
                "Choose photo or video",
                "Take photo",
                "Record video"
            )

            //Prepare an alert dialog to let the user select their medias to attach.
            uploadDialog = AlertDialog.Builder(this)
                .setTitle("Add an attachment")
                .setItems(options) { _, choice ->

                    when (choice) {
                        0 -> {
                            // Allow both photos and videos in the picker.
                            pickImageLauncher.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                )
                            )
                        }

                        1 -> openCamera(video = false)
                        2 -> openCamera(video = true)
                    }
                }
                .show()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    //Save all transiant data, not including edit text since they are handled automatically by android.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SPINNER_SELECTION, spinLocation.selectedItemPosition)
        outState.putString(MEDIA_URI, mediaURI?.toString() ?: "")
        outState.putString(MEDIA_TYPE, mediaType)
        outState.putString(CURRENT_USERNAME, username)
    }

    //On destroy, we need to dismiss the Alert window to not cause any leaks.
    override fun onDestroy() {
        super.onDestroy()
        uploadDialog?.dismiss()
    }

    // Remember the selected file and update its preview.
    private fun showMedia(uri: Uri, type: String) {
        mediaURI = uri
        mediaType = type

        previewContainer.visibility = View.VISIBLE
        btnRemoveMedia.visibility = View.VISIBLE

        if (type == "Image") {
            // Display photos using the same approach as the original app.
            ivImage.visibility = View.VISIBLE
            ivImage.setImageURI(uri)

            btnPreviewVideo.visibility = View.GONE
        } else {
            // Videos use a Preview video button instead of a thumbnail.
            ivImage.setImageDrawable(null)
            ivImage.visibility = View.GONE

            btnPreviewVideo.visibility = View.VISIBLE
        }
    }

    // Create a destination file, then ask the camera app to fill it.
    private fun openCamera(video: Boolean) {
        try {
            // This folder matches the path in file_paths.xml.
            val folder = File(cacheDir, "post_media")
            folder.mkdirs()

            val file = File.createTempFile(
                "capture_",
                if (video) ".mp4" else ".jpg",
                folder
            )

            // Convert the file into a URI the camera can write to.
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                file
            )

            cameraURI = uri

            if (video) {
                recordVideoLauncher.launch(uri)
            } else {
                takePhotoLauncher.launch(uri)
            }
        } catch (_: ActivityNotFoundException) {
            cameraURI = null

            Toast.makeText(
                this,
                "No camera app is available.",
                Toast.LENGTH_SHORT
            ).show()
        } catch (_: Exception) {
            cameraURI = null

            Toast.makeText(
                this,
                "Could not open the camera.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Temporarily disable editing while a post is being saved.
    private fun setUploading(uploading: Boolean) {
        btnPost.isEnabled = !uploading
        btnUpload.isEnabled = !uploading
        btnRemoveMedia.isEnabled = !uploading
        btnPreviewVideo.isEnabled = !uploading
        btnBack.isEnabled = !uploading
        etCaption.isEnabled = !uploading

        btnPost.text = if (uploading) "Posting..." else "Post"
    }

    companion object {
        const val EXTRA_USERNAME = "username"
        const val SPINNER_SELECTION = "spinner_index"
        const val MEDIA_URI = "media_uri"
        const val MEDIA_TYPE = "media_type"
        const val CURRENT_USERNAME = "current_username"
    }
}