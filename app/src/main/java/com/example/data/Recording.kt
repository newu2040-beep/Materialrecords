package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class Recording(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val filePath: String,
    val durationMs: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val amplitudeString: String = "", // Comma-separated list of values (e.g. "4,20,53,60,10,34,...") for wave drawing
    val tag: String = "Memo",
    val notes: String = "",
    val isFavorite: Boolean = false
)
