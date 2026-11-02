package com.example.mobileappproject

import android.content.ContentValues
import android.content.Context

class UserDAO(context: Context) {
    private val dbHelper = AppDBHelper(context)

    fun insert(user: User) : Long {
        val values = ContentValues()
        values.put("username", user.username)
        values.put("password", user.password)
        return dbHelper.writableDatabase.insert("users", null, values)
    }

    fun getUserFromUsername(text: String) : User? {
        val cursor = dbHelper.writableDatabase.query(
            "users", null,
            "username = ?", arrayOf(text),
            null, null, null, "1"
        )

        var foundUser: User? = null
        if (cursor.moveToFirst()) {
            foundUser = User(
                username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            )
        }
        cursor.close()
        return foundUser
    }
}
