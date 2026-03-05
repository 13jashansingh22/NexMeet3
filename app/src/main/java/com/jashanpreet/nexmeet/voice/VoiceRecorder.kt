package com.jashanpreet.nexmeet.voice

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceRecorder(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null

    fun startRecording() {
        audioFile = File(context.cacheDir, "temp_voice_sample.m4a")
        
        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(audioFile?.absolutePath)
            prepare()
            start()
        }
    }

    fun stopRecording(): File? {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        return audioFile
    }

    // This is a simplified feature extraction for pitch/energy
    // In a real app, we would use AudioRecord and FFT to get actual pitch/energy
    fun getMockFrequencies(): FloatArray {
        return FloatArray(10) { (100..300).random().toFloat() }
    }

    fun getMockEnergy(): FloatArray {
        return FloatArray(10) { (0..100).random().toFloat() / 100f }
    }
}
