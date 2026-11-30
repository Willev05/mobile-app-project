package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream

class PostDAO(context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val storageRef = FirebaseStorage.getInstance().reference

    fun subscribeToPosts(onResult: (List<FeedPost>) -> Unit) : ListenerRegistration {
        return db.collection("posts")
            .orderBy("created_timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val posts = mutableListOf<FeedPost>()

                snapshots.forEach { document ->
                    posts.add(
                        FeedPost(
                            id = document.id,
                            authorUsername = document.getString("username") ?: "",
                            caption = document.getString("caption") ?: "",
                            mediaURL = document.getString("media_url") ?: "",
                            mediaType = document.getString("media_type") ?: "None",
                            timestamp = document.getLong("created_timestamp") ?: 0L,
                            locationName = document.getString("location_name"),
                            latitude = document.getDouble("latitude"),
                            longitude = document.getDouble("longitude")
                        )
                    )
                }
                onResult(posts)
            }
    }

    fun insert(post: FeedPost, onComplete: (Boolean) -> Unit) {
        savePostToFirestore(post, "", onComplete)
    }

    fun insert(post: FeedPost, bitmap: Bitmap, onComplete: (Boolean) -> Unit) {
        val imageRef = storageRef.child("post_images/${System.currentTimeMillis()}.jpg")

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data)
            .continueWithTask { imageRef.downloadUrl }
            .addOnSuccessListener { downloadUri ->
                savePostToFirestore(post, downloadUri.toString(), onComplete)
            }
            .addOnFailureListener { onComplete(false) }
    }

    fun insert(post: FeedPost, imageUri: Uri, onComplete: (Boolean) -> Unit) {
        val imageRef = storageRef.child("post_images/${System.currentTimeMillis()}.jpg")
        imageRef.putFile(imageUri)
            .continueWithTask { imageRef.downloadUrl }
            .addOnSuccessListener { downloadUri ->
                savePostToFirestore(post, downloadUri.toString(), onComplete)
            }
            .addOnFailureListener { onComplete(false) }
    }

    fun insertWithVideo(post: FeedPost, videoUri: Uri, onComplete: (Boolean) -> Unit) {
        val videoRef = storageRef.child("post_videos/${System.currentTimeMillis()}.mp4")

        videoRef.putFile(videoUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                videoRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                savePostToFirestore(post, downloadUri.toString(), onComplete)
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "Video upload failed", e)
                onComplete(false)
            }
    }

    private fun savePostToFirestore(post: FeedPost, mediaUrl: String, onComplete: (Boolean) -> Unit) {

        if (post.latitude != null && post.longitude != null && post.locationName != null) {
            val postMap = hashMapOf(
                "username" to post.authorUsername,
                "caption" to post.caption,
                "media_url" to mediaUrl,
                "media_type" to post.mediaType,
                "created_timestamp" to System.currentTimeMillis(),
                "location_name" to post.locationName,
                "latitude" to post.latitude,
                "longitude" to post.longitude
            )

            db.collection("posts").add(postMap)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        }
        else {
            val postMap = hashMapOf(
                "username" to post.authorUsername,
                "caption" to post.caption,
                "media_url" to mediaUrl,
                "media_type" to post.mediaType,
                "created_timestamp" to System.currentTimeMillis()
            )

            db.collection("posts").add(postMap)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        }
    }
}