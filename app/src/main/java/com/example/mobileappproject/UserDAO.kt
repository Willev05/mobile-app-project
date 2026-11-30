package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore

class UserDAO {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    fun insert(user: User, onComplete: (Boolean, String?) -> Unit) {
        val userRef = db.collection("users").document(user.username)
        userRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                //Username is already taken! Fail and pass back a message.
                onComplete(false, "Username already exists")
            } else {
                //Safe to create since does not exist.
                val userMap = hashMapOf(
                    "username" to user.username,
                    "password" to user.password
                )

                //Simply add it to the collection. Then call onComplete with true/false depending on success or failure.
                userRef.set(userMap)
                    .addOnSuccessListener {
                        onComplete(true, user.username)
                    }
                    .addOnFailureListener { e ->
                        onComplete(false, e.message)
                    }
            }
        }.addOnFailureListener { e ->
            onComplete(false, e.message)
        }
    }

    fun getUserFromUsername(username: String, onResult: (User?) -> Unit) {
        //Get the user from username. Check if equal, limit 1, and return the user, if found.
        usersCollection
            .whereEqualTo("username", username)
            .limit(1)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val doc = querySnapshot.documents[0]
                    val user = User(
                        username = doc.getString("username") ?: "",
                        password = doc.getString("password") ?: ""
                    )
                    onResult(user)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}
