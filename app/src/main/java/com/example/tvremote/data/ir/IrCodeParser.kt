package com.example.tvremote.data.ir

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IrCodeParser @Inject constructor() {

    fun parseHexCode(hexCode: String): IntArray? {
        return try {
            val cleanHex = hexCode.trim().removePrefix("0x").removePrefix("0X")
            val bytes = cleanHex.chunked(4).map { it.toInt(16) }
            bytes.toIntArray()
        } catch (e: Exception) {
            null
        }
    }

    fun parseProntoCode(prontoCode: String): ProntoResult? {
        return try {
            val parts = prontoCode.trim().split("\\s+".toRegex())
            if (parts.size < 4) return null

            val values = parts.map { it.toInt(16) }

            val preamble = values[0]
            if (preamble != 0x0000) return null

            val frequencyCode = values[1]
            val frequency = if (frequencyCode > 0) {
                (1_000_000 / (frequencyCode * 0.241246)).toInt()
            } else {
                IrTransmitter.DEFAULT_FREQUENCY
            }

            val burstPair1Count = values[2]
            val burstPair2Count = values[3]

            val dataStart = 4
            val pattern = mutableListOf<Int>()

            val totalBurstPairs = burstPair1Count + burstPair2Count
            val expectedDataSize = totalBurstPairs * 2

            if (values.size < dataStart + expectedDataSize) return null

            for (i in 0 until expectedDataSize) {
                val pulseWidth = values[dataStart + i]
                val microSeconds = (pulseWidth * 1_000_000) / frequency
                pattern.add(microSeconds)
            }

            ProntoResult(frequency, pattern.toIntArray())
        } catch (e: Exception) {
            null
        }
    }

    fun parseRawPattern(rawPattern: String): IntArray? {
        return try {
            val cleanPattern = rawPattern.trim()
                .removePrefix("[")
                .removeSuffix("]")

            val values = cleanPattern.split("[,\\s]+".toRegex())
                .filter { it.isNotBlank() }
                .map { it.trim().toInt() }

            if (values.isEmpty() || values.any { it <= 0 }) {
                return null
            }

            values.toIntArray()
        } catch (e: Exception) {
            null
        }
    }

    data class ProntoResult(
        val frequency: Int,
        val pattern: IntArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false
            other as ProntoResult
            return frequency == other.frequency && pattern.contentEquals(other.pattern)
        }

        override fun hashCode(): Int {
            var result = frequency
            result = 31 * result + pattern.contentHashCode()
            return result
        }
    }
}
