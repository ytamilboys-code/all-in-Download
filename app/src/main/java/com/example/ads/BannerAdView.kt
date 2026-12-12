package com.example.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/** Compose wrapper for a standard AdMob banner. */
@Composable
fun BannerAdView(modifier: Modifier = Modifier) {
    if (!AdsManager.adsAllowed) return
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdUnitIds.banner
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}