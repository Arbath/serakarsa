package com.teknohole.feature.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.core.common.error.AuthError
import com.teknohole.core.common.error.Error
import com.teknohole.core.common.error.NetworkError
import com.teknohole.core.common.result.Resource
import com.teknohole.core.common.utils.UiText
import com.teknohole.core.domain.model.UserStatus.ACTIVE
import com.teknohole.core.domain.model.UserStatus.BANNED
import com.teknohole.core.domain.model.UserStatus.INACTIVE
import com.teknohole.core.domain.usecase.user.GetUserUseCase
import com.teknohole.designsystem.utils.asUiText
import com.teknohole.feature.auth.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<SplashState>(SplashState.Loading)
    val uiState: StateFlow<SplashState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        observeUserState()
        refreshUser()
    }

    private fun observeUserState() = viewModelScope.launch {
        getUserUseCase.userState.collect { result ->
            when (result) {
                null -> {
                    _uiState.value = SplashState.Loading
                }

                Resource.Loading -> {
                    _uiState.value = SplashState.Loading
                }

                is Resource.Success -> {
                    when (result.data.status) {
                        ACTIVE -> {
                            _uiState.value = SplashState.GoToHome
                        }

                        INACTIVE -> _uiState.value = SplashState.GoToLogin(
                            message = UiText.StringResource(R.string.auth_error_account_status_inactive)
                        )

                        BANNED -> _uiState.value = SplashState.GoToLogin(
                            message = UiText.StringResource(R.string.auth_error_account_status_banned)
                        )
                    }

                }

                is Resource.Error -> {
                    _uiState.value = if (isAuthenticationError(result.error)) {
                        SplashState.GoToLogin(
                            message = result.error.asUiText()
                        )
                    } else {
                        SplashState.Error(
                            message = result.error.asUiText()
                        )
                    }
                }
            }
        }
    }

    private fun refreshUser() {
//        jangan refresh lagi ketika sudah refresh
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            try {
                getUserUseCase.refreshUser()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _uiState.value = if (e.code() == 401) {
                    SplashState.GoToLogin(
                        message = UiText.StringResource(R.string.auth_error_unauthorized)
                    )
                } else {
                    SplashState.Error(
                        message = UiText.DynamicString(
                            e.localizedMessage ?: "Terjadi kesalahan pada server"
                        )
                    )
                }
            } catch (e: IOException) {
                _uiState.value = SplashState.Error(
                    message = UiText.DynamicString(
                        e.localizedMessage
                            ?: "Tidak dapat terhubung ke server. Periksa koneksi internet dan coba lagi."
                    )
                )
            } catch (e: Exception) {
                _uiState.value = SplashState.Error(
                    message = UiText.DynamicString(
                        e.localizedMessage
                            ?: "Terjadi kesalahan tidak terduga. Silakan coba lagi nanti."
                    )
                )
            }
        }
    }

    fun retry() {
        if (refreshJob?.isActive == true) return

        _uiState.value = SplashState.Loading
        refreshUser()
    }

    private fun isAuthenticationError(error: Error): Boolean {
        return when (error) {
            NetworkError.Forbidden -> true
            NetworkError.Unauthorized -> true
            is AuthError -> true
            else -> false
        }
    }
}