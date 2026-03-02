package com.slatex.pos.data.managers

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object AutoLockManager {
    private var timerJob: Job? = null
    private const val TIMEOUT_MS = 60_000L //60 Seconds

    fun startUserSession(scope: CoroutineScope, onTimeout: () -> Unit) {
        cancelSession()
        timerJob = scope.launch {
            delay(TIMEOUT_MS)
            onTimeout()
        }
    }

    fun cancelSession() {
        timerJob?.cancel()
        timerJob = null
    }

    fun resetUserSession(scope: CoroutineScope, onTimeout: () -> Unit) {
        startUserSession(scope, onTimeout)
    }
}