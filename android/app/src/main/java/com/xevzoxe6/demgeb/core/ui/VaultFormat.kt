package com.xevzoxe6.demgeb.core.ui

object VaultFormat {

    fun minutes(milliseconds: Long): Int = (milliseconds / 60000L).toInt()

    fun seconds(milliseconds: Long): Int = ((milliseconds % 60000L) / 1000L).toInt()

    fun percent(value: Float): Int = (value.coerceIn(0f, 1f) * 100f).toInt()
}
