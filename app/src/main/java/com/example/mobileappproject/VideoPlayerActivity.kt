package com.example.mobileappproject

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class VideoPlayerActivity : AppCompatActivity() {

    // The VideoView from activity_video_player.xml.
    // It displays and plays the video.
    private lateinit var videoView: VideoView

    // Remember the playback position in milliseconds.
    private var playbackPosition = 0

    // New videos start playing automatically when this screen opens.
    // When restoring the screen, this can instead be false.
    private var shouldPlay = true

    // Tracks whether onPause() has already paused the video.
    // This helps us save the playback state correctly.
    private var isPaused = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load the layout created in the previous step.
        setContentView(R.layout.activity_video_player)

        // Connect the Kotlin variable to the layout's VideoView.
        videoView = findViewById(R.id.videoView)

        // Close this player and return to the previous screen.
        findViewById<Button>(R.id.btnCloseVideo).setOnClickListener {
            finish()
        }

        // The screen that opened this activity supplies the video address.
        // It can be a local file URI or a Firebase download URL.
        val url = intent.getStringExtra(EXTRA_VIDEO_URL)

        // A video address is required. Close if none was supplied.
        if (url.isNullOrBlank()) {
            finish()
            return
        }

        // Restore playback information if Android recreated the screen,
        // for example after the phone rotated.
        // On a fresh launch, start at position 0 and play automatically.
        playbackPosition = savedInstanceState?.getInt("position") ?: 0
        shouldPlay = savedInstanceState?.getBoolean("playing") ?: true

        // MediaController provides play, pause, and seek controls.
        val controller = MediaController(this)

        // Place those controls over the VideoView and connect them.
        controller.setAnchorView(videoView)
        videoView.setMediaController(controller)

        // Loading a video takes time.
        // This runs once the video is ready to play.
        videoView.setOnPreparedListener {

            // Return to the saved playback position.
            videoView.seekTo(playbackPosition)

            // Start playback if this is a new video or it was playing
            // before the screen was recreated.
            if (shouldPlay) {
                videoView.start()
            }

            // Make the playback controls visible initially.
            controller.show()
        }

        // Display a message if the video cannot be played.
        // Possible causes include a connection problem or unsupported format.
        videoView.setOnErrorListener { _, _, _ ->
            Toast.makeText(
                this,
                "Could not play this video. Check the connection or try another format.",
                Toast.LENGTH_LONG
            ).show()

            // Returning true tells Android that we handled the error.
            true
        }

        // Give VideoView the video address.
        // This starts loading it; playback starts in onPrepared above.
        videoView.setVideoURI(Uri.parse(url))

        // Keep the Back button and player clear of the phone's
        // status bar and navigation bar.
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.videoRoot)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }
    }

    override fun onResume() {
        super.onResume()

        // The activity is active again.
        isPaused = false
    }

    override fun onPause() {
        // Remember whether the video was playing BEFORE we pause it.
        playbackPosition = videoView.currentPosition
        shouldPlay = videoView.isPlaying

        // Stop playback when the user leaves this screen.
        videoView.pause()
        isPaused = true

        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        // Save where the user reached in the video.
        outState.putInt(
            "position",
            videoView.currentPosition
        )

        // If onPause() already ran, use the state recorded before
        // our code paused the video. Otherwise, read its current state.
        outState.putBoolean(
            "playing",
            if (isPaused) shouldPlay else videoView.isPlaying
        )

        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        // Release the resources used to play the video.
        videoView.stopPlayback()

        super.onDestroy()
    }

    companion object {

        // The key used to send a video address to this activity.
        private const val EXTRA_VIDEO_URL = "video_url"

        // Other screens call this function to open the player.
        // context: the screen opening the player.
        // url: the local URI or online URL of the video.
        fun open(context: Context, url: String) {

            // Specify which activity Android should open.
            val intent = Intent(
                context,
                VideoPlayerActivity::class.java
            )

            // Attach the video address to the Intent.
            intent.putExtra(EXTRA_VIDEO_URL, url)

            // Open the player screen.
            context.startActivity(intent)
        }
    }
}