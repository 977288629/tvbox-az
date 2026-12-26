package com.github.avbox.osc.ui.components

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GlassScrollIdleDelayMs = 90L
private const val GlassRecordIntervalMs = 96L

object GlassScrollGate {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeUntil = 0L
    private var active by mutableStateOf(false)
    private var redrawTick by mutableIntStateOf(0)

    val isActive: Boolean
        get() = active

    val redrawKey: Int
        get() = redrawTick

    val connection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            touch()
            return Offset.Zero
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            touch()
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            touch()
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            touch()
            return Velocity.Zero
        }
    }

    fun touch() {
        activeUntil = SystemClock.uptimeMillis() + GlassScrollIdleDelayMs
        if (!active) {
            active = true
            scope.launch {
                while (active) {
                    val remain = activeUntil - SystemClock.uptimeMillis()
                    if (remain <= 0L) {
                        active = false
                        redrawTick++
                        delay(24L)
                        redrawTick++
                    } else {
                        delay(minOf(remain, 24L))
                    }
                }
            }
        }
    }
}

fun Modifier.glassRedrawOnScrollEnd(): Modifier = drawWithContent {
    GlassScrollGate.redrawKey
    drawContent()
}

class GlassBackdropThrottle {
    private var lastWindow = -1L

    fun shouldPause(): Boolean {
        if (!GlassScrollGate.isActive) {
            lastWindow = -1L
            return false
        }
        val window = SystemClock.uptimeMillis() / GlassRecordIntervalMs
        if (window == lastWindow) return true
        lastWindow = window
        return false
    }
}