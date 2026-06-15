package com.example.musicplayer

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdHelper(private val context: Context) {
    private val TAG = "AdHelper"
    
    // Banner ad unit ID
    val bannerAdUnitId = "ca-app-pub-1593599027594266/7031966725"
    
    // Interstitial ad
    private var interstitialAd: InterstitialAd? = null
    private val interstitialAdUnitId = "ca-app-pub-1593599027594266/7857963239"
    
    // Counter to track when to show interstitial ads
    private var songPlayCount = 0
    private val showInterstitialAfterCount = 5 // Show interstitial after every 5 song plays
    
    init {
        // Initialize the Mobile Ads SDK
        MobileAds.initialize(context) { status ->
            Log.d(TAG, "Mobile Ads initialization status: $status")
        }
        
        // Load interstitial ad
        loadInterstitialAd()
    }
    
    // Method to create ad request
    fun createAdRequest(): AdRequest {
        return AdRequest.Builder().build()
    }
    
    // Load interstitial ad
    private fun loadInterstitialAd() {
        val adRequest = createAdRequest()
        
        InterstitialAd.load(
            context,
            interstitialAdUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.e(TAG, "Interstitial ad failed to load: ${adError.message}")
                    interstitialAd = null
                }
                
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded successfully")
                    interstitialAd = ad
                    setupInterstitialCallbacks()
                }
            }
        )
    }
    
    // Setup callbacks for interstitial ad
    private fun setupInterstitialCallbacks() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Interstitial ad was dismissed")
                // Load a new ad for next time
                loadInterstitialAd()
            }
            
            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                // Load a new ad for next time
                loadInterstitialAd()
            }
            
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Interstitial ad showed full screen content")
                // Ad was shown, set to null until next load
                interstitialAd = null
            }
        }
    }
    
    // Call this when a song is played
    fun onSongPlayed() {
        songPlayCount++
        
        // Check if we should show an interstitial ad
        if (songPlayCount >= showInterstitialAfterCount) {
            showInterstitialAdIfAvailable()
            songPlayCount = 0 // Reset counter
        }
    }
    
    // Show interstitial ad if available
    fun showInterstitialAdIfAvailable() {
        if (interstitialAd != null) {
            Log.d(TAG, "Showing interstitial ad")
            interstitialAd?.show(context as android.app.Activity)
        } else {
            Log.d(TAG, "Interstitial ad not ready yet, loading a new one")
            loadInterstitialAd()
        }
    }
} 