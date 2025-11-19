package com.elder.perfilapp.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import data.ApiClient
import com.elder.perfilapp.data.Repository
import com.elder.perfilapp.data.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(app: Application): AndroidViewModel(app) {
    private val repo = Repository(app, ApiClient.api)
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _user = MutableStateFlow<UserDto?>(null)
    val user = _user.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun register(name: String, age: Int, email: String, pass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repo.register(name, age, email, pass)
                onDone()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun login(email: String, pass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                repo.login(email, pass)
                _user.value = repo.me()
                onDone()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}