package com.emicalculator.app.data.remote

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages full-screen ads (interstitial + rewarded). Banner ads are handled by
 * a Compose component directly.
 */
@Singleton
class AdManager @Inject constructor(
    private val remoteConfig: RemoteConfigManager
) {

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var calculationCount = 0

    fun initialize(context: Context) {
        MobileAds.initialize(context) {}
    }

    fun preloadAds(context: Context) {
        loadInterstitial(context)
        loadRewarded(context)
    }

    private fun loadInterstitial(context: Context) {
        InterstitialAd.load(
            context,
            AdConfig.INTERSTITIAL,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun loadRewarded(context: Context) {
        RewardedAd.load(
            context,
            AdConfig.REWARDED,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                }
            }
        )
    }

    /** Call after each calculation; shows an interstitial at the configured frequency. */
    fun onCalculationCompleted(activity: Activity) {
        if (!remoteConfig.bannerAdsEnabled) return
        calculationCount++
        if (calculationCount % remoteConfig.interstitialFrequency == 0) {
            showInterstitial(activity)
        }
    }

    private fun showInterstitial(activity: Activity) {
        val ad = interstitialAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial(activity)
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                interstitialAd = null
                loadInterstitial(activity)
            }
        }
        ad.show(activity)
    }

    /** Shows a rewarded ad; [onReward] fires only if the user watches to completion. */
    fun showRewarded(activity: Activity, onReward: () -> Unit) {
        val ad = rewardedAd ?: run {
            onReward()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewarded(activity)
            }
        }
        ad.show(activity) { rewardItem ->
            onReward()
        }
    }
}
