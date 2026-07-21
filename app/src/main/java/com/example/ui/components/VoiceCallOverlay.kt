package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.ChakmaUserEntity
import com.example.ui.theme.*
import com.example.viewmodel.VoiceCallState

@Composable
fun VoiceCallOverlay(
    user: ChakmaUserEntity,
    callState: VoiceCallState,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    durationSeconds: Int,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit
) {
    if (callState == VoiceCallState.IDLE) return

    // Play subtle audio tone during DIALING / RINGING
    DisposableEffect(callState) {
        var toneGen: ToneGenerator? = null
        if (callState == VoiceCallState.RINGING) {
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_RING, 70)
                toneGen.startTone(ToneGenerator.TONE_SUP_RINGTONE, 800)
            } catch (_: Exception) {}
        }
        onDispose {
            try {
                toneGen?.stopTone()
                toneGen?.release()
            } catch (_: Exception) {}
        }
    }

    // Pulse animation for avatar ring
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    val formattedTimer = remember(durationSeconds) {
        val mins = durationSeconds / 60
        val secs = durationSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    Dialog(
        onDismissRequest = { /* Prevent dismiss on outside tap during active call */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DarkBackground
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                parseColorHex(user.avatarColorHex).copy(alpha = 0.3f),
                                DarkBackground,
                                DarkBackground
                            )
                        )
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Call Status Header
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 32.dp)
                    ) {
                        Text(
                            text = when (callState) {
                                VoiceCallState.DIALING -> "Dialing..."
                                VoiceCallState.RINGING -> "Ringing..."
                                VoiceCallState.CONNECTED -> formattedTimer
                                VoiceCallState.ENDED -> "Call Ended"
                                else -> ""
                            },
                            color = if (callState == VoiceCallState.CONNECTED) PrimaryPurple else SecondaryPink,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = user.fullName,
                            color = TextPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${user.village}, ${user.district}",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }

                    // Avatar with Pulsing Waveform Ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(200.dp)
                    ) {
                        if (callState == VoiceCallState.CONNECTED || callState == VoiceCallState.RINGING) {
                            Box(
                                modifier = Modifier
                                    .size(170.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(PrimaryPurple.copy(alpha = 0.25f))
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape)
                                .background(parseColorHex(user.avatarColorHex))
                                .border(3.dp, PrimaryPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.fullName.take(1).uppercase(),
                                color = Color.White,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Active Voice Waveform Visualizer
                    if (callState == VoiceCallState.CONNECTED) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(30.dp)
                        ) {
                            repeat(7) { index ->
                                val barHeight by infiniteTransition.animateFloat(
                                    initialValue = 8f,
                                    targetValue = (20..30).random().toFloat(),
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(300 + index * 80, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "Wave$index"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(barHeight.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(SecondaryPink)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(30.dp))
                    }

                    // Action Controls: Mute, Speaker, End Call
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mute Button
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (isMuted) Color.Red.copy(alpha = 0.2f) else CardBackground)
                                .testTag("call_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Mute",
                                tint = if (isMuted) Color.Red else TextPrimary
                            )
                        }

                        // End Call Button
                        FloatingActionButton(
                            onClick = onEndCall,
                            containerColor = Color(0xFFE74C3C),
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(68.dp)
                                .testTag("end_call_button")
                        ) {
                            Icon(
                                Icons.Default.CallEnd,
                                contentDescription = "End Call",
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Speaker Button
                        IconButton(
                            onClick = onToggleSpeaker,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(if (isSpeakerOn) PrimaryPurple.copy(alpha = 0.3f) else CardBackground)
                                .testTag("call_speaker_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Speaker",
                                tint = if (isSpeakerOn) PrimaryPurple else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun parseColorHex(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        PrimaryPurple
    }
}
