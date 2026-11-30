package com.example.mobileappproject

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.ListenerRegistration
import org.w3c.dom.Text

class FeedActivity : AppCompatActivity() {
    private lateinit var postAdapter: PostAdapter
    private lateinit var searchInput: EditText
    private lateinit var postList: RecyclerView
    private lateinit var emptyMessage: TextView
    private var currentUsername = ""
    private var postDAO = PostDAO()

    //Used to cache the posts from Firebase, and search through them.
    private lateinit var cachedPosts: List<FeedPost>
    private var isCachedPostsReady = false
    private var postsListener: ListenerRegistration? = null

    //Launcher used to launch the new post activity.
    private val newPostActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        //Still a for results activity, although the results are not used anymore.
        if (result.resultCode == RESULT_OK && result.data != null) {
            searchInput.text.clear()
            displayPosts()
            postList.scrollToPosition(0)
            Toast.makeText(this, "Your post was added to this demo feed.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_feed)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.feedRoot)) { view, insets ->
            val safeArea = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.ime() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom)
            insets
        }

        //Get the usernamed passed to us from the login activity.
        val usernameFromLogin = intent.getStringExtra(EXTRA_USERNAME)?.trim()?.removePrefix("@")
        if (!usernameFromLogin.isNullOrBlank()) currentUsername = usernameFromLogin

        //Get all the views we need from the layout.
        searchInput = findViewById(R.id.feedSearchInput)
        postList = findViewById(R.id.feedRecyclerView)
        emptyMessage = findViewById(R.id.feedEmptyMessage)
        postAdapter = PostAdapter(currentUsername, ::onDeleteForPosts)
        postList.layoutManager = LinearLayoutManager(this)
        postList.adapter = postAdapter

        //Update the displayed posts whenever the query changes.
        searchInput.doOnTextChanged { _, _, _, _ -> displayPosts() }

        //When clicked, simply launch the new post activity.
        findViewById<Button>(R.id.feedCreatePostButton).setOnClickListener {
            val intentForNewPost = Intent(this, NewPostActivity::class.java)
            intentForNewPost.putExtra(EXTRA_USERNAME, usernameFromLogin)
            newPostActivityLauncher.launch(intentForNewPost)
        }

        //Simply finish when clicked.
        findViewById<Button>(R.id.logoutButton).setOnClickListener {
            finish()
        }

        // button to map activity
        val mapButton = findViewById<MaterialButton>(R.id.mapButton)

        //Get the saved instance data, if applicable
        val savedQuery = savedInstanceState?.getString(ACTIVE_SEARCH_QUERY)
        if (savedQuery != null) {
            searchInput.setText(savedQuery)
        }
        val savedCurrentUsername = savedInstanceState?.getString(CURRENT_USERNAME)
        if (savedCurrentUsername != null) {
            currentUsername = savedCurrentUsername
        }

        //Update the textview for username
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        tvUsername.setText("@$usernameFromLogin")

        mapButton.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }
    }

    //When the user gets to the screen, register the posts listener.
    override fun onStart() {
        super.onStart()
        postsListener = subscribeToPosts()
    }

    //Remove the registration from the posts updates when the user leaves the screen.
    override fun onStop() {
        super.onStop()
        postsListener?.remove()
    }

    //Keep the query though activity destruction by android.
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ACTIVE_SEARCH_QUERY, searchInput.text.toString())
        outState.putString(CURRENT_USERNAME, currentUsername)
    }

    //Subscribes to the posts snapshots. Whenever updates, the cached array will update.
    private fun subscribeToPosts() : ListenerRegistration {
        return postDAO.subscribeToPosts { posts ->
            cachedPosts = posts
            isCachedPostsReady = true
            displayPosts()
        }
    }

    private fun displayPosts() {
        //If Firebase has not returned the array yet, do not run displayPosts.
        if (!isCachedPostsReady) return

        val query = searchInput.text.toString().trim().removePrefix("@")

        //Simply filter the array by the query.
        val filteredList = if (query.isEmpty()) {
            cachedPosts //Show everything if query is blank
        } else {
            cachedPosts.filter { post ->
                post.caption.lowercase().contains(query.lowercase()) ||
                        post.authorUsername.lowercase().contains(query.lowercase())
            }
        }

        //Update the adapter with the new filtered list, and show/hide the message saying empty feed.
        postAdapter.updatePosts(filteredList)
        emptyMessage.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
        postList.visibility = if (filteredList.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun onDeleteForPosts(post: FeedPost) {
        postDAO.delete(post, {success ->
            if (success) {
                Toast.makeText(this, "Post deleted.", Toast.LENGTH_SHORT).show()
            }
            else {
                Toast.makeText(this, "Could not delete post.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    companion object {
        const val EXTRA_USERNAME = "username"
        const val ACTIVE_SEARCH_QUERY = "search_query"
        const val CURRENT_USERNAME = "current_username"
    }
}