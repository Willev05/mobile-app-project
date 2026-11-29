package com.example.mobileappproject

data class FeedPost(
    val id: String = "",
    var authorUsername: String = "",
    val caption: String,
    val mediaURL: String = "",
    val mediaType: String = "None",
    val timestamp: Long = 0
)