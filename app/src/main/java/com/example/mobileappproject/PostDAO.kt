package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream

class PostDAO(context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val storageRef = FirebaseStorage.getInstance().reference
    private val userCache = mutableMapOf<Long, String>()

    fun getPosts(onResult: (List<FeedPost>) -> Unit) {
        db.collection("posts")
            .orderBy("created_timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                val posts =mutableListOf<FeedPost>()
                val userIDsToFetch = mutableSetOf<Long>()

                snapshots.forEach { document ->
                    val userID = document.getLong("user_id") ?: -1L
                    val cachedUsername = userCache[userID] ?: "Loading..."
                    posts.add(
                        FeedPost(
                            id = document.id.hashCode().toLong(),
                            authorID = userID,
                            authorUsername = cachedUsername,
                            caption = document.getString("caption") ?: "",
                            mediaURL = document.getString("media_url") ?: "",
                            mediaType = document.getString("media_type") ?: "None",
                            timestamp = document.getString("created_timestamp")
                        )
                    )

                    if (userID != -1L && !userCache.containsKey(userID)) {
                        userIDsToFetch.add(userID)
                    }
                }

                if (userIDsToFetch.isNotEmpty()) {
                    db.collection("users")
                        .whereIn(FieldPath.documentId(), userIDsToFetch.take(10))
                        .get()
                        .addOnSuccessListener { userSnapshots ->
                            userSnapshots.forEach { document ->
                                userCache[document.id.hashCode().toLong()] = document.getString("username") ?: "Unknown"
                            }
                            posts.forEach { post ->
                                if (userCache.contains(post.authorID)) {
                                    post.authorUsername = userCache[post.authorID]
                                }
                            }
                            onResult(posts)
                        }
                        .addOnFailureListener { onResult(posts) }
                }
                else {
                    onResult(posts)
                }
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
        val postMap = hashMapOf(
            "user_id" to post.authorID,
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