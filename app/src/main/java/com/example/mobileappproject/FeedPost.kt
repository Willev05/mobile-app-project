package com.example.mobileappproject

data class FeedPost(
    val id: Long = 0,
    var authorUsername: String? = null,
    val authorID: Long,
    val caption: String,
    val mediaURL: String = "",
    val mediaType: String = "None",
    val timestamp: String? = null
)