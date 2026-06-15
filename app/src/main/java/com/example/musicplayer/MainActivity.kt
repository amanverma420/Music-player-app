package com.example.musicplayer

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.musicplayer.ui.screens.MusicPlayerScreen
import com.example.musicplayer.ui.theme.MusicPlayerTheme
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.initialization.InitializationStatus

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"
    
    // Create AdHelper instance
    lateinit var adHelper: AdHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize the Mobile Ads SDK
        MobileAds.initialize(this) { initializationStatus: InitializationStatus ->
            Log.d(TAG, "AdMob initialization status: $initializationStatus")
        }
        
        // Initialize AdHelper
        adHelper = AdHelper(this)
        
        enableEdgeToEdge()
        setContent {
            MusicPlayerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MusicPlayerScreen(adHelper)
                }
            }
        }
    }
}