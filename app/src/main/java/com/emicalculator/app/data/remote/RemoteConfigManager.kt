package com.emicalculator.app.data.remote

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Firebase Remote Config. Controls ad behaviour remotely so it can be
 * tuned without shipping a new build.
 */
@Singleton
class RemoteConfigManager @Inject constructor(
    private val remoteConfig: FirebaseRemoteConfig
) {

    val bannerAdsEnabled: Boolean get() = remoteConfig.getBoolean("banner_ads_enabled")
    val interstitialFrequency: Int get() = remoteConfig.getLong("interstitial_frequency").toInt()
    val rewardedAdsEnabled: Boolean get() = remoteConfig.getBoolean("rewarded_ads_enabled")
    val premiumPrice: String get() = remoteConfig.getString("premium_price")

    suspend fun fetchAndActivate() {
        runCatching { remoteConfig.fetchAndActivate().await() }
    }
}
