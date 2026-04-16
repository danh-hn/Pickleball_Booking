package com.example.apptsnpickleball.data.model

data class User(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: Int = 1, // 1: User, 2: Owner, 3: Admin
    val creditPoints: Int = 100,
    val createdAt: Long = System.currentTimeMillis()
)