package com.example.apptsnpickleball

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.apptsnpickleball.ui.auth.AuthActivity
import com.example.apptsnpickleball.ui.role_admin.AdminMainActivity
import com.example.apptsnpickleball.ui.role_owner.OwnerMainActivity
import com.example.apptsnpickleball.ui.role_user.UserMainActivity
import com.example.apptsnpickleball.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Không cần setContentView vì đây là màn hình trung chuyển

        checkUserStatus()
    }

    private fun checkUserStatus() {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            // 1. Nếu chưa đăng nhập -> Chuyển sang màn hình AuthActivity (Fake Tab)
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish() // Đóng MainActivity
        } else {
            // 2. Nếu đã đăng nhập -> Chọc vào Firestore lấy Role
            val uid = currentUser.uid
            db.collection(Constants.COLLECTION_USERS).document(uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val role = document.getLong("role")?.toInt()
                        navigateToDashboard(role)
                    } else {
                        // Tài khoản lỗi hoặc bị xóa trong database nhưng chưa log out
                        auth.signOut()
                        startActivity(Intent(this, AuthActivity::class.java))
                        finish()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Lỗi kết nối database: ${e.message}", Toast.LENGTH_SHORT).show()
                    // Nếu lỗi mạng, có thể cho phép log out để vào lại
                }
        }
    }

    private fun navigateToDashboard(role: Int?) {
        val intent = when (role) {
            Constants.ROLE_USER -> Intent(this, UserMainActivity::class.java)
            Constants.ROLE_OWNER -> Intent(this, OwnerMainActivity::class.java)
            Constants.ROLE_ADMIN -> Intent(this, AdminMainActivity::class.java)
            else -> Intent(this, AuthActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}