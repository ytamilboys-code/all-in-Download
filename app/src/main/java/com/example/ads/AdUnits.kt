package com.example.ads

import com.example.BuildConfig

object AdUnitIds {
    val banner: String
        get() = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/6300978111"
        else "ca-app-pub-5188079514897026/4146251148"
    val interstitial: String
        get() = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/1033173712"
        else "ca-app-pub-5188079514897026/1968031553"
    val rewarded: String
        get() = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/5354046379"
        else "ca-app-pub-5188079514897026/6556792066"
}