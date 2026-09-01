package com.emicalculator.app

import android.app.Application
import android.os.Handler
import android.os.Looper
import com.emicalculator.app.data.remote.AdManager
import com.emicalculator.app.data.remote.RemoteConfigManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class EmiCalculatorApp : Application() {

    @Inject lateinit var adManager: AdManager
    @Inject lateinit var remoteConfig: RemoteConfigManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // MobileAds.initialize must run on the main thread (and is non-blocking).
        adManager.initialize(this)
        // Defer only the network-heavy ad loading to after first frame.
        Handler(Looper.getMainLooper()).postDelayed({
            adManager.preloadAds(this)
        }, 2000)
        scope.launch { remoteConfig.fetchAndActivate() }
    }
}
