package com.example.mobileappproject

data class FeedPost(
    val id: Long,
    val authorUsername: String,
    val caption: String,
    val timestamp: Long
)