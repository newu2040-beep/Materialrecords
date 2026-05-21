package com.example.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorder(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var currentFilePath: String? = null
    private var startTime: Long = 0
    private var durationMs: Long = 0
    private var amplitudes = mutableListOf<Int>()
    private var isRecording = false
    private var isPaused = false

    fun start(outputFileName: String): String? {
        val outputFile = File(context.filesDir, outputFileName)
        currentFilePath = outputFile.absolutePath
        amplitudes.clear()
        durationMs = 0

        try {
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(currentFilePath)
                prepare()
                start()
            }

            startTime = System.currentTimeMillis()
            isRecording = true
            isPaused = false
            return currentFilePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun getAndSaveCurrentAmplitude(): Int {
        if (!isRecording || isPaused) return 1
        return try {
            val amp = mediaRecorder?.maxAmplitude ?: 0
            // Normalize standard 0-32767 into 1-100
            val normalized = (amp / 327.67).toInt().coerceIn(1, 100)
            amplitudes.add(normalized)
            normalized
        } catch (e: Exception) {
            1
        }
    }

    fun pause() {
        if (isRecording && !isPaused) {
            try {
                mediaRecorder?.pause()
                durationMs += System.currentTimeMillis() - startTime
                isPaused = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun resume() {
        if (isRecording && isPaused) {
            try {
                mediaRecorder?.resume()
                startTime = System.currentTimeMillis()
                isPaused = false
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun stop(): Triple<String, Long, String>? {
        if (!isRecording) return null
        try {
            if (!isPaused) {
                durationMs += System.currentTimeMillis() - startTime
            }
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaRecorder = null
            isRecording = false
            isPaused = false
        }

        val path = currentFilePath ?: ""
        val ampString = amplitudes.joinToString(",")
        return Triple(path, durationMs, ampString)
    }

    fun cancel() {
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
        } catch (e: Exception) {
            // ignore
        } finally {
            mediaRecorder = null
            isRecording = false
            isPaused = false
        }
        currentFilePath?.let {
            val file = File(it)
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
