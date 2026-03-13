package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.data.Theme
import com.example.centinel.data.local.entity.UserPreference
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.util.IdGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject
const val TEMP_USER_ID = 1L

data class UserState(

    // Content state
    val nickname: String = "Anon",
    val preferences: UserPreference? = null,

    // Process state
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")

    private val _state = MutableStateFlow(UserState())
    val state: StateFlow<UserState> = _state.asStateFlow()

    private inline fun update(block: UserState.() -> UserState) {
        _state.update { it.block() }
    }

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            userRepository.getPreferences(userId)
                .collect { prefs ->

                    update {
                        copy(
                            preferences = prefs,
                            nickname = prefs?.nickname?.takeIf { it.isNotBlank() } ?: "Anon",
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun updateNickname(newName: String) {
        viewModelScope.launch {

            update { copy(isSaving = true) }

            val trimmedName = newName.trim()

            val currentPrefs = state.value.preferences

            val updatedPrefs =
                currentPrefs?.copy(nickname = trimmedName)
                    ?: UserPreference(
                        userId = userId,
                        nickname = newName,
                        theme = Theme.SYSTEM,
                        defaultWalletId = null,
                        currency = "PHP"
                    )

            userRepository.upsertPreferences(updatedPrefs)

            update { copy(isSaving = false) }
        }
    }

    fun getGreeting(): String {
        val hour = LocalTime.now().hour

        return when (hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

}