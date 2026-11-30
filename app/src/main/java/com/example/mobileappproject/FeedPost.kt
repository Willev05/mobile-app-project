package com.example.mobileappproject

data class FeedPost(
    val id: String = "",
    var authorUsername: String = "",
    val caption: String,
    val mediaURL: String = "",
    val mediaType: String = "None",
    val timestamp: Long = 0,

    // Optional geographic coordinates associated with the post
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null
)