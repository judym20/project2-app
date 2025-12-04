package com.example.project2app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object SeasonRepository {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    // Saves the user's analysis result into Firebase
    fun saveResult(result: SeasonResult) {
        val user = auth.currentUser ?: return

        val uid = user.uid

        database.child("users")
            .child(uid)
            .child("seasonResult")
            .setValue(result)
    }

}