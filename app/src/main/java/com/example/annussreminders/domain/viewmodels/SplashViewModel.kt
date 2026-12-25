package com.example.annussreminders.domain.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.annussreminders.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Initial : SplashDestination
    data object Hub : SplashDestination
    data object Login : SplashDestination
}

class SplashViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Initial)
    val destination: StateFlow<SplashDestination> = _destination.asStateFlow()

    fun checkAuthState(minDelayMs: Long = 3500L) {
        viewModelScope.launch {
            delay(minDelayMs)
            val isSessionValid = try {
                authRepository.checkSessionOnStartup()
            } catch (e: Exception) {
                false
            }
            if (isSessionValid) {
                _destination.value = SplashDestination.Hub
            } else {
                _destination.value = SplashDestination.Login
            }
        }
    }
}

class SplashViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SplashViewModel(authRepository) as T
    }
}
