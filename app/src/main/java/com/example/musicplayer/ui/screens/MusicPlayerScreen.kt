package com.example.musicplayer.ui.screens

import android.Manifest
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.musicplayer.AdHelper
import com.example.musicplayer.MusicLibrary
import com.example.musicplayer.MusicPlayerService
import com.example.musicplayer.Song
import com.example.musicplayer.ui.components.BannerAdView
import com.example.musicplayer.ui.components.PlayerControls
import com.example.musicplayer.ui.components.RepeatMode
import com.example.musicplayer.ui.components.SongItem
import com.example.musicplayer.ui.components.Utils.formatDuration
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MusicPlayerScreen(adHelper: AdHelper) {
    val context = LocalContext.current
    val musicLibrary = remember { MusicLibrary(context) }
    val musicPlayerService = remember { MusicPlayerService(context) }
    
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var currentSongIndex by remember { mutableStateOf(-1) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var repeatMode by remember { mutableStateOf(RepeatMode.NONE) }
    
    // Function to play next song
    fun playNextSong(autoAdvance: Boolean = false) {
        if (musicLibrary.songs.isEmpty()) return
        
        val nextIndex = if (currentSongIndex < musicLibrary.songs.size - 1) {
            currentSongIndex + 1
        } else {
            0 // Loop back to beginning
        }
        
        currentSongIndex = nextIndex
        val nextSong = musicLibrary.songs[nextIndex]
        currentSong = nextSong
        musicPlayerService.play(nextSong.uri)
        duration = nextSong.duration
        isPlaying = true
        
        // Notify the AdHelper that a song was played (for interstitial ads)
        adHelper.onSongPlayed()
    }
    
    // Function to play previous song
    fun playPreviousSong() {
        if (musicLibrary.songs.isEmpty()) return
        
        // If we're more than 3 seconds into the song, restart it instead
        if (currentPosition > 3000) {
            musicPlayerService.seekTo(0)
            return
        }
        
        val prevIndex = if (currentSongIndex > 0) {
            currentSongIndex - 1
        } else {
            musicLibrary.songs.size - 1 // Loop to the end
        }
        
        currentSongIndex = prevIndex
        val prevSong = musicLibrary.songs[prevIndex]
        currentSong = prevSong
        musicPlayerService.play(prevSong.uri)
        duration = prevSong.duration
        isPlaying = true
        
        // Notify the AdHelper that a song was played (for interstitial ads)
        adHelper.onSongPlayed()
    }
    
    // Check for storage permission
    val storagePermission = rememberPermissionState(
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    )
    
    LaunchedEffect(Unit) {
        if (storagePermission.status.isGranted) {
            musicLibrary.loadSongs()
        } else {
            storagePermission.launchPermissionRequest()
        }
        
        // Set up position tracking
        musicPlayerService.setOnPositionUpdateListener { position ->
            currentPosition = position
        }
        
        // Set up completion listener for "next song" functionality
        musicPlayerService.setOnCompletionListener {
            when (repeatMode) {
                RepeatMode.ONE -> {
                    // Replay the current song
                    currentSong?.let { song ->
                        musicPlayerService.play(song.uri)
                        isPlaying = true
                    }
                }
                RepeatMode.ALL -> {
                    // Play next song and loop back to beginning if at the end
                    playNextSong(true)
                }
                RepeatMode.NONE -> {
                    // Play next song if available, otherwise stop
                    if (currentSongIndex < musicLibrary.songs.size - 1) {
                        playNextSong(true)
                    } else {
                        isPlaying = false
                        currentPosition = 0
                    }
                }
            }
        }
    }
    
    // Request permission when needed
    LaunchedEffect(storagePermission.status.isGranted) {
        if (storagePermission.status.isGranted) {
            musicLibrary.loadSongs()
        }
    }
    
    // Clean up player service
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        onDispose {
            musicPlayerService.cleanUp()
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Now Playing Section
            currentSong?.let { song ->
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Now Playing",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Player Controls
            PlayerControls(
                isPlaying = isPlaying,
                currentPosition = currentPosition,
                duration = duration,
                repeatMode = repeatMode,
                onPlayPauseClick = {
                    if (currentSong != null) {
                        if (isPlaying) {
                            musicPlayerService.pause()
                        } else {
                            if (musicPlayerService.isPaused()) {
                                musicPlayerService.resume()
                            } else {
                                musicPlayerService.play(currentSong!!.uri)
                                
                                // Notify the AdHelper that a song was played (for interstitial ads)
                                adHelper.onSongPlayed()
                            }
                        }
                        isPlaying = !isPlaying
                    }
                },
                onStopClick = {
                    musicPlayerService.stop()
                    isPlaying = false
                    currentPosition = 0
                },
                onPreviousClick = { playPreviousSong() },
                onNextClick = { playNextSong() },
                onRepeatClick = {
                    repeatMode = when (repeatMode) {
                        RepeatMode.NONE -> RepeatMode.ALL
                        RepeatMode.ALL -> RepeatMode.ONE
                        RepeatMode.ONE -> RepeatMode.NONE
                    }
                    musicPlayerService.setRepeatMode(repeatMode)
                },
                onPositionChange = { newPosition ->
                    musicPlayerService.seekTo(newPosition)
                    currentPosition = newPosition
                }
            )
            
            Divider()
            
            // Song List and Banner Ad Container
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Song List
                if (musicLibrary.songs.isEmpty() && storagePermission.status.isGranted) {
                    Text(
                        text = "No music files found on device",
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(musicLibrary.songs) { song ->
                            SongItem(
                                song = song,
                                onSongClick = { selectedSong ->
                                    currentSong = selectedSong
                                    currentSongIndex = musicLibrary.songs.indexOf(selectedSong)
                                    musicPlayerService.play(selectedSong.uri)
                                    duration = selectedSong.duration
                                    isPlaying = true
                                    
                                    // Notify the AdHelper that a song was played (for interstitial ads)
                                    adHelper.onSongPlayed()
                                }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
                
                // Banner Ad at the bottom
                BannerAdView(adUnitId = adHelper.bannerAdUnitId)
            }
        }
    }
} 