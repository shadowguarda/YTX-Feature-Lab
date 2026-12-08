package com.tensei.ytxtube

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Video lock: while it is on, every touch on the video is ignored (no seek, no pause, no
 * brightness / volume swipes, no zoom, no controls), so a pocket, a child or a stray palm cannot
 * disturb playback. Tapping the video only shows a small lock badge for a moment; pressing and
 * holding that badge unlocks. The lock is for the current session only and is never saved.
 */
object VideoLock {
    /** How long the lock badge stays on screen after a tap. */
    const val HintMs = 2_500L

    var locked by mutableStateOf(false)
        private set

    var hintVisible by mutableStateOf(false)
        private set

    /** Changes on every request to show the badge, so the hide timer restarts. */
    var hintToken by mutableIntStateOf(0)
        private set

    fun lock() {
        locked = true
        showHint()
    }

    fun unlock() {
        locked = false
        hintVisible = false
    }

    fun toggle() {
        if (locked) unlock() else lock()
    }

    fun showHint() {
        hintVisible = true
        hintToken++
    }

    fun hideHint() {
        hintVisible = false
    }
}

/** The small "lock" button shown with the player controls. */
@Composable
fun BoxScope.VideoLockButton(modifier: Modifier = Modifier, onLock: () -> Unit) {
    Box(
        modifier
            .align(Alignment.CenterStart)
            .size(38.dp)
            .pressable(onClick = onLock)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.LockOpen, "Lock controls", tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/**
 * Drawn while the video is locked. Shows nothing until the video is tapped, then a lock badge
 * that unlocks on a long press.
 */
@Composable
fun BoxScope.VideoLockOverlay(modifier: Modifier = Modifier, onUnlocked: () -> Unit = {}) {
    val shown = VideoLock.hintVisible
    val token = VideoLock.hintToken
    LaunchedEffect(shown, token) {
        if (shown) {
            delay(VideoLock.HintMs)
            VideoLock.hideHint()
        }
    }
    val fade by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(200),
        label = "videoLockFade",
    )
    if (fade <= 0.01f) return
    Column(
        modifier
            .align(Alignment.CenterStart)
            .graphicsLayer { alpha = fade },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { VideoLock.showHint() },
                        onLongPress = {
                            VideoLock.unlock()
                            onUnlocked()
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Lock, "Locked. Press and hold to unlock", tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Hold to unlock",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .then(Modifier.size(width = 96.dp, height = 22.dp)),
        )
    }
}
