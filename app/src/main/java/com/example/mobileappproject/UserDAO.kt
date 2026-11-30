package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore

class UserDAO(context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")

    fun insert(user: User, onComplete: (Boolean, String?) -> Unit) {
        val userMap = hashMapOf(
            "username" to user.username,
            "password" to user.password
        )

        db.collection("users").document(user.username).set(userMap)
            .addOnSuccessListener { documentRef ->
                onComplete(true, user.username)
            }
            .addOnFailureListener {
                onComplete(false, null)
            }
    }

    fun getUserFromUsername(username: String, onResult: (User?) -> Unit) {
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
                    onResult(null) // No user found
                }
            }
            .addOnFailureListener {
                onResult(null) // Query failed
            }
    }
}
