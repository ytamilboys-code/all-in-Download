package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableIntStateOf
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.gms.ads.OnUserEarnedRewardListener

/** Loads and shows the AdMob banner, interstitial and rewarded-interstitial ads. */
object AdsManager {
    private const val TAG = "AdsManager"

    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedInterstitialAd? = null
    private var loadingInterstitial = false
    private var loadingRewarded = false
    private var canRequestAds = false
    val consentRevision = mutableIntStateOf(0)

    val adsAllowed: Boolean
        get() = canRequestAds

    val privacyOptionsRequired: Boolean
        get() = ConsentManager.privacyOptionsRequired

    fun showPrivacyOptions(activity: Activity) {
        ConsentManager.showPrivacyOptions(activity) { allowed ->
            canRequestAds = allowed
            consentRevision.intValue++
            if (!allowed) {
                interstitial = null
                rewarded = null
            }
        }
    }

    fun initialize(activity: Activity, onComplete: () -> Unit = {}) {
        ConsentManager.gather(activity) { allowed ->
            canRequestAds = allowed
            if (allowed) {
                MobileAds.initialize(activity) {
                    loadInterstitial(activity)
                    loadRewarded(activity)
                    activity.runOnUiThread(onComplete)
                }
            } else {
                activity.runOnUiThread(onComplete)
            }
        }
    }

    fun loadInterstitial(context: Context) {
        if (!canRequestAds) return
        if (interstitial != null || loadingInterstitial) return
        loadingInterstitial = true
        InterstitialAd.load(
            context,
            AdUnitIds.interstitial,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    loadingInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial failed to load: ${error.message}")
                    interstitial = null
                    loadingInterstitial = false
                }
            }
        )
    }

    fun showInterstitial(activity: Activity, onDismissed: () -> Unit = {}) {
        val ad = interstitial
        if (ad == null) {
            loadInterstitial(activity)
            onDismissed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null
                loadInterstitial(activity)
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitial = null
                loadInterstitial(activity)
                onDismissed()
            }
        }
        ad.show(activity)
    }

    fun loadRewarded(context: Context) {
        if (!canRequestAds) return
        if (rewarded != null || loadingRewarded) return
        loadingRewarded = true
        RewardedInterstitialAd.load(
            context,
            AdUnitIds.rewarded,
            AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewarded = ad
                    loadingRewarded = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Rewarded failed to load: ${error.message}")
                    rewarded = null
                    loadingRewarded = false
                }
            }
        )
    }

    fun showRewarded(activity: Activity, onReward: () -> Unit = {}) {
        val ad = rewarded
        if (ad == null) {
            Toast.makeText(activity, "Ad not ready yet. Please try again.", Toast.LENGTH_SHORT).show()
            loadRewarded(activity)
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewarded = null
                loadRewarded(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewarded = null
                loadRewarded(activity)
            }
        }
        ad.show(activity, object : OnUserEarnedRewardListener {
            override fun onUserEarnedReward(rewardItem: com.google.android.gms.ads.rewarded.RewardItem) {
                onReward()
            }
        })
    }
}