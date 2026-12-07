package com.emicalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.EmiCalculatorTheme
import com.emicalculator.app.presentation.navigation.AppNavGraph
import com.emicalculator.app.presentation.navigation.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            EmiCalculatorTheme(
                mode = settings.themeMode,
                colorTheme = settings.colorTheme,
                cardCornerStyle = settings.cardCornerStyle
            ) {
                AppNavGraph()
            }
        }
    }
}
