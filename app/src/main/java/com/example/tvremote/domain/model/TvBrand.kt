package com.example.tvremote.domain.model

data class TvBrand(
    val id: String,
    val name: String,
    val logoResName: String? = null,
    val isPriority: Boolean = false
)

object TvBrands {
    val SAMSUNG = TvBrand(
        id = "samsung",
        name = "Samsung",
        logoResName = "ic_samsung",
        isPriority = true
    )

    val LG = TvBrand(
        id = "lg",
        name = "LG",
        logoResName = "ic_lg"
    )

    val SONY = TvBrand(
        id = "sony",
        name = "Sony",
        logoResName = "ic_sony"
    )

    val VIZIO = TvBrand(
        id = "vizio",
        name = "Vizio",
        logoResName = "ic_vizio"
    )

    val PANASONIC = TvBrand(
        id = "panasonic",
        name = "Panasonic",
        logoResName = "ic_panasonic"
    )

    val TCL = TvBrand(
        id = "tcl",
        name = "TCL",
        logoResName = "ic_tcl"
    )

    val HISENSE = TvBrand(
        id = "hisense",
        name = "Hisense",
        logoResName = "ic_hisense"
    )

    val SHARP = TvBrand(
        id = "sharp",
        name = "Sharp",
        logoResName = "ic_sharp"
    )

    val TOSHIBA = TvBrand(
        id = "toshiba",
        name = "Toshiba",
        logoResName = "ic_toshiba"
    )

    val PHILIPS = TvBrand(
        id = "philips",
        name = "Philips",
        logoResName = "ic_philips"
    )

    val ALL = listOf(
        SAMSUNG,
        LG,
        SONY,
        VIZIO,
        PANASONIC,
        TCL,
        HISENSE,
        SHARP,
        TOSHIBA,
        PHILIPS
    ).sortedByDescending { it.isPriority }
}
