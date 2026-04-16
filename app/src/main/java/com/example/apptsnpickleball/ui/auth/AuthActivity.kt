package com.example.apptsnpickleball.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.apptsnpickleball.data.model.User
import com.example.apptsnpickleball.databinding.ActivityAuthBinding
import com.example.apptsnpickleball.ui.role_admin.AdminMainActivity
import com.example.apptsnpickleball.ui.role_owner.OwnerMainActivity
import com.example.apptsnpickleball.ui.role_user.UserMainActivity
import com.example.apptsnpickleball.utils.Constants

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- CHUYỂN TAB ---
        binding.tvTabLogin.setOnClickListener { showLogin() }
        binding.tvTabSignUp.setOnClickListener { showSignUp() }

        // --- XỬ LÝ ĐĂNG NHẬP ---
        binding.btnLogin.setOnClickListener {
            val email = binding.edtEmailLogin.text.toString().trim()
            val pass = binding.edtPassLogin.text.toString().trim()
            if (email.isNotEmpty() && pass.isNotEmpty()) {
                viewModel.signIn(email, pass)
            } else {
                Toast.makeText(this, "Please fill all login fields", Toast.LENGTH_SHORT).show()
            }
        }

        // --- XỬ LÝ ĐĂNG KÝ ---
        binding.btnRegister.setOnClickListener {
            val name = binding.edtFullNameReg.text.toString().trim()
            val email = binding.edtEmailReg.text.toString().trim()
            val phone = binding.edtPhoneReg.text.toString().trim()
            val pass = binding.edtPassReg.text.toString().trim()
            val confirmPass = binding.edtConfirmPassReg.text.toString().trim()
            val role = if (binding.rbOwner.isChecked) Constants.ROLE_OWNER else Constants.ROLE_USER

            // 1. Kiểm tra trống
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. KIỂM TRA LOGIC SỐ ĐIỆN THOẠI
            if (!isValidVietnamesePhoneNumber(phone)) {
                binding.edtPhoneReg.error = "Số điện thoại không đúng định dạng (VD: 0912345678)"
                return@setOnClickListener
            }

            // 3. Kiểm tra mật khẩu (độ dài và khớp nhau)
            if (pass.length < 6) {
                binding.edtPassReg.error = "Mật khẩu tối thiểu 6 ký tự"
                return@setOnClickListener
            }
            if (pass != confirmPass) {
                binding.edtConfirmPassReg.error = "Mật khẩu xác nhận không khớp"
                return@setOnClickListener
            }

            // 4. Mọi thứ OK -> Gửi dữ liệu
            val user = User(fullName = name, email = email, phoneNumber = phone, role = role)
            viewModel.signUp(user, pass)
        }

        observeViewModel()
    }
    private fun clearRegisterFields() {
        binding.edtFullNameReg.text.clear()
        binding.edtEmailReg.text.clear()
        binding.edtPhoneReg.text.clear()
        binding.edtPassReg.text.clear()
        binding.edtConfirmPassReg.text.clear()
    }

    private fun observeViewModel() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Loading -> {
                    // 1. Hiện ProgressBar và làm mờ/vô hiệu hóa nút bấm để tránh bấm đè
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.btnRegister.isEnabled = false
                }

                is AuthViewModel.AuthState.RegisterSuccess -> {
                    // 2. Ẩn ProgressBar
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true

                    Toast.makeText(this, "Đăng ký thành công! Mời bạn đăng nhập.", Toast.LENGTH_SHORT).show()

                    // 3. Tự động chuyển về trang Đăng nhập
                    showLogin()

                    // Xóa trắng các ô nhập liệu sau khi đăng ký xong (tùy chọn)
                    clearRegisterFields()
                }

                is AuthViewModel.AuthState.LoginSuccess -> {
                    binding.progressBar.visibility = View.GONE
                    handleNavigation(state.role)
                }

                is AuthViewModel.AuthState.Error -> {
                    // 4. Khi lỗi cũng phải ẩn ProgressBar và cho phép bấm lại
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(this, "Lỗi: ${state.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handleNavigation(role: Int?) {
        val intent = when (role) {
            Constants.ROLE_USER -> Intent(this, UserMainActivity::class.java)
            Constants.ROLE_OWNER -> Intent(this, OwnerMainActivity::class.java)
            Constants.ROLE_ADMIN -> Intent(this, AdminMainActivity::class.java)
            else -> null
        }
        intent?.let {
            startActivity(it)
            finish()
        }
    }

    private fun showLogin() {
        binding.loginContainer.visibility = View.VISIBLE
        binding.signUpContainer.visibility = View.GONE
        binding.tvTabLogin.setTextColor(getColor(android.R.color.black))
        binding.tvTabSignUp.setTextColor(getColor(android.R.color.darker_gray))
        binding.tabIndicator.animate().x(0f).setDuration(250).start()
    }

    private fun showSignUp() {
        binding.loginContainer.visibility = View.GONE
        binding.signUpContainer.visibility = View.VISIBLE
        binding.tvTabLogin.setTextColor(getColor(android.R.color.darker_gray))
        binding.tvTabSignUp.setTextColor(getColor(android.R.color.black))
        val width = binding.tabBar.width / 2
        binding.tabIndicator.animate().x(width.toFloat()).setDuration(250).start()
    }
    private fun isValidVietnamesePhoneNumber(phone: String): Boolean {
        // Regex cho số điện thoại VN: Bắt đầu bằng 0 hoặc +84, theo sau là 9 chữ số
        val phoneRegex = "^(0|\\+84)[3|5|7|8|9][0-9]{8}$"
        return phone.matches(phoneRegex.toRegex())
    }
}