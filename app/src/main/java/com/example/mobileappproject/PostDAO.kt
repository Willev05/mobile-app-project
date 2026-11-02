package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context
import android.util.Log

class PostDAO(context: Context) {
    private val dbHelper = AppDBHelper(context)

    fun insert(feedPost: FeedPost) : Long {
        val values = ContentValues()
        values.put("user_id", feedPost.authorID)
        values.put("caption", feedPost.caption)
        values.put("mediaURL", feedPost.mediaURL)
        return dbHelper.writableDatabase.insert("posts", null, values)
    }

    fun getPostsFromLikeUsernameCaption(text: String) : List<FeedPost> {
        val posts = mutableListOf<FeedPost>()

        val query = """
            SELECT posts.id, posts.user_id, posts.caption, posts.mediaURL, posts.created_timestamp, users.username
            FROM posts 
            JOIN users ON posts.user_id = users.id 
            WHERE users.username LIKE ? OR posts.caption LIKE ? 
            ORDER BY posts.id DESC
        """.trimIndent()

        val selectionArgs = arrayOf("%$text%", "%$text%")
        val cursor = dbHelper.writableDatabase.rawQuery(query, selectionArgs)

        while(cursor.moveToNext()) {
            posts.add(
                FeedPost(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("posts.id")),
                    authorUsername = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                    authorID = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
                    caption = cursor.getString(cursor.getColumnIndexOrThrow("caption")),
                    mediaURL = cursor.getString(cursor.getColumnIndexOrThrow("mediaURL")),
                    timestamp = cursor.getString(cursor.getColumnIndexOrThrow("created_timestamp"))
                )
            )
        }
        cursor.close()
        Log.d("PostDAO", "Returning list with ${posts.size} elements for query $text.")
        return posts
    }
}