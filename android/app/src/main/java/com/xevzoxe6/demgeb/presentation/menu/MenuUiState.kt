package com.xevzoxe6.demgeb.presentation.menu

data class MenuUiState(
    val bestExtractionMs: Long = 0L,
    val bestCleanLocks: Int = 0,
    val runsCompleted: Int = 0
) {
    val showStats: Boolean
        get() = bestExtractionMs > 0L && bestCleanLocks > 0
}
