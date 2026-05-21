package com.example.util

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import java.nio.ByteBuffer

object AudioMerger {
    fun merge(file1Path: String, file2Path: String, destPath: String): Boolean {
        var extractor1: MediaExtractor? = null
        var extractor2: MediaExtractor? = null
        var muxer: MediaMuxer? = null
        try {
            extractor1 = MediaExtractor()
            extractor1.setDataSource(file1Path)

            extractor2 = MediaExtractor()
            extractor2.setDataSource(file2Path)

            // Get format of file 1
            var file1TrackIndex = -1
            var format1: MediaFormat? = null
            for (i in 0 until extractor1.trackCount) {
                val f = extractor1.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    file1TrackIndex = i
                    format1 = f
                    break
                }
            }

            // Get format of file 2
            var file2TrackIndex = -1
            var format2: MediaFormat? = null
            for (i in 0 until extractor2.trackCount) {
                val f = extractor2.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    file2TrackIndex = i
                    format2 = f
                    break
                }
            }

            if (file1TrackIndex < 0 || file2TrackIndex < 0 || format1 == null || format2 == null) {
                return false
            }

            extractor1.selectTrack(file1TrackIndex)
            extractor2.selectTrack(file2TrackIndex)

            muxer = MediaMuxer(destPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val writeTrackIndex = muxer.addTrack(format1)
            muxer.start()

            val maxBufferSize = 256 * 1024
            val buffer = ByteBuffer.allocate(maxBufferSize)
            val bufferInfo = MediaCodec.BufferInfo()

            // Pass 1: Write all samples of file 1
            var lastSampleTimeUs: Long = 0
            while (true) {
                bufferInfo.offset = 0
                bufferInfo.size = extractor1.readSampleData(buffer, 0)
                if (bufferInfo.size < 0) {
                    break
                }
                bufferInfo.presentationTimeUs = extractor1.sampleTime
                bufferInfo.flags = extractor1.sampleFlags
                lastSampleTimeUs = bufferInfo.presentationTimeUs

                muxer.writeSampleData(writeTrackIndex, buffer, bufferInfo)
                extractor1.advance()
            }

            // Add a small gap offset (e.g. 50ms)
            val offsetUs = lastSampleTimeUs + 50_000L

            // Pass 2: Write all samples of file 2, offset by offsetUs
            while (true) {
                bufferInfo.offset = 0
                bufferInfo.size = extractor2.readSampleData(buffer, 0)
                if (bufferInfo.size < 0) {
                    break
                }
                bufferInfo.presentationTimeUs = extractor2.sampleTime + offsetUs
                bufferInfo.flags = extractor2.sampleFlags

                muxer.writeSampleData(writeTrackIndex, buffer, bufferInfo)
                extractor2.advance()
            }

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            try {
                muxer?.stop()
                muxer?.release()
            } catch (e: Exception) {}
            try {
                extractor1?.release()
            } catch (e: Exception) {}
            try {
                extractor2?.release()
            } catch (e: Exception) {}
        }
    }
}
