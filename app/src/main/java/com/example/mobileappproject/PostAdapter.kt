package com.example.mobileappproject

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.net.toUri
import android.content.Intent
import android.widget.Button
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// The adapter connects each FeedPost to one item_feed_post.xml card.
class PostAdapter(private var currentUsername: String, private val onDelete: (FeedPost) -> Unit) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private var posts = emptyList<FeedPost>()

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        //All the required views from the layout.
        val username: TextView = view.findViewById(R.id.feedPostUsername)
        val date: TextView = view.findViewById(R.id.feedPostDate)
        val content: TextView = view.findViewById(R.id.feedPostContent)
        val image: ImageView = view.findViewById(R.id.feedPostMedia)

        // Reference to the button for viewing the post's location
        val location: Button = view.findViewById(R.id.feedPostLocation)
        val delete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feed_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        //Fill the simple text areas from the post.
        val post = posts[position]
        holder.username.text = "@${post.authorUsername}"
        holder.date.text = SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault()).format(Date(post.timestamp)
        )
        holder.content.text = post.caption

        // Clear the previous attachment and click action.
        // RecyclerView reuses these views for different posts.
        Glide.with(holder.image).clear(holder.image)
        holder.image.setImageDrawable(null)
        holder.image.setOnClickListener(null)
        holder.image.visibility = View.GONE
        holder.delete.visibility = View.GONE

        if (post.mediaURL.isNotBlank()) {
            holder.image.visibility = View.VISIBLE

            val isVideo = post.mediaType == "Video"

            // Use a play icon if a video preview cannot be loaded.
            val fallback = if (isVideo) {
                android.R.drawable.ic_media_play
            } else {
                R.drawable.ic_launcher_foreground
            }

            // Load the attachment preview using the existing image loader.
            Glide.with(holder.image)
                .load(post.mediaURL)
                .placeholder(fallback)
                .error(fallback)
                .into(holder.image)

            if (isVideo) {
                // Tapping the preview opens the video player.
                holder.image.setOnClickListener {
                    VideoPlayerActivity.open(
                        holder.itemView.context,
                        post.mediaURL
                    )
                }
            }
        }
        
        else {
            holder.image.visibility = View.GONE
        }

        // Retrieve the geographic coordinates associated with the post
        val latitude = post.latitude
        val longitude = post.longitude
        val locationName = post.locationName

        // Only display the map button if the post has a location
        if (latitude != null && longitude != null) {
            holder.location.visibility = View.VISIBLE

            holder.location.setOnClickListener {
                val context = holder.itemView.context

                // Create an explicit intent to open MapActivity
                val intent = Intent(context, MapActivity::class.java)

                // Pass the post's coordinates to the map activity
                intent.putExtra(MapActivity.EXTRA_LATITUDE, latitude)
                intent.putExtra(MapActivity.EXTRA_LONGITUDE, longitude)
                intent.putExtra(MapActivity.EXTRA_LOCATION_NAME, locationName)

                // Open the map screen with the selected post's location
                context.startActivity(intent)
            }
        } else {
            // Hide the button for posts without a location
            holder.location.visibility = View.GONE
            holder.location.setOnClickListener(null)
        }

        if (currentUsername == post.authorUsername) {
            holder.delete.visibility = View.VISIBLE

            holder.delete.setOnClickListener { onDelete(post) }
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