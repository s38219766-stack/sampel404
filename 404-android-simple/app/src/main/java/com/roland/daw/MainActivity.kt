package com.roland.daw

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "DAWApp"
        private const val REQUEST_PERMISSIONS = 1001
    }

    private lateinit var audioTrack: AudioTrack
    private var isPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full screen
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        supportActionBar?.hide()

        setContentView(R.layout.activity_main)

        requestPermissions()
        initAudio()
        initUI()
    }

    private fun requestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.MODIFY_AUDIO_SETTINGS,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.MODIFY_AUDIO_SETTINGS)
        }

        val toRequest = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (toRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, toRequest.toArray(), REQUEST_PERMISSIONS)
        }
    }

    private fun initAudio() {
        val sampleRate = 44100
        val channelConfig = AudioFormat.CHANNEL_OUT_STEREO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioTrack.getMinBufferSize(sampleRate, channelConfig, audioFormat)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(audioAttributes)
            .setAudioFormat(AudioFormat.Builder()
                .setEncoding(audioFormat)
                .setSampleRate(sampleRate)
                .setChannelMask(channelConfig)
                .build())
            .setBufferSizeInBytes(bufferSize)
            .build()
    }

    private fun initUI() {
        val grid = findViewById<GridLayout>(R.id.pad_grid)
        
        // Create 16 pads (4x4)
        for (i in 0 until 16) {
            val pad = Button(this).apply {
                id = View.generateViewId()
                text = (i + 1).toString()
                textSize = 24f
                setPadding(16, 16, 16, 16)
                setBackgroundResource(R.drawable.pad_background)
                setOnClickListener { playPad(i) }
            }
            grid.addView(pad)
        }

        // Volume slider
        val volume = findViewById<SeekBar>(R.id.volume_slider)
        volume.max = 100
        volume.progress = 80
        volume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, u: Boolean) {
                audioTrack.setVolume(p / 100f)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Play button
        val playBtn = findViewById<Button>(R.id.play_button)
        playBtn.setOnClickListener {
            isPlaying = !isPlaying
            if (isPlaying) {
                audioTrack.play()
                playBtn.text = "STOP"
                playBtn.setBackgroundResource(R.drawable.stop_button)
            } else {
                audioTrack.pause()
                playBtn.text = "PLAY"
                playBtn.setBackgroundResource(R.drawable.play_button)
            }
        }
    }

    private fun playPad(pad: Int) {
        // Generate simple beep for testing
        val frequency = 220 * (pad + 1)
        val duration = 0.3f
        val sampleRate = 44100
        val numSamples = (sampleRate * duration).toInt()
        val samples = FloatArray(numSamples)
        
        for (i in 0 until numSamples) {
            val t = i / sampleRate.toFloat()
            samples[i] = (Math.sin(2 * Math.PI * frequency * t) * 0.5).toFloat()
        }
        
        val bytes = ByteArray(numSamples * 2)
        for (i in 0 until numSamples) {
            val sample = samples[i]
            val val16 = (sample * 32767).toInt()
            bytes[i * 2] = (val16 and 0xFF).toByte()
            bytes[i * 2 + 1] = ((val16 shr 8) and 0xFF).toByte()
        }
        
        audioTrack.write(bytes, 0, bytes.size)
    }

    override fun onDestroy() {
        super.onDestroy()
        audioTrack.release()
    }
}
