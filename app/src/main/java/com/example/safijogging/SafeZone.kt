package com.example.safijogging

import kotlin.math.pow
import kotlin.math.sqrt
fun isInSafeZone(latitude: Double, longitude: Double): Boolean {

    val zones = listOf(
        Pair(32.2995, -9.2372),
        Pair(33.5731, -7.5898),
        Pair(34.0209, -6.8416)
    )
    for (zone in zones) {
        val distance = sqrt((latitude - zone.first).pow(2) + (longitude - zone.second).pow(2)
        )

        if (distance < 0.5) {
            return true
        }
    }
    return false
}