package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LoginUiEvent {
    data object NavigateToHome : LoginUiEvent
    data class ShowToast(val message: String) : LoginUiEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val eventChannel = Channel<LoginUiEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    private val _isInputValid = MutableLiveData(false)
    val isInputValid: LiveData<Boolean> = _isInputValid

    private val _isEmailPatternValid = MutableLiveData(true)
    val isEmailPatternValid: LiveData<Boolean> = _isEmailPatternValid

    fun onInputChanged(email: String, pass: String) {
        val emailValid = isEmailValidFormat(email)
        _isEmailPatternValid.value = email.isEmpty() || emailValid
        _isInputValid.value = email.isNotBlank() && pass.isNotBlank() && emailValid
    }

    private fun isEmailValidFormat(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank() || !isEmailValidFormat(email)) {
            emit(LoginUiEvent.ShowToast("Login incorrecto"))
            return
        }

        viewModelScope.launch {
            val result = authRepository.login(email, pass)
            if (result.isSuccess) {
                emit(LoginUiEvent.NavigateToHome)
            } else {
                emit(LoginUiEvent.ShowToast("Login incorrecto"))
            }
        }
    }

    fun register(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank() || !isEmailValidFormat(email)) {
            emit(LoginUiEvent.ShowToast("Error en el registro"))
            return
        }

        viewModelScope.launch {
            val result = authRepository.register(email, pass)
            if (result.isSuccess) {
                emit(LoginUiEvent.NavigateToHome)
            } else {
                emit(LoginUiEvent.ShowToast("Error en el registro"))
            }
        }
    }

    private fun emit(event: LoginUiEvent) {
        viewModelScope.launch { eventChannel.send(event) }
    }
}
