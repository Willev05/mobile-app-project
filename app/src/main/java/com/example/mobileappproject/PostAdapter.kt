package com.example.mobileappproject

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.DateFormat
import java.util.Date

// The adapter connects each FeedPost to one item_feed_post.xml card.
class PostAdapter : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private var posts = emptyList<FeedPost>()

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.feedPostUsername)
        val date: TextView = view.findViewById(R.id.feedPostDate)
        val content: TextView = view.findViewById(R.id.feedPostContent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feed_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.username.text = "@${post.authorUsername}"
        holder.date.text = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(post.timestamp))
        holder.content.text = post.caption
    }

    override fun getItemCount(): Int {
        return posts.size
    }

    // Refreshing the whole list keeps this small prototype easy to understand.
    @SuppressLint("NotifyDataSetChanged")
    fun updatePosts(newPosts: List<FeedPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}


// A single post displayed in the feed. Matches the Post fields in our UML.
data class FeedPost(
    val id: Long,
    val authorUsername: String,
    val caption: String,
    val timestamp: Long
)
