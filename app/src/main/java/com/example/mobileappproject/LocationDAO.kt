package com.example.mobileappproject

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LocationDAO {
    private val db = FirebaseFirestore.getInstance()
    private val locationsCollection = db.collection("locations")

    fun getLocations(onResult: (List<Location>) -> Unit) {
        locationsCollection.orderBy(FieldPath.documentId(), Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, exception ->
                if (exception != null || snapshots == null) return@addSnapshotListener

                val locations = mutableListOf<Location>()

                snapshots.forEach { document ->
                    locations.add(Location(
                        name = document.id,
                        longitude = document.getDouble("longitude") ?: 0.0,
                        latitude = document.getDouble("latitude") ?: 0.0
                    ))
                }
                onResult(locations)
            }
    }
}