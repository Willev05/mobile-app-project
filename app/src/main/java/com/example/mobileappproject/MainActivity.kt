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
    private var userDAO = UserDAO()
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        //Get the views from the layout.
        etUsername = findViewById<EditText>(R.id.etUsername)
        etPassword = findViewById<EditText>(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnSignup = findViewById<Button>(R.id.btnSignup)

        //Prepare the btnLogin listener
        btnLogin.setOnClickListener {
            //Get current username/password
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()

            //Request the user matching username
            userDAO.getUserFromUsername(username, {user ->
                if (user == null) {
                    etUsername.error = "Username does not exist! Try to signup?"
                    etUsername.requestFocus()
                    return@getUserFromUsername
                }

                //Simply try to match the password. If it matches, launch the next activity and pass the username in.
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

        //The signup logic.
        btnSignup.setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()
            val user = User(username = username, password = password)

            //Try to insert into the database. If it already exists, error.
            userDAO.insert(user, {complete, errorMsg ->
                if (!complete) {
                    etUsername.error = "Could not make account: $errorMsg"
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