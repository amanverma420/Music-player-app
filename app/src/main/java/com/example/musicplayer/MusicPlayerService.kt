package com.example.musicplayer

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.example.musicplayer.ui.components.RepeatMode
import java.io.IOException
import kotlin.math.min

class MusicPlayerService(private val context: Context) {
    
    private var mediaPlayer: MediaPlayer? = null
    private var currentSongUri: Uri? = null
    private var isPaused = false
    private var onCompletionListener: (() -> Unit)? = null
    private var onPositionUpdateListener: ((Long) -> Unit)? = null
    
    private var repeatMode = RepeatMode.NONE
    
    // For tracking progress
    private val handler = Handler(Looper.getMainLooper())
    private val progressUpdater = object : Runnable {
        override fun run() {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    onPositionUpdateListener?.invoke(player.currentPosition.toLong())
                }
                handler.postDelayed(this, 100) // Update every 100ms
            }
        }
    }
    
    fun play(songUri: Uri) {
        if (currentSongUri == songUri && isPaused) {
            // Resume playback if same song is paused
            mediaPlayer?.start()
            isPaused = false
            handler.post(progressUpdater)
            return
        }
        
        // Release previous player if exists
        stop()
        
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, songUri)
                prepare()
                setOnCompletionListener {
                    when (repeatMode) {
                        RepeatMode.ONE -> {
                            seekTo(0)
                            start()
                        }
                        RepeatMode.ALL -> {
                            onCompletionListener?.invoke()
                        }
                        RepeatMode.NONE -> {
                            onCompletionListener?.invoke()
                        }
                    }
                }
                start()
            }
            currentSongUri = songUri
            isPaused = false
            
            // Start progress updates
            handler.post(progressUpdater)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    
    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            isPaused = true
            handler.removeCallbacks(progressUpdater)
        }
    }
    
    fun resume() {
        if (isPaused) {
            mediaPlayer?.start()
            isPaused = false
            handler.post(progressUpdater)
        }
    }
    
    fun stop() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            reset()
            release()
        }
        mediaPlayer = null
        currentSongUri = null
        isPaused = false
        handler.removeCallbacks(progressUpdater)
    }
    
    fun seekTo(position: Long) {
        mediaPlayer?.seekTo(min(position.toInt(), getDuration().toInt()))
    }
    
    fun getCurrentPosition(): Long {
        return mediaPlayer?.currentPosition?.toLong() ?: 0L
    }
    
    fun getDuration(): Long {
        return mediaPlayer?.duration?.toLong() ?: 0L
    }
    
    fun setOnCompletionListener(listener: () -> Unit) {
        onCompletionListener = listener
    }
    
    fun setOnPositionUpdateListener(listener: (Long) -> Unit) {
        onPositionUpdateListener = listener
    }
    
    fun setRepeatMode(mode: RepeatMode) {
        repeatMode = mode
    }
    
    fun getRepeatMode(): RepeatMode {
        return repeatMode
    }
    
    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }
    
    fun isPaused(): Boolean {
        return isPaused
    }
    
    fun cleanUp() {
        stop()
        handler.removeCallbacksAndMessages(null)
    }
} 