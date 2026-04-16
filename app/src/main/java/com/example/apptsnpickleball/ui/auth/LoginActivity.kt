package com.example.apptsnpickleball.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.apptsnpickleball.databinding.ActivityLoginBinding
import com.example.apptsnpickleball.ui.role_admin.AdminMainActivity
import com.example.apptsnpickleball.ui.role_owner.OwnerMainActivity
import com.example.apptsnpickleball.ui.role_user.UserMainActivity
import com.example.apptsnpickleball.utils.Constants

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Bấm nút Đăng nhập
        binding.btnLogin.setOnClickListener {
            val email = binding.edtEmail.text.toString()
            val pass = binding.edtPassword.text.toString()
            if (email.isNotEmpty() && pass.isNotEmpty()) {
                viewModel.signIn(email, pass)
            }
        }

        // Chuyển sang trang Đăng ký
        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Quan sát kết quả từ ViewModel
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.LoginSuccess -> {
                    val intent = when (state.role) {
                        Constants.ROLE_USER -> Intent(this, UserMainActivity::class.java)
                        Constants.ROLE_OWNER -> Intent(this, OwnerMainActivity::class.java)
                        Constants.ROLE_ADMIN -> Intent(this, AdminMainActivity::class.java)
                        else -> null
                    }
                    intent?.let { startActivity(it); finish() }
                }
                is AuthViewModel.AuthState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}