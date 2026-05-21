package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Recording
import com.example.ui.components.CustomIcons
import java.io.File
import kotlin.math.sin

// Format duration helper (e.g. 05:23)
fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val hr = totalSec / 3600
    val min = (totalSec % 3600) / 60
    val sec = totalSec % 60
    return if (hr > 0) {
        String.format("%02d:%02d:%02d", hr, min, sec)
    } else {
        String.format("%02d:%02d", min, sec)
    }
}

// Format date helper
fun formatDateTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MMM dd, yyyy • hh:mm a", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRecorderApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val recordings by viewModel.allRecordings.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val activeRecDurationMs by viewModel.activeRecordingDurationMs.collectAsStateWithLifecycle()
    val activeRecAmplitudes by viewModel.activeRecordingAmplitudes.collectAsStateWithLifecycle()

    val playingId by viewModel.playingId.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playbackPositionMs by viewModel.playbackPositionMs.collectAsStateWithLifecycle()
    val playbackDurationMs by viewModel.playbackDurationMs.collectAsStateWithLifecycle()
    val playbackSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()

    val selectedMergeIds by viewModel.selectedRecordingsForMerge.collectAsStateWithLifecycle()
    val trimTarget by viewModel.trimTarget.collectAsStateWithLifecycle()
    val renameTarget by viewModel.renameTarget.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()

    // Find current active playing recording item for detailed stats
    val playingRecording = remember(recordings, playingId) {
        recordings.find { it.id == playingId }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = CustomIcons.Wave,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Voice Recorder",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            Badge {
                                Text(
                                    text = recordings.size.toString(),
                                    modifier = Modifier.testTag("recordings_badge")
                                )
                            }
                        },
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(
                            imageVector = CustomIcons.Wave,
                            contentDescription = "Stored Library",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.statusBarsPadding()
            )
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // WORKSTATION AREA: Microphone or Player
                AnimatedContent(
                    targetState = recordingState != RecordingState.IDLE,
                    transitionSpec = {
                        slideInVertically(initialOffsetY = { -it }) + fadeIn() togetherWith
                                slideOutVertically(targetOffsetY = { -it }) + fadeOut()
                    },
                    label = "workstation_trans"
                ) { isRecordingOrPaused ->
                    if (isRecordingOrPaused) {
                        // Mic Active Recording Workstation
                        RecordingWidget(
                            recordingState = recordingState,
                            durationMs = activeRecDurationMs,
                            amplitudes = activeRecAmplitudes,
                            onPause = { viewModel.pauseRecording() },
                            onResume = { viewModel.resumeRecording() },
                            onStop = { viewModel.stopRecording() },
                            onCancel = { viewModel.cancelRecording() }
                        )
                    } else {
                        // Playback detailed media workstation OR tap instructions
                        if (playingRecording != null) {
                            PlayerWidget(
                                recording = playingRecording,
                                isPlaying = isPlaying,
                                positionMs = playbackPositionMs,
                                durationMs = playbackDurationMs,
                                speed = playbackSpeed,
                                onPlayPause = { viewModel.togglePlayback(playingRecording) },
                                onSeek = { progressFraction ->
                                    val targetMs = (progressFraction * playbackDurationMs).toInt()
                                    viewModel.seekPlayback(targetMs)
                                },
                                onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                                onClose = { viewModel.stopPlayback() }
                            )
                        } else {
                            // Tap to Record Call to Action
                            val mainActivity = context as? com.example.MainActivity
                            IdleWorkStationWidget(
                                recordingsCount = recordings.size,
                                onRecordClick = {
                                    if (mainActivity != null) {
                                        mainActivity.checkAndRequestMicPermission()
                                    } else {
                                        viewModel.startRecording()
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Contextual merging banner
                AnimatedVisibility(
                    visible = selectedMergeIds.isNotEmpty(),
                    enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
                ) {
                    MergeContextBanner(
                        selectedCount = selectedMergeIds.size,
                        onMergeClick = { viewModel.mergeSelectedRecordings() },
                        onClearClick = { viewModel.clearMergeSelection() },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                // RECORDINGS LISTING WITH SCAPE DENSITY
                Text(
                    text = "Stored Recordings",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )

                if (recordings.isEmpty()) {
                    EmptyRecordingsWidget()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(recordings, key = { it.id }) { item ->
                            RecordingItemRow(
                                recording = item,
                                isPlaying = playingId == item.id && isPlaying,
                                isSelectedPlaying = playingId == item.id,
                                playbackProgressFraction = if (playingId == item.id && playbackDurationMs > 0) {
                                    playbackPositionMs.toFloat() / playbackDurationMs
                                } else 0f,
                                isMergeChecked = selectedMergeIds.contains(item.id),
                                onPlayToggle = { viewModel.togglePlayback(item) },
                                onRenameClick = { viewModel.setRenameTarget(item) },
                                onTrimClick = { viewModel.setTrimTarget(item) },
                                onShareClick = { viewModel.shareRecording(item, context) },
                                onDeleteClick = { viewModel.deleteRecording(item) },
                                onMergeCheckToggle = { viewModel.toggleMergeSelection(item.id) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // MODAL LAYER: Processing overlay
            if (isProcessing) {
                ProcessingOverlay()
            }

            // MODAL LAYER: Renaming dialog
            renameTarget?.let { recording ->
                RenameDialog(
                    initialName = recording.name,
                    onDismiss = { viewModel.setRenameTarget(null) },
                    onConfirm = { newName -> viewModel.renameRecording(recording, newName) }
                )
            }

            // MODAL LAYER: Trimming dialog/range selector
            trimTarget?.let { recording ->
                TrimDialog(
                    recording = recording,
                    onDismiss = { viewModel.setTrimTarget(null) },
                    onConfirm = { startMs, endMs -> viewModel.trimRecording(recording, startMs, endMs) }
                )
            }
        }
    }
}

// --- SUB COMPOSABLES ---

@Composable
fun IdleWorkStationWidget(
    recordingsCount: Int,
    onRecordClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .testTag("record_workstation_idle")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Microphone Ready",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (recordingsCount == 0) "Tap mic to record your first audio clip!" 
                           else "$recordingsCount clips saved. Ready to record more.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }

            // Pulse wave record button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onRecordClick() }
                    .testTag("record_button")
            ) {
                Icon(
                    imageVector = CustomIcons.Mic,
                    contentDescription = "Start Recording",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun RecordingWidget(
    recordingState: RecordingState,
    durationMs: Long,
    amplitudes: List<Int>,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("recording_workstation_active")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Pulsating Red Dot when active
                    val animProgress by rememberInfiniteTransition(label = "pulse_dot").animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_alpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.error.copy(
                                    alpha = if (recordingState == RecordingState.RECORDING) animProgress else 0.4f
                                )
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (recordingState == RecordingState.RECORDING) "RECORDING" else "PAUSED",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    text = formatDuration(durationMs),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real-time scrolling amplitude waveform
            RealtimeRecorderWaveform(
                amplitudes = amplitudes,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cancel/Discard button
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .size(44.dp)
                        .testTag("discard_recording_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Discard Recording",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Play / Pause Toggle Button inside active recorder
                IconButton(
                    onClick = {
                        if (recordingState == RecordingState.RECORDING) onPause() else onResume()
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .size(60.dp)
                        .testTag("pause_resume_recording_button")
                ) {
                    Icon(
                        imageVector = if (recordingState == RecordingState.RECORDING) CustomIcons.Pause else CustomIcons.Mic,
                        contentDescription = if (recordingState == RecordingState.RECORDING) "Pause" else "Resume",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Stop & Save button
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.error, CircleShape)
                        .size(44.dp)
                        .testTag("save_recording_button")
                ) {
                    Icon(
                        imageVector = CustomIcons.Stop,
                        contentDescription = "Save Recording",
                        tint = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerWidget(
    recording: Recording,
    isPlaying: Boolean,
    positionMs: Int,
    durationMs: Int,
    speed: Float,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onClose: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("player_workstation_active")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: title, close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLAYING NOW",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = recording.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Stop Player"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Wavy progress indicator
            val progress = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f
            WavyProgressIndicator(
                progress = progress,
                isPlaybackActive = isPlaying,
                speedFactor = speed,
                onSeek = onSeek,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("wavy_progress_indicator")
            )

            // Duration stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(positionMs.toLong()),
                    fontSize = 12.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDuration(durationMs.toLong()),
                    fontSize = 12.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Controls row and speed slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Playback speed selection parameters (Material 3 chip filter)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { itemSpeed ->
                        FilterChip(
                            selected = speed == itemSpeed,
                            onClick = { onSpeedChange(itemSpeed) },
                            label = {
                                Text(
                                    text = "${itemSpeed}x",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = speed == itemSpeed,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                selectedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("speed_chip_${itemSpeed}")
                        )
                    }
                }

                // Medium size Play/Pause floating circular container
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .size(46.dp)
                        .testTag("player_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) CustomIcons.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause Playback" else "Resume Playback",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WavyProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    isPlaybackActive: Boolean = true,
    speedFactor: Float = 1.0f,
    onSeek: (Float) -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineVariantColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)

    // Infinite phase shift drives flowing movement
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween((1200 / speedFactor).toInt().coerceIn(300, 3000), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(onSeek) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeek(frac)
                }
            }
    ) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val centerY = height / 2f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val pathPlayed = Path()
            val pathUnplayed = Path()

            // Map about ~5 complete visual wave cycles across constraints
            val frequency = (4.5 * 2 * Math.PI) / width
            val amplitude = 11.dp.toPx()

            var startedPlayed = false
            var startedUnplayed = false

            val limitX = progress * width

            for (x in 0..width.toInt()) {
                val wavePhase = if (isPlaybackActive) phase else 0f
                val y = centerY + sin(x * frequency - wavePhase).toFloat() * amplitude

                if (x <= limitX) {
                    if (!startedPlayed) {
                        pathPlayed.moveTo(x.toFloat(), y)
                        startedPlayed = true
                    } else {
                        pathPlayed.lineTo(x.toFloat(), y)
                    }
                } else {
                    if (!startedUnplayed) {
                        pathUnplayed.moveTo(x.toFloat(), y)
                        startedUnplayed = true
                    } else {
                        pathUnplayed.lineTo(x.toFloat(), y)
                    }
                }
            }

            // Render played wavy path
            if (startedPlayed) {
                drawPath(
                    path = pathPlayed,
                    color = primaryColor,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Render remaining wavy path
            if (startedUnplayed) {
                drawPath(
                    path = pathUnplayed,
                    color = outlineVariantColor,
                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Floating progress circle hub
            if (progress > 0f) {
                val headX = progress * width
                val wavePhase = if (isPlaybackActive) phase else 0f
                val headY = centerY + sin(headX * frequency - wavePhase).toFloat() * amplitude
                drawCircle(
                    color = primaryColor,
                    radius = 6.dp.toPx(),
                    center = Offset(headX, headY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = Offset(headX, headY)
                )
            }
        }
    }
}

@Composable
fun RealtimeRecorderWaveform(
    amplitudes: List<Int>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.onSurface // White/Dark-glowing inside error container
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .padding(vertical = 4.dp, horizontal = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val barWidth = 3.dp.toPx()
            val barSpacing = 2.5.dp.toPx()
            val totalBarWidth = barWidth + barSpacing
            val maxVisibleBars = (width / totalBarWidth).toInt()

            val visibleAmps = if (amplitudes.size > maxVisibleBars) {
                amplitudes.subList(amplitudes.size - maxVisibleBars, amplitudes.size)
            } else {
                amplitudes
            }

            val startX = if (amplitudes.size < maxVisibleBars) {
                0f
            } else {
                width - (visibleAmps.size * totalBarWidth)
            }

            visibleAmps.forEachIndexed { index, ampValue ->
                val barHeight = (ampValue.toFloat() / 100f) * (height)
                val roundedBarHeight = barHeight.coerceAtLeast(3.dp.toPx())
                val x = startX + index * totalBarWidth
                val y = (height - roundedBarHeight) / 2f

                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, roundedBarHeight),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun StaticWaveform(
    amplitudeString: String,
    modifier: Modifier = Modifier,
    playedFraction: Float = 0f,
    colorPlayed: Color = MaterialTheme.colorScheme.primary,
    colorUnplayed: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
) {
    val amplitudes = remember(amplitudeString) {
        if (amplitudeString.isBlank()) {
            // Generate some random looking wave heights if it is empty to keep UX visually pleasing
            listOf(22, 10, 32, 45, 60, 48, 20, 10, 34, 52, 70, 78, 90, 64, 45, 23, 11, 40, 56, 32, 15, 48, 62, 50, 42, 18, 11, 24, 43, 30)
        } else {
            amplitudeString.split(",").mapNotNull { it.toIntOrNull() }
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val totalBars = amplitudes.size.coerceAtLeast(1)
        val barSpacing = 1.25.dp.toPx()
        val barWidth = ((width - (totalBars - 1) * barSpacing) / totalBars).coerceAtLeast(1.dp.toPx())

        amplitudes.forEachIndexed { index, amp ->
            val x = index * (barWidth + barSpacing)
            val barHeight = (amp.toFloat() / 100f) * height
            val roundedBarHeight = barHeight.coerceAtLeast(2.dp.toPx())
            val y = (height - roundedBarHeight) / 2f

            val fraction = index.toFloat() / totalBars
            val color = if (fraction <= playedFraction) colorPlayed else colorUnplayed

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, roundedBarHeight),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
    }
}

@Composable
fun MergeContextBanner(
    selectedCount: Int,
    onMergeClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("merge_context_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = CustomIcons.Merge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "$selectedCount clips ready for stitch",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onClearClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Clear", fontSize = 12.sp)
                }

                Button(
                    onClick = onMergeClick,
                    enabled = selectedCount >= 2,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("merge_selected_button")
                ) {
                    Text("Merge", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EmptyRecordingsWidget() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp)
            .testTag("empty_state_indicator"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CustomIcons.Wave,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Library is Empty",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Take a high-quality mic memo! Discovered records will populate here in the history catalog.",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 240.dp)
            )
        }
    }
}

@Composable
fun RecordingItemRow(
    recording: Recording,
    isPlaying: Boolean,
    isSelectedPlaying: Boolean,
    playbackProgressFraction: Float,
    isMergeChecked: Boolean,
    onPlayToggle: () -> Unit,
    onRenameClick: () -> Unit,
    onTrimClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMergeCheckToggle: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelectedPlaying) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            else 
                MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recording_item_${recording.id}")
            .clickable { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play Toggle Node
                IconButton(
                    onClick = onPlayToggle,
                    modifier = Modifier
                        .background(
                            if (isSelectedPlaying) MaterialTheme.colorScheme.primary 
                            else MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        )
                        .size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) CustomIcons.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = if (isSelectedPlaying) MaterialTheme.colorScheme.onPrimary 
                               else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Metadata Core
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = recording.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatDateTime(recording.timestamp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Duration tag and expand action or Checkbox Selection for Merging
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatDuration(recording.durationMs),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Compact checkbox selector for merging
                    Checkbox(
                        checked = isMergeChecked,
                        onCheckedChange = { onMergeCheckToggle() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.tertiary,
                            uncheckedColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.size(24.dp).testTag("checkbox_${recording.id}")
                    )

                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand item",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Compact mini waveform overlay (animating played proportion)
            Spacer(modifier = Modifier.height(8.dp))
            StaticWaveform(
                amplitudeString = recording.amplitudeString,
                playedFraction = playbackProgressFraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .padding(horizontal = 4.dp)
            )

            // Multi-action expand tray
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rename Button
                        TextButton(
                            onClick = onRenameClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = CustomIcons.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rename", fontSize = 12.sp)
                        }

                        // Trim Button
                        TextButton(
                            onClick = onTrimClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = CustomIcons.Trim,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Trim", fontSize = 12.sp)
                        }

                        // Share Button
                        TextButton(
                            onClick = onShareClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share", fontSize = 12.sp)
                        }

                        // Delete Button
                        TextButton(
                            onClick = onDeleteClick,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- OVERLAYS & MODALS ---

@Composable
fun ProcessingOverlay() {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .width(200.dp)
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Processing audio...",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun RenameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nameInput by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Rename Audio Clip",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Custom Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameInput) },
                enabled = nameInput.isNotBlank(),
                modifier = Modifier.testTag("rename_dialog_confirm")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrimDialog(
    recording: Recording,
    onDismiss: () -> Unit,
    onConfirm: (startMs: Long, endMs: Long) -> Unit
) {
    var trimRange by remember { 
        mutableStateOf(0f..(recording.durationMs.toFloat())) 
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .testTag("trim_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = CustomIcons.Trim,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Trim Voice Clip",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = recording.name,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Visual Representation of selection range limits
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("Start marker", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatDuration(trimRange.start.toLong()),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Selection size", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val sizeMs = (trimRange.endInclusive - trimRange.start).toLong()
                        Text(
                            text = formatDuration(sizeMs),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("End marker", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatDuration(trimRange.endInclusive.toLong()),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // The sleek interactive Material 3 Range Slider
                RangeSlider(
                    value = trimRange,
                    onValueChange = { range ->
                        trimRange = range
                    },
                    valueRange = 0f..(recording.durationMs.toFloat()),
                    colors = SliderDefaults.colors(
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .testTag("trim_range_slider")
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Control action layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirm(trimRange.start.toLong(), trimRange.endInclusive.toLong())
                        },
                        enabled = (trimRange.endInclusive - trimRange.start) >= 500,
                        modifier = Modifier.testTag("trim_confirm_btn")
                    ) {
                        Text("Trim & Save")
                    }
                }
            }
        }
    }
}
