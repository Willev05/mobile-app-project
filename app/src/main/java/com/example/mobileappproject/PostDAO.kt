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

class PostDAO {
    private val db = FirebaseFirestore.getInstance()
    private val storageRef = FirebaseStorage.getInstance().reference

    fun subscribeToPosts(onResult: (List<FeedPost>) -> Unit) : ListenerRegistration {
        //Add a snapshot listener to the query. Ordered by time stamp. Snapshot listener will run the lambda every time the posts get updated.
        //Once subscribed, must be unsubscribed to not leak data.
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

    fun delete(post: FeedPost, onComplete: (Boolean) -> Unit) {
        //Deletes the specified post.
        db.collection("posts").document(post.id)
            .delete()
            .addOnSuccessListener {
                //Remove associated media if applicable.
                if (post.mediaType != "None" && post.mediaURL.startsWith("http")) {
                    val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(post.mediaURL)
                    storageRef.delete().addOnFailureListener { e ->
                        Log.e("Firebase", "Failed to delete media file", e)
                    }
                }
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "Failed to delete post", e)
                onComplete(false)
            }
    }

    fun insert(post: FeedPost, onComplete: (Boolean) -> Unit) {
        //No need for media handle. Simply call the helper.
        savePostToFirestore(post, "", onComplete)
    }

    fun insert(post: FeedPost, imageUri: Uri, onComplete: (Boolean) -> Unit) {
        //Handle the image upload. Create a destination image link to put the stream into.
        val imageRef = storageRef.child("post_images/${System.currentTimeMillis()}.jpg")

        //This will put an image onto firebase storage. continueWithTask will then follow it up with getting the public download URL for the image.
        //Next, on success, save the post to Firestore.
        imageRef.putFile(imageUri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    task.exception?.let { throw it }
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                savePostToFirestore(post, downloadUri.toString(), onComplete)
            }
            .addOnFailureListener { onComplete(false) }
    }

    fun insertWithVideo(post: FeedPost, videoUri: Uri, onComplete: (Boolean) -> Unit) {
        //Handle the video upload. Create a destination video link to put the stream into.
        val videoRef = storageRef.child("post_videos/${System.currentTimeMillis()}.mp4")

        //This will put a video onto firebase storage. continueWithTask will then follow it up with getting the public download URL for the image.
        //Next, on success, save the post to Firestore.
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
        //Check for location. If there is one, it will be included in the hashmap.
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

            //Simply add it to the collection. Then call onComplete with true/false depending on success or failure.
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

            //Simply add it to the collection. Then call onComplete with true/false depending on success or failure.
            db.collection("posts").add(postMap)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        }
    }
}