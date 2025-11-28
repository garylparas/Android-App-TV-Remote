package com.example.tvremote.domain.usecase

import com.example.tvremote.data.ir.IrTransmitResult
import com.example.tvremote.data.ir.IrTransmitter
import com.example.tvremote.domain.model.RemoteButton
import com.example.tvremote.domain.repository.DeviceRepository
import com.example.tvremote.domain.repository.IrCodeRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class TransmitIrCodeUseCase @Inject constructor(
    private val irTransmitter: IrTransmitter,
    private val irCodeRepository: IrCodeRepository,
    private val deviceRepository: DeviceRepository
) {
    suspend operator fun invoke(button: RemoteButton): IrTransmitResult {
        val activeDevice = deviceRepository.getActiveDevice().first()
            ?: return IrTransmitResult.Error("No active device configured")

        val irCode = irCodeRepository.getCode(
            brandId = activeDevice.brand.id,
            codeSetId = activeDevice.codeSetId,
            button = button
        ) ?: return IrTransmitResult.Error("IR code not found for ${button.displayName}")

        return irTransmitter.transmit(irCode.frequency, irCode.pattern)
    }

    fun hasIrBlaster(): Boolean = irTransmitter.hasIrBlaster()
}
