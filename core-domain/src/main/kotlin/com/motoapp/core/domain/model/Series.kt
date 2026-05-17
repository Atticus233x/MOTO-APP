package com.motoapp.core.domain.model

object Series {
    const val F1 = "F1"
    const val F2 = "F2"
    const val F3 = "F3"
    const val MOTOGP = "MOTOGP"
    const val MOTO2 = "MOTO2"
    const val MOTO3 = "MOTO3"
    const val WEC = "WEC"
    const val IMSA = "IMSA"
    const val INDYCAR = "INDYCAR"
    const val NASCAR = "NASCAR"

    val all: List<String> = listOf(F1, F2, F3, MOTOGP, MOTO2, MOTO3, WEC, IMSA, INDYCAR, NASCAR)
}
