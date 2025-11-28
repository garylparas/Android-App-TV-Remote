package com.example.tvremote.data.ir

import android.content.Context
import android.hardware.ConsumerIrManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class IrTransmitResult {
    data object Success : IrTransmitResult()
    data class Error(val message: String) : IrTransmitResult()
    data object NoIrBlaster : IrTransmitResult()
}

@Singleton
class IrTransmitter @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val irManager: ConsumerIrManager? by lazy {
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    }

    fun hasIrBlaster(): Boolean {
        return irManager?.hasIrEmitter() == true
    }

    fun getCarrierFrequencies(): List<ConsumerIrManager.CarrierFrequencyRange> {
        return irManager?.carrierFrequencies?.toList() ?: emptyList()
    }

    fun transmit(frequencyHz: Int, pattern: IntArray): IrTransmitResult {
        val manager = irManager ?: return IrTransmitResult.NoIrBlaster

        if (!manager.hasIrEmitter()) {
            return IrTransmitResult.NoIrBlaster
        }

        return try {
            if (!isValidPattern(pattern)) {
                return IrTransmitResult.Error("Invalid IR pattern")
            }

            if (!isValidFrequency(frequencyHz)) {
                return IrTransmitResult.Error("Invalid frequency: $frequencyHz Hz")
            }

            manager.transmit(frequencyHz, pattern)
            IrTransmitResult.Success
        } catch (e: Exception) {
            IrTransmitResult.Error(e.message ?: "Unknown error during IR transmission")
        }
    }

    private fun isValidPattern(pattern: IntArray): Boolean {
        if (pattern.isEmpty()) return false
        if (pattern.size < 2) return false
        return pattern.all { it > 0 }
    }

    private fun isValidFrequency(frequency: Int): Boolean {
        return frequency in MIN_FREQUENCY..MAX_FREQUENCY
    }

    companion object {
        const val MIN_FREQUENCY = 30_000
        const val MAX_FREQUENCY = 60_000
        const val DEFAULT_FREQUENCY = 38_000
    }
}
