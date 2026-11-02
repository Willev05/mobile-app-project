package com.example.mobileappproject

data class FeedPost(
    val id: Long = 0,
    val authorUsername: String? = null,
    val authorID: Long,
    val caption: String,
    val mediaURL: String? = null,
    val timestamp: String? = null
)