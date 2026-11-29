package com.example.mobileappproject

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.net.toUri
import com.bumptech.glide.Glide

// The adapter connects each FeedPost to one item_feed_post.xml card.
class PostAdapter : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private var posts = emptyList<FeedPost>()

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.feedPostUsername)
        val date: TextView = view.findViewById(R.id.feedPostDate)
        val content: TextView = view.findViewById(R.id.feedPostContent)
        val image: ImageView = view.findViewById(R.id.feedPostMedia)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feed_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.username.text = "@${post.authorUsername}"
        holder.date.text = post.timestamp.toString()
        holder.content.text = post.caption
        if (post.mediaURL != "") {
            Glide.with(holder.image).load(post.mediaURL).placeholder(R.drawable.ic_launcher_foreground).into(holder.image)
            holder.image.visibility = View.VISIBLE
        }
        else {
            holder.image.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return posts.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updatePosts(newPosts: List<FeedPost>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}