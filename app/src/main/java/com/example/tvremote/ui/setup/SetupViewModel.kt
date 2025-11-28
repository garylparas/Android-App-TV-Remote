package com.example.tvremote.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvremote.domain.model.IrCodeSet
import com.example.tvremote.domain.model.TvBrand
import com.example.tvremote.domain.usecase.GetBrandsUseCase
import com.example.tvremote.domain.usecase.ManageDeviceUseCase
import com.example.tvremote.domain.usecase.TransmitIrCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SetupUiState(
    val brands: List<TvBrand> = emptyList(),
    val selectedBrand: TvBrand? = null,
    val codeSets: List<IrCodeSet> = emptyList(),
    val selectedCodeSet: IrCodeSet? = null,
    val deviceName: String = "",
    val isLoading: Boolean = false,
    val hasIrBlaster: Boolean = true,
    val errorMessage: String? = null,
    val setupComplete: Boolean = false,
    val hasExistingDevice: Boolean = false
)

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val getBrandsUseCase: GetBrandsUseCase,
    private val manageDeviceUseCase: ManageDeviceUseCase,
    private val transmitIrCodeUseCase: TransmitIrCodeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    init {
        checkIrBlaster()
        loadBrands()
        checkExistingDevice()
    }

    private fun checkIrBlaster() {
        val hasIr = transmitIrCodeUseCase.hasIrBlaster()
        _uiState.update { it.copy(hasIrBlaster = hasIr) }
    }

    private fun loadBrands() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val brands = getBrandsUseCase().first()
                _uiState.update { it.copy(brands = brands, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to load brands: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun checkExistingDevice() {
        viewModelScope.launch {
            val device = manageDeviceUseCase.getActiveDevice().first()
            _uiState.update { it.copy(hasExistingDevice = device != null) }
        }
    }

    fun selectBrand(brand: TvBrand) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedBrand = brand,
                    deviceName = "${brand.name} TV",
                    isLoading = true
                )
            }
            try {
                val codeSets = manageDeviceUseCase.getCodeSetsForBrand(brand.id)
                val defaultCodeSet = codeSets.firstOrNull()
                _uiState.update {
                    it.copy(
                        codeSets = codeSets,
                        selectedCodeSet = defaultCodeSet,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to load code sets: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun selectCodeSet(codeSet: IrCodeSet) {
        _uiState.update { it.copy(selectedCodeSet = codeSet) }
    }

    fun updateDeviceName(name: String) {
        _uiState.update { it.copy(deviceName = name) }
    }

    fun saveDevice() {
        val state = _uiState.value
        val brand = state.selectedBrand ?: return
        val codeSet = state.selectedCodeSet ?: return
        val name = state.deviceName.takeIf { it.isNotBlank() } ?: "${brand.name} TV"

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                manageDeviceUseCase.addDevice(
                    name = name,
                    brand = brand,
                    codeSetId = codeSet.codeSetId,
                    setAsActive = true
                )
                _uiState.update { it.copy(setupComplete = true, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "Failed to save device: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun skipSetup() {
        _uiState.update { it.copy(setupComplete = true) }
    }
}
