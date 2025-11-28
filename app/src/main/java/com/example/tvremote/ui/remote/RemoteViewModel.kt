package com.example.tvremote.ui.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvremote.data.ir.IrTransmitResult
import com.example.tvremote.domain.model.DeviceConfig
import com.example.tvremote.domain.model.RemoteButton
import com.example.tvremote.domain.usecase.ManageDeviceUseCase
import com.example.tvremote.domain.usecase.TransmitIrCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RemoteUiState(
    val activeDevice: DeviceConfig? = null,
    val lastPressedButton: RemoteButton? = null,
    val isTransmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class RemoteViewModel @Inject constructor(
    private val transmitIrCodeUseCase: TransmitIrCodeUseCase,
    private val manageDeviceUseCase: ManageDeviceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemoteUiState())
    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    init {
        observeActiveDevice()
    }

    private fun observeActiveDevice() {
        viewModelScope.launch {
            manageDeviceUseCase.getActiveDevice().collect { device ->
                _uiState.update { it.copy(activeDevice = device) }
            }
        }
    }

    fun pressButton(button: RemoteButton) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lastPressedButton = button,
                    isTransmitting = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            when (val result = transmitIrCodeUseCase(button)) {
                is IrTransmitResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isTransmitting = false,
                            successMessage = "${button.displayName} sent"
                        )
                    }
                }
                is IrTransmitResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isTransmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
                is IrTransmitResult.NoIrBlaster -> {
                    _uiState.update {
                        it.copy(
                            isTransmitting = false,
                            errorMessage = "No IR blaster available"
                        )
                    }
                }
            }
        }
    }

    fun dismissMessage() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null)
        }
    }
}
