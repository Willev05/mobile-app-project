package com.example.mobileappproject

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {
    // Constants for the intent extras

    companion object {
        const val EXTRA_LATITUDE = "latitude"
        const val EXTRA_LONGITUDE = "longitude"
        const val EXTRA_LOCATION_NAME = "location_name"
    }

    private var googleMap: GoogleMap? = null

    private lateinit var backButton: TextView

    // Fallback used if the intent doesn't include coordinates
    private val defaultLocation = LatLng(43.9458, -78.8966)

    private var targetLocation: LatLng = defaultLocation
    private var targetName: String? = null

    private val defaultZoom = 16f
    private val minZoom = 12f
    private val maxZoom = 20f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Read coordinates sent from the previous screen
        val lat = intent.getDoubleExtra(EXTRA_LATITUDE, Double.NaN)
        val lng = intent.getDoubleExtra(EXTRA_LONGITUDE, Double.NaN)
        targetName = intent.getStringExtra(EXTRA_LOCATION_NAME)
        // if the intent doesn't include coordinates, use the default
        if (!lat.isNaN() && !lng.isNaN()) {
            targetLocation = LatLng(lat, lng)
        }

        // Set up the back button
        backButton = findViewById(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        // set up the map
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Set up the map UI settings
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMapToolbarEnabled = false

        // Set up the map zoom limits
        map.setMinZoomPreference(minZoom)
        map.setMaxZoomPreference(maxZoom)

        // Jump straight to the location from the intent
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(targetLocation, defaultZoom))

        // Optional: drop a pin at that spot
        map.addMarker(MarkerOptions().position(targetLocation).title(targetName))
    }
}