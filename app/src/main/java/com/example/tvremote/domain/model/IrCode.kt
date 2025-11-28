package com.example.tvremote.domain.model

data class IrCode(
    val button: RemoteButton,
    val frequency: Int,
    val pattern: IntArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as IrCode
        return button == other.button &&
                frequency == other.frequency &&
                pattern.contentEquals(other.pattern)
    }

    override fun hashCode(): Int {
        var result = button.hashCode()
        result = 31 * result + frequency
        result = 31 * result + pattern.contentHashCode()
        return result
    }
}

data class IrCodeSet(
    val brandId: String,
    val brandName: String,
    val codeSetId: String,
    val codeSetName: String,
    val codes: Map<RemoteButton, IrCode>
)

data class DeviceConfig(
    val id: String,
    val name: String,
    val brand: TvBrand,
    val codeSetId: String,
    val isActive: Boolean = false
)
