package com.eimsound.eimusic.util

fun Int.cycle(min: Int, max: Int): Int {
    return when {
        this > max -> min
        this < min -> max
        else -> this
    }
}