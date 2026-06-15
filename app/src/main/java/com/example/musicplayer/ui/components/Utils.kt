package com.example.musicplayer.ui.components

/**
 * Utility functions for the music player app
 */
object Utils {
    /**
     * Formats a duration in milliseconds into a mm:ss string format
     */
    fun formatDuration(duration: Long): String {
        val seconds = (duration / 1000) % 60
        val minutes = (duration / (1000 * 60)) % 60
        return String.format("%d:%02d", minutes, seconds)
    }
} 