package com.example.mobileappproject

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MapActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var zoomInButton: TextView
    private lateinit var zoomOutButton: TextView

    private var zoomLevel = 1.0f

    private val minZoom = 1.0f
    private val maxZoom = 3.0f
    private val zoomStep = 0.25f

    private var lastX = 0f
    private var lastY = 0f

    private lateinit var backButton: TextView

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        imageView = findViewById(R.id.imageView)
        zoomInButton = findViewById(R.id.zoomInButton)
        zoomOutButton = findViewById(R.id.zoomOutButton)

        // Zoom in
        zoomInButton.setOnClickListener {
            if (zoomLevel < maxZoom) {
                zoomLevel = (zoomLevel + zoomStep).coerceAtMost(maxZoom)
                updateZoom()
            }
        }

        // Zoom out
        zoomOutButton.setOnClickListener {
            if (zoomLevel > minZoom) {
                zoomLevel = (zoomLevel - zoomStep).coerceAtLeast(minZoom)
                updateZoom()
            }
        }

        // Touch and drag functionality
        imageView.setOnTouchListener { view, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX
                    lastY = event.rawY
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - lastX
                    val dy = event.rawY - lastY

                    view.translationX += dx
                    view.translationY += dy

                    lastX = event.rawX
                    lastY = event.rawY

                    true
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {
                    true
                }

                else -> false
            }
        }

        // back button function
        backButton = findViewById(R.id.backButton)

        backButton.setOnClickListener {
            finish()

        }
    }

    private fun updateZoom() {
        imageView.scaleX = zoomLevel
        imageView.scaleY = zoomLevel

        // Reset position when returning to original zoom
        if (zoomLevel == minZoom) {
            imageView.translationX = 0f
            imageView.translationY = 0f
        }
    }
}