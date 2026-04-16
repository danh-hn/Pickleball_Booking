package com.example.apptsnpickleball.data.repository

import com.example.apptsnpickleball.data.model.User
import com.example.apptsnpickleball.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Đăng ký tài khoản mới
    fun register(user: User, password: String, onResult: (Boolean, String?) -> Unit) {
        // Bước 1: Tạo tài khoản trên Firebase Auth
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""

                // Bước 2: Tạo bản sao đối tượng User có kèm UID vừa tạo
                val userWithUid = user.copy(uid = uid)

                // Bước 3: Đưa dữ liệu vào Firestore trong collection "Users"
                db.collection(Constants.COLLECTION_USERS)
                    .document(uid) // Dùng UID làm ID của Document
                    .set(userWithUid)
                    .addOnSuccessListener {
                        onResult(true, null) // Thành công
                    }
                    .addOnFailureListener { e ->
                        onResult(false, "Lỗi Firestore: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                onResult(false, "Lỗi Auth: ${e.message}")
            }
    }

    // Đăng nhập và lấy Role
    fun login(email: String, pass: String, onResult: (Int?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { task ->
                val uid = task.user?.uid ?: ""
                // Truy vấn Firestore để lấy Role
                db.collection(Constants.COLLECTION_USERS).document(uid).get()
                    .addOnSuccessListener { doc ->
                        val role = doc.getLong("role")?.toInt()
                        onResult(role, null)
                    }
                    .addOnFailureListener { e -> onResult(null, e.message) }
            }
            .addOnFailureListener { e -> onResult(null, e.message) }
    }
}