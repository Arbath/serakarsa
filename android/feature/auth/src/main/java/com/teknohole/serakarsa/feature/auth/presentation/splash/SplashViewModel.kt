package com.teknohole.serakarsa.feature.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.error.AuthError
import com.teknohole.serakarsa.core.common.error.Error
import com.teknohole.serakarsa.core.common.error.NetworkError
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.common.utils.UiText
import com.teknohole.serakarsa.core.domain.model.UserStatus.ACTIVE
import com.teknohole.serakarsa.core.domain.model.UserStatus.BANNED
import com.teknohole.serakarsa.core.domain.model.UserStatus.INACTIVE
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.feature.auth.R
import com.teknohole.serakarsa.core.datastore.AuthPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val authPreferences: AuthPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow<SplashState>(SplashState.Loading)
    val uiState: StateFlow<SplashState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        refreshUser()
    }

    fun retry() {
        val error = _uiState.value as? SplashState.Error ?: return
        if (refreshJob?.isActive == true) return
        _uiState.value = error.copy(isRetrying = true)
        refreshUser()
    }

    private fun refreshUser() {
        refreshJob = viewModelScope.launch {
            _uiState.value = try {
                withTimeoutOrNull(10_000L) {
                    if (authPreferences.getAccessToken().first().isNullOrBlank() &&
                        authPreferences.getRefreshToken().first().isNullOrBlank()
                    ) {
                        return@withTimeoutOrNull SplashState.GoToLogin(
                            UiText.StringResource(R.string.auth_error_unauthorized)
                        )
                    }
                    getUserUseCase.refreshUser()
                    // Only the startup request determines the initial navigation graph.
                    when (val result = getUserUseCase.userState.value) {
                        is Resource.Success -> when (result.data.status) {
                            ACTIVE -> SplashState.GoToHome
                            INACTIVE -> SplashState.GoToLogin(
                                UiText.StringResource(R.string.auth_error_account_status_inactive)
                            )
                            BANNED -> SplashState.GoToLogin(
                                UiText.StringResource(R.string.auth_error_account_status_banned)
                            )
                        }
                        is Resource.Error -> if (isAuthenticationError(result.error)) {
                            SplashState.GoToLogin(result.error.asUiText())
                        } else {
                            SplashState.Error(result.error.asUiText())
                        }
                        null, Resource.Loading -> null
                    }
                } ?: SplashState.Error(UiText.StringResource(R.string.auth_session_timeout))
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                if (e.code() == 401 || e.code() == 403) {
                    SplashState.GoToLogin(UiText.StringResource(R.string.auth_error_unauthorized))
                } else {
                    SplashState.Error(UiText.StringResource(R.string.auth_session_failed))
                }
            } catch (e: IOException) {
                SplashState.Error(UiText.StringResource(R.string.auth_session_timeout))
            } catch (e: Exception) {
                SplashState.Error(UiText.StringResource(R.string.auth_session_failed))
            }
        }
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