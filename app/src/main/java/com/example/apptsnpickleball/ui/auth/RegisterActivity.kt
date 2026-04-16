package com.example.apptsnpickleball.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.apptsnpickleball.data.model.User
import com.example.apptsnpickleball.databinding.ActivityRegisterBinding
import com.example.apptsnpickleball.utils.Constants

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val name = binding.edtFullName.text.toString().trim()
            val email = binding.edtEmail.text.toString().trim()
            val pass = binding.edtPassword.text.toString().trim()

            // Lấy vai trò từ RadioGroup (Chỉ có User hoặc Owner)
            val role = if (binding.rbOwner.isChecked) Constants.ROLE_OWNER else Constants.ROLE_USER

            if (name.isNotEmpty() && email.isNotEmpty() && pass.isNotEmpty()) {
                val userModel = User(fullName = name, email = email, role = role)
                viewModel.signUp(userModel, pass)
            } else {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }

        // Lắng nghe kết quả từ ViewModel
        viewModel.registerStatus.observe(this) { result ->
            val (success, error) = result
            if (success) {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                finish() // Đóng màn hình quay lại Login
            } else {
                Toast.makeText(this, "Lỗi: $error", Toast.LENGTH_LONG).show()
            }
        }
    }
}