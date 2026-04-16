package com.example.apptsnpickleball.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.apptsnpickleball.data.model.User
import com.example.apptsnpickleball.data.repository.AuthRepository

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    private val _registerStatus = MutableLiveData<Pair<Boolean, String?>>()
    val registerStatus: LiveData<Pair<Boolean, String?>> = _registerStatus

    fun signUp(user: User, pass: String) {
        // BƯỚC 1: Phải báo Loading ngay khi vừa bấm nút
        _authState.value = AuthState.Loading

        repo.register(user, pass) { success, error ->
            if (success) {
                _authState.postValue(AuthState.RegisterSuccess) // Dùng postValue cho an toàn
            } else {
                _authState.postValue(AuthState.Error(error ?: "Lỗi không xác định"))
            }
        }
    }

    fun signIn(email: String, pass: String) {
        _authState.value = AuthState.Loading
        repo.login(email, pass) { role, error ->
            if (error != null) _authState.value = AuthState.Error(error)
            else _authState.value = AuthState.LoginSuccess(role)
        }
    }

    sealed class AuthState {
        object Loading : AuthState()
        object RegisterSuccess : AuthState()
        data class LoginSuccess(val role: Int?) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}