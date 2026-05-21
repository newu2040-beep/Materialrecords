package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Recording
import com.example.data.RecordingRepository
import com.example.util.AudioMerger
import com.example.util.AudioPlayer
import com.example.util.AudioRecorder
import com.example.util.AudioTrimmer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class RecordingState {
    IDLE, RECORDING, PAUSED
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = RecordingRepository(database.recordingDao())

    val allRecordings: StateFlow<List<Recording>> = repository.allRecordings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- PERSISTENT SYSTEMS ---
    private val prefs = application.getSharedPreferences("voice_recorder_prefs", android.content.Context.MODE_PRIVATE)

    private val _currentTheme = MutableStateFlow(prefs.getInt("theme_index", 0))
    val currentTheme = _currentTheme.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    fun setTheme(index: Int) {
        _currentTheme.value = index
        prefs.edit().putInt("theme_index", index).apply()
    }

    fun toggleDarkMode() {
        val newValue = !_isDarkMode.value
        _isDarkMode.value = newValue
        prefs.edit().putBoolean("is_dark_mode", newValue).apply()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(recording: Recording) {
        viewModelScope.launch {
            val updated = recording.copy(isFavorite = !recording.isFavorite)
            repository.update(updated)
        }
    }

    fun updateNotes(recording: Recording, notes: String) {
        viewModelScope.launch {
            val updated = recording.copy(notes = notes)
            repository.update(updated)
        }
    }

    fun updateTag(recording: Recording, tag: String) {
        viewModelScope.launch {
            val updated = recording.copy(tag = tag)
            repository.update(updated)
        }
    }

    private val audioRecorder = AudioRecorder(application)
    private val audioPlayer = AudioPlayer()

    // Recording states
    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState = _recordingState.asStateFlow()

    private val _activeRecordingDurationMs = MutableStateFlow(0L)
    val activeRecordingDurationMs = _activeRecordingDurationMs.asStateFlow()

    private val _activeRecordingAmplitudes = MutableStateFlow<List<Int>>(emptyList())
    val activeRecordingAmplitudes = _activeRecordingAmplitudes.asStateFlow()

    // Playback states
    private val _playingId = MutableStateFlow<Int?>(null)
    val playingId = _playingId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _playbackPositionMs = MutableStateFlow(0)
    val playbackPositionMs = _playbackPositionMs.asStateFlow()

    private val _playbackDurationMs = MutableStateFlow(0)
    val playbackDurationMs = _playbackDurationMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed = _playbackSpeed.asStateFlow()

    // Editing states
    private val _selectedRecordingsForMerge = MutableStateFlow<Set<Int>>(emptySet())
    val selectedRecordingsForMerge = _selectedRecordingsForMerge.asStateFlow()

    private val _trimTarget = MutableStateFlow<Recording?>(null)
    val trimTarget = _trimTarget.asStateFlow()

    private val _renameTarget = MutableStateFlow<Recording?>(null)
    val renameTarget = _renameTarget.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing = _isProcessing.asStateFlow()

    private var recordingTickerJob: Job? = null
    private var playbackTickerJob: Job? = null

    init {
        // Automatically release media resources on clear
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.cancel()
        audioPlayer.stop()
        stopTicks()
    }

    // --- RECORDING ACTIONS ---

    fun startRecording() {
        if (_recordingState.value != RecordingState.IDLE) return
        
        // Ensure playback is stopped before recording to prevent feedback or audio resource conflict
        stopPlayback()

        val listSize = allRecordings.value.size
        val timestamp = System.currentTimeMillis()
        val requestedFileName = "voice_rec_$timestamp.m4a"

        val path = audioRecorder.start(requestedFileName)
        if (path != null) {
            _recordingState.value = RecordingState.RECORDING
            _activeRecordingDurationMs.value = 0L
            _activeRecordingAmplitudes.value = emptyList()
            startRecordingTicks()
        } else {
            Toast.makeText(getApplication(), "Failed to start microphone recording", Toast.LENGTH_SHORT).show()
        }
    }

    fun pauseRecording() {
        if (_recordingState.value == RecordingState.RECORDING) {
            audioRecorder.pause()
            _recordingState.value = RecordingState.PAUSED
            recordingTickerJob?.cancel()
        }
    }

    fun resumeRecording() {
        if (_recordingState.value == RecordingState.PAUSED) {
            audioRecorder.resume()
            _recordingState.value = RecordingState.RECORDING
            startRecordingTicks()
        }
    }

    fun stopRecording() {
        if (_recordingState.value == RecordingState.IDLE) return

        recordingTickerJob?.cancel()
        val result = audioRecorder.stop()
        _recordingState.value = RecordingState.IDLE

        if (result != null) {
            val (path, durationMs, amplitudes) = result
            // Insert recording into database
            viewModelScope.launch {
                val count = allRecordings.value.size + 1
                val fileEntry = Recording(
                    name = "Recording #$count",
                    filePath = path,
                    durationMs = durationMs,
                    amplitudeString = amplitudes
                )
                repository.insert(fileEntry)
                Toast.makeText(getApplication(), "Recording saved successfully", Toast.LENGTH_SHORT).show()
            }
        }
        _activeRecordingDurationMs.value = 0L
        _activeRecordingAmplitudes.value = emptyList()
    }

    fun cancelRecording() {
        if (_recordingState.value == RecordingState.IDLE) return
        recordingTickerJob?.cancel()
        audioRecorder.cancel()
        _recordingState.value = RecordingState.IDLE
        _activeRecordingDurationMs.value = 0L
        _activeRecordingAmplitudes.value = emptyList()
        Toast.makeText(getApplication(), "Recording discarded", Toast.LENGTH_SHORT).show()
    }

    private fun startRecordingTicks() {
        recordingTickerJob?.cancel()
        recordingTickerJob = viewModelScope.launch {
            while (true) {
                delay(100)
                _activeRecordingDurationMs.value += 100
                val amp = audioRecorder.getAndSaveCurrentAmplitude()
                _activeRecordingAmplitudes.value = _activeRecordingAmplitudes.value + amp
            }
        }
    }

    // --- PLAYBACK ACTIONS ---

    fun togglePlayback(recording: Recording) {
        if (_playingId.value == recording.id) {
            if (_isPlaying.value) {
                audioPlayer.pause()
                _isPlaying.value = false
            } else {
                audioPlayer.resume()
                _isPlaying.value = true
                startPlaybackTicks()
            }
        } else {
            // Play a new recording
            audioPlayer.stop()
            _playingId.value = recording.id
            _isPlaying.value = true
            _playbackPositionMs.value = 0
            _playbackDurationMs.value = recording.durationMs.toInt()

            audioPlayer.play(recording.filePath) {
                // On complete callback
                _isPlaying.value = false
                _playbackPositionMs.value = 0
                _playingId.value = null
                playbackTickerJob?.cancel()
            }
            startPlaybackTicks()
        }
    }

    fun seekPlayback(progressMs: Int) {
        audioPlayer.seekTo(progressMs)
        _playbackPositionMs.value = progressMs
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        audioPlayer.currentSpeed = speed
    }

    fun stopPlayback() {
        audioPlayer.stop()
        _playingId.value = null
        _isPlaying.value = false
        _playbackPositionMs.value = 0
        playbackTickerJob?.cancel()
    }

    private fun startPlaybackTicks() {
        playbackTickerJob?.cancel()
        playbackTickerJob = viewModelScope.launch {
            while (true) {
                delay(50)
                if (audioPlayer.isPlaying()) {
                    _playbackPositionMs.value = audioPlayer.getCurrentPosition()
                    _playbackDurationMs.value = audioPlayer.getDuration()
                }
            }
        }
    }

    private fun stopTicks() {
        recordingTickerJob?.cancel()
        playbackTickerJob?.cancel()
    }

    // --- EDITING ACTIONS: RENAME ---

    fun setRenameTarget(recording: Recording?) {
        _renameTarget.value = recording
    }

    fun renameRecording(recording: Recording, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val updated = recording.copy(name = newName)
            repository.update(updated)
            _renameTarget.value = null
            Toast.makeText(getApplication(), "Recording renamed", Toast.LENGTH_SHORT).show()
        }
    }

    // --- EDITING ACTIONS: DELETE ---

    fun deleteRecording(recording: Recording) {
        // If current file is playing, stop it first
        if (_playingId.value == recording.id) {
            stopPlayback()
        }
        viewModelScope.launch {
            repository.delete(recording)
            Toast.makeText(getApplication(), "Recording deleted", Toast.LENGTH_SHORT).show()
        }
    }

    // --- EDITING ACTIONS: TRIM ---

    fun setTrimTarget(recording: Recording?) {
        _trimTarget.value = recording
    }

    fun trimRecording(recording: Recording, startMs: Long, endMs: Long) {
        if (startMs >= endMs || endMs - startMs < 500) {
            Toast.makeText(getApplication(), "Trim range must be at least 0.5s", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            _isProcessing.value = true
            val outFileName = "trimmed_${System.currentTimeMillis()}.m4a"
            val outFile = File(getApplication<Application>().filesDir, outFileName)
            val destPath = outFile.absolutePath

            val success = AudioTrimmer.trim(recording.filePath, destPath, startMs, endMs)
            _isProcessing.value = false

            if (success && outFile.exists() && outFile.length() > 0) {
                val duration = endMs - startMs
                
                // Downsample amplitude array to fit the trimmed ratio
                val amps = if (recording.amplitudeString.isNotEmpty()) {
                    val originalAmps = recording.amplitudeString.split(",").mapNotNull { it.toIntOrNull() }
                    if (originalAmps.isNotEmpty()) {
                        val originalDuration = recording.durationMs.toDouble()
                        val startIndex = ((startMs / originalDuration) * originalAmps.size).toInt().coerceIn(0, originalAmps.size - 1)
                        val endIndex = ((endMs / originalDuration) * originalAmps.size).toInt().coerceIn(0, originalAmps.size - 1)
                        if (endIndex > startIndex) {
                            originalAmps.subList(startIndex, endIndex).joinToString(",")
                        } else {
                            ""
                        }
                    } else ""
                } else ""

                val newEntry = Recording(
                    name = "${recording.name} (Trimmed)",
                    filePath = destPath,
                    durationMs = duration,
                    amplitudeString = amps
                )
                repository.insert(newEntry)
                _trimTarget.value = null
                Toast.makeText(getApplication(), "Trimmed successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(getApplication(), "Trimming failed or empty file. Audio source might be unsupported.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- EDITING ACTIONS: TOGGLE FOR MERGE ---

    fun toggleMergeSelection(id: Int) {
        val current = _selectedRecordingsForMerge.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _selectedRecordingsForMerge.value = current
    }

    fun clearMergeSelection() {
        _selectedRecordingsForMerge.value = emptySet()
    }

    fun mergeSelectedRecordings() {
        val selectedIds = _selectedRecordingsForMerge.value.toList()
        if (selectedIds.size < 2) {
            Toast.makeText(getApplication(), "Select at least 2 recordings to merge", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            _isProcessing.value = true

            // Gather elements by selected IDs in ordered index
            val itemsToMerge = allRecordings.value.filter { selectedIds.contains(it.id) }
                .sortedBy { selectedIds.indexOf(it.id) } // Keep selected order

            var currentMergedFile: File? = null
            var errorOccurred = false
            var mergedAmplitudes = ""
            var totalDuration = 0L

            for ((index, recording) in itemsToMerge.withIndex()) {
                if (index == 0) {
                    // Copy first file to temp start of merged
                    val firstFile = File(recording.filePath)
                    if (firstFile.exists()) {
                        val tempOut = File(getApplication<Application>().filesDir, "merge_temp_${System.currentTimeMillis()}.m4a")
                        firstFile.copyTo(tempOut, true)
                        currentMergedFile = tempOut
                        mergedAmplitudes = recording.amplitudeString
                        totalDuration = recording.durationMs
                    } else {
                        errorOccurred = true
                        break
                    }
                } else {
                    val nextFile = File(recording.filePath)
                    if (nextFile.exists() && currentMergedFile != null) {
                        val nextMergedFile = File(getApplication<Application>().filesDir, "merge_step_${System.currentTimeMillis()}.m4a")
                        val success = AudioMerger.merge(currentMergedFile.absolutePath, nextFile.absolutePath, nextMergedFile.absolutePath)
                        if (success && nextMergedFile.exists() && nextMergedFile.length() > 0) {
                            // clean up older temp file
                            currentMergedFile.delete()
                            currentMergedFile = nextMergedFile
                            totalDuration += recording.durationMs
                            
                            // Combine amplitudes
                            mergedAmplitudes = if (mergedAmplitudes.isEmpty()) recording.amplitudeString 
                                              else "$mergedAmplitudes,${recording.amplitudeString}"
                        } else {
                            errorOccurred = true
                            break
                        }
                    } else {
                        errorOccurred = true
                        break
                    }
                }
            }

            _isProcessing.value = false

            if (!errorOccurred && currentMergedFile != null && currentMergedFile.exists()) {
                // Rename final output file to beautiful consolidated path
                val finalPathFile = File(getApplication<Application>().filesDir, "merged_${System.currentTimeMillis()}.m4a")
                currentMergedFile.renameTo(finalPathFile)

                val newEntry = Recording(
                    name = "Merged Project (${itemsToMerge.size} clips)",
                    filePath = finalPathFile.absolutePath,
                    durationMs = totalDuration,
                    amplitudeString = mergedAmplitudes
                )

                repository.insert(newEntry)
                clearMergeSelection()
                Toast.makeText(getApplication(), "Merged successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(getApplication(), "Merging failed. Verify audio files are valid recordings.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- SHARE ACTIONS ---

    fun shareRecording(recording: Recording, context: Context) {
        val file = File(recording.filePath)
        if (!file.exists()) {
            Toast.makeText(context, "Audio file does not exist", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "com.aistudio.voicerecorder.aykmdq.fileprovider",
                file
            )

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "audio/mp4" // MediaRecorder.OutputFormat.MPEG_4 produces mp4 audio container format (.m4a)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Share voice clip via:"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Sharing failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
