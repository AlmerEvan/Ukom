package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.RegisterCinemaOwnerRequest
import com.example.filmversefe.data.repository.AuthRepository
import com.example.filmversefe.data.repository.AuthResult
import com.example.filmversefe.ui.utils.Validators
import kotlinx.coroutines.launch

class RegisterCinemaOwnerViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterCinemaOwnerViewModel::class.java)) {
            return RegisterCinemaOwnerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

class RegisterCinemaOwnerViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    val requiresCaptcha: Boolean
        get() = repository.requiresCaptcha

    var ownerName by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var passwordConfirmation by mutableStateOf("")
        private set

    var cinemaName by mutableStateOf("")
        private set

    var address by mutableStateOf("")
        private set

    var city by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSuccess by mutableStateOf(false)
        private set

    fun onOwnerNameChange(value: String) {
        ownerName = value
        errorMessage = null
    }

    fun onEmailChange(value: String) {
        email = value
        errorMessage = null
    }

    fun onPasswordChange(value: String) {
        password = value
        errorMessage = null
    }

    fun onPasswordConfirmationChange(value: String) {
        passwordConfirmation = value
        errorMessage = null
    }

    fun onCinemaNameChange(value: String) {
        cinemaName = value
        errorMessage = null
    }

    fun onAddressChange(value: String) {
        address = value
        errorMessage = null
    }

    fun onCityChange(value: String) {
        city = value
        errorMessage = null
    }

    fun onPhoneChange(value: String) {
        phone = value
        errorMessage = null
    }

    fun clearError() {
        errorMessage = null
    }

    fun submit(captchaToken: String): Boolean {
        if (requiresCaptcha && captchaToken.isBlank()) {
            errorMessage = "Complete the CAPTCHA verification first."
            return false
        }

        val trimmedName = ownerName.trim()
        val trimmedEmail = email.trim()
        val trimmedCinemaName = cinemaName.trim()
        val trimmedAddress = address.trim()
        val trimmedCity = city.trim()
        val trimmedPhone = phone.trim()

        // Nama pemilik: tidak boleh angka, simbol, atau emoji.
        Validators.nameProblem(trimmedName)?.let { problem ->
            errorMessage = "Cannot continue: $problem"
            return false
        }

        Validators.emailProblem(trimmedEmail)?.let { problem ->
            errorMessage = "Cannot continue: $problem"
            return false
        }

        // Password: minimal 6 karakter serta gabungan huruf, angka, dan simbol.
        Validators.passwordProblem(password)?.let { problem ->
            errorMessage = "Cannot continue: $problem"
            return false
        }

        if (password != passwordConfirmation) {
            errorMessage = "Cannot continue: password confirmation does not match"
            return false
        }

        if (trimmedCinemaName.isEmpty()) {
            errorMessage = "Cannot continue: cinema name cannot be empty"
            return false
        }

        if (trimmedAddress.isEmpty()) {
            errorMessage = "Cannot continue: cinema address cannot be empty"
            return false
        }

        Validators.nameProblem(trimmedCity)?.let { problem ->
            errorMessage = "Cannot continue: city $problem"
            return false
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val request = RegisterCinemaOwnerRequest(
                name = trimmedName,
                email = trimmedEmail,
                password = password,
                passwordConfirmation = passwordConfirmation,
                cinemaName = trimmedCinemaName,
                address = trimmedAddress,
                city = trimmedCity,
                phone = trimmedPhone.ifEmpty { null },
                captchaToken = captchaToken
            )

            try {
                when (val result = repository.registerCinemaOwner(request)) {
                    is AuthResult.OtpRequired -> {
                        errorMessage = result.message
                    }
                    is AuthResult.Success -> {
                        isSuccess = true
                    }
                    is AuthResult.Failure -> {
                        errorMessage = result.message
                    }
                    is AuthResult.OtpSent -> {
                        // Tidak digunakan pada alur registrasi cinema owner
                        isSuccess = true
                    }
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Registration failed"
            } finally {
                isLoading = false
            }
        }
        return true
    }
}
