package com.example.musicplayer.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAdView(adUnitId: String) {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            // Create an AdView
            AdView(context).apply {
                // Set the ad unit ID
                this.adUnitId = adUnitId
                
                // Set the ad size
                setAdSize(AdSize.BANNER)
                
                // Load an ad
                loadAd(AdRequest.Builder().build())
            }
        }
    )
} 