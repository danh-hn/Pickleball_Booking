package com.example.apptsnpickleball.ui.role_owner

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity // Phải có dòng này
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.example.apptsnpickleball.R
import com.example.apptsnpickleball.ui.auth.AuthActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OwnerMainActivity : AppCompatActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_main)



        // 1. Lấy thông tin người dùng đang đăng nhập
        val uid = auth.currentUser?.uid

            }
}