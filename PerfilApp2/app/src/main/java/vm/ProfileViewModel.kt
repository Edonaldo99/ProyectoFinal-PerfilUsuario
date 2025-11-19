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

class ProfileViewModel(app: Application): AndroidViewModel(app) {
    private val repo = Repository(app, ApiClient.api)
    private val _user = MutableStateFlow<UserDto?>(null)
    val user = _user.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _user.value = repo.me()
        }
    }

    fun update(name: String, age: Int, email: String) {
        viewModelScope.launch {
            _saving.value = true
            try {
                _user.value = repo.updateUser(name, age, email)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _saving.value = false
            }
        }
    }

    fun updatePhoto(base64: String) {
        viewModelScope.launch {
            _saving.value = true
            try {
                _user.value = repo.updatePhoto(base64)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _saving.value = false
            }
        }
    }
}