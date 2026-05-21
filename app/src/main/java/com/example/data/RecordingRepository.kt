package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.File

class RecordingRepository(private val recordingDao: RecordingDao) {
    val allRecordings: Flow<List<Recording>> = recordingDao.getAllRecordings()

    suspend fun getRecordingById(id: Int): Recording? {
        return recordingDao.getRecordingById(id)
    }

    suspend fun insert(recording: Recording): Long {
        return recordingDao.insertRecording(recording)
    }

    suspend fun update(recording: Recording) {
        recordingDao.updateRecording(recording)
    }

    suspend fun delete(recording: Recording) {
        recordingDao.deleteRecording(recording.id)
        try {
            val file = File(recording.filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
