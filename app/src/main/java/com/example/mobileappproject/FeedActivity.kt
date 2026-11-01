package com.example.mobileappproject

import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FeedActivity : AppCompatActivity() {
    private lateinit var postAdapter: PostAdapter
    private lateinit var searchInput: EditText
    private lateinit var postList: RecyclerView
    private lateinit var emptyMessage: TextView
    private var currentUsername = "demo_student"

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

        val usernameFromLogin = intent.getStringExtra(EXTRA_USERNAME)?.trim()?.removePrefix("@")
        if (!usernameFromLogin.isNullOrBlank()) currentUsername = usernameFromLogin

        searchInput = findViewById(R.id.feedSearchInput)
        postList = findViewById(R.id.feedRecyclerView)
        emptyMessage = findViewById(R.id.feedEmptyMessage)
        postAdapter = PostAdapter()
        postList.layoutManager = LinearLayoutManager(this)
        postList.adapter = postAdapter

        searchInput.doOnTextChanged { _, _, _, _ -> displayPosts() }
        findViewById<Button>(R.id.feedCreatePostButton).setOnClickListener { showCreatePostDialog() }
        displayPosts()
    }

    override fun onResume() {
        super.onResume()
        displayPosts()
    }

    private fun displayPosts() {
        val query = searchInput.text.toString().trim().removePrefix("@")
        val matchingPosts = TemporaryPostStore.getPosts().filter { post ->
            post.caption.contains(query, ignoreCase = true) ||
                post.authorUsername.contains(query, ignoreCase = true)
        }
        postAdapter.updatePosts(matchingPosts)
        emptyMessage.visibility = if (matchingPosts.isEmpty()) View.VISIBLE else View.GONE
        postList.visibility = if (matchingPosts.isEmpty()) View.GONE else View.VISIBLE
    }

    // Build the small popup here instead of using a third XML layout.
    private fun showCreatePostDialog() {
        val captionInput = EditText(this)
        captionInput.id = android.R.id.input
        captionInput.hint = "What would you like to share?"
        captionInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        captionInput.minLines = 4
        captionInput.maxLines = 8
        captionInput.gravity = Gravity.TOP or Gravity.START
        captionInput.filters = arrayOf(InputFilter.LengthFilter(500))
        val padding = (20 * resources.displayMetrics.density).toInt()
        captionInput.setPadding(padding, padding / 2, padding, padding / 2)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Create a post")
            .setMessage("Posting as @$currentUsername\nTemporary text post, up to 500 characters.")
            .setView(captionInput)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Post", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val caption = captionInput.text.toString().trim()
                if (caption.isEmpty()) {
                    captionInput.error = "Enter some text before posting."
                } else {
                    TemporaryPostStore.addPost(currentUsername, caption)
                    searchInput.text.clear()
                    displayPosts()
                    postList.scrollToPosition(0)
                    dialog.dismiss()
                    Toast.makeText(this, "Your post was added to this demo feed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    companion object {
        const val EXTRA_USERNAME = "username"
    }
}


// Demo data only. This list is cleared when Android ends the app process.
// Later, the database teammate can replace these two functions with SQLite calls.
object TemporaryPostStore {
    private val now = System.currentTimeMillis()
    private var nextId = 5L
    private val posts = mutableListOf(
        FeedPost(1, "maya", "Anyone studying at the library this afternoon? I'm reviewing my mobile development notes.", now - 20 * 60_000),
        FeedPost(2, "alex", "Pickup basketball after class? All skill levels welcome!", now - 55 * 60_000),
        FeedPost(3, "cam", "Welcome to Ridgeback Connect! What is happening on campus this week?", now - 2 * 3_600_000),
        FeedPost(4, "sam", "Looking for a study group for the next assignment. Leave a post if you are interested.", now - 4 * 3_600_000)
    )

    fun getPosts(): List<FeedPost> {
        return posts.toList()
    }

    fun addPost(authorUsername: String, caption: String) {
        require(caption.isNotBlank() && caption.length <= 500)
        val post = FeedPost(nextId, authorUsername, caption.trim(), System.currentTimeMillis())
        posts.add(0, post)
        nextId++
    }
}
