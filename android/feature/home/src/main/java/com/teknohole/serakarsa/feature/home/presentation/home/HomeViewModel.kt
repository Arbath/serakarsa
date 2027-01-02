package com.teknohole.serakarsa.feature.home.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teknohole.serakarsa.core.common.result.Resource
import com.teknohole.serakarsa.core.designsystem.utils.asUiText
import com.teknohole.serakarsa.core.domain.usecase.user.GetUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        observeUserProfile()
        fetchUserIfNotExist()
    }

    private fun observeUserProfile() = viewModelScope.launch {
        getUserUseCase.userState.collect { result ->
            when (result) {
                is Resource.Success -> _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = null,
                        profile = result.data
                    )
                }

                is Resource.Error -> _uiState.update { currentState ->
                    currentState.copy(
                        errorMessage = result.error.asUiText()
                    )
                }

                else -> Unit
            }
        }
    }

    private fun fetchUserIfNotExist() {
        if (getUserUseCase.userState.value !is Resource.Success) {
            viewModelScope.launch {
                getUserUseCase.refreshUser()
            }
        }
    }

    fun onIotDeviceClick(deviceId: String) = viewModelScope.launch {
        _uiEvent.send(HomeUiEvent.NavigateToDetailIot(deviceId))
    }
}
