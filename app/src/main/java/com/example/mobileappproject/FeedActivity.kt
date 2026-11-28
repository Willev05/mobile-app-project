package com.example.mobileappproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class FeedActivity : AppCompatActivity() {
    private lateinit var postAdapter: PostAdapter
    private lateinit var searchInput: EditText
    private lateinit var postList: RecyclerView
    private lateinit var emptyMessage: TextView
    private var currentUsername = "demo_student"
    private var currentUserid = -1L
    private lateinit var postDAO: PostDAO
    private val newPostActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val data = result.data!!
            val caption = data.getStringExtra(NewPostActivity.EXTRA_CAPTION)
            val mediaURL = data.getStringExtra(NewPostActivity.EXTRA_MEDIAURL)

            postDAO.insert(FeedPost(
                authorID = currentUserid,
                caption = caption!!, //Will be not null since it is required on the other side.
                mediaURL = mediaURL
            ))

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

        postDAO = PostDAO(this)

        val usernameFromLogin = intent.getStringExtra(EXTRA_USERNAME)?.trim()?.removePrefix("@")
        if (!usernameFromLogin.isNullOrBlank()) currentUsername = usernameFromLogin

        currentUserid = intent.getLongExtra(EXTRA_USERID, -1)

        searchInput = findViewById(R.id.feedSearchInput)
        postList = findViewById(R.id.feedRecyclerView)
        emptyMessage = findViewById(R.id.feedEmptyMessage)
        postAdapter = PostAdapter()
        postList.layoutManager = LinearLayoutManager(this)
        postList.adapter = postAdapter

        searchInput.doOnTextChanged { _, _, _, _ -> displayPosts() }
        findViewById<Button>(R.id.feedCreatePostButton).setOnClickListener {
            newPostActivityLauncher.launch(Intent(this, NewPostActivity::class.java))
        }
        displayPosts()

        // button to map activity
        val mapButton = findViewById<MaterialButton>(R.id.mapButton)

        mapButton.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        displayPosts()
    }

    private fun displayPosts() {
        val query = searchInput.text.toString().trim().removePrefix("@")

        val matchingPosts = postDAO.getPostsFromLikeUsernameCaption(query)

        postAdapter.updatePosts(matchingPosts)
        emptyMessage.visibility = if (matchingPosts.isEmpty()) View.VISIBLE else View.GONE
        postList.visibility = if (matchingPosts.isEmpty()) View.GONE else View.VISIBLE
    }

    companion object {
        const val EXTRA_USERNAME = "username"
        const val EXTRA_USERID = "userid"
    }
}