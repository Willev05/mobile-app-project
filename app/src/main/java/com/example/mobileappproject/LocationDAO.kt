package com.example.mobileappproject

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class LocationDAO {
    private val db = FirebaseFirestore.getInstance()
    private val locationsCollection = db.collection("locations")

    fun getLocations(onResult: (List<Location>) -> Unit) {
        //Get the locations, ordered by the document id, in this case, the location name.
        locationsCollection.orderBy(FieldPath.documentId(), Query.Direction.ASCENDING)
            .get().addOnSuccessListener { documents ->
                //Simply check if null, then create the locations from all the documents.
                if (documents == null) return@addOnSuccessListener

                val locations = mutableListOf<Location>()
                documents.forEach { document ->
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