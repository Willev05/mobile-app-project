package com.example.mobileappproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var userDAO: UserDAO
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        userDAO = UserDAO(this)
        etUsername = findViewById<EditText>(R.id.etUsername)
        etPassword = findViewById<EditText>(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnSignup = findViewById<Button>(R.id.btnSignup)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()
            userDAO.getUserFromUsername(username, {user ->
                if (user == null) {
                    etUsername.error = "Username does not exist! Try to signup?"
                    etUsername.requestFocus()
                    return@getUserFromUsername
                }

                if (password != user.password) {
                    etPassword.error = "Password is invalid!"
                    etPassword.requestFocus()
                    return@getUserFromUsername
                }

                Toast.makeText(this, "Logged in!", Toast.LENGTH_SHORT).show()
                val intentForFeed = Intent(this, FeedActivity::class.java)
                intentForFeed.putExtra(FeedActivity.EXTRA_USERNAME, username)
                startActivity(intentForFeed)
                finish()
            })
        }

        btnSignup.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()
            val user = User(username = username, password = password)

            userDAO.insert(user, {complete, id ->
                if (complete) {
                    etUsername.error = "Username already exists! Try to login?"
                    etUsername.requestFocus()
                }
                else {
                    Toast.makeText(this, "Account made successfully, please login.", Toast.LENGTH_SHORT).show()
                }
            })
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}