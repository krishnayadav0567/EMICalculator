package com.emicalculator.app.presentation.navigation

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.presentation.amortization.AmortizationScreen
import com.emicalculator.app.presentation.calculator.CalculatorScreen
import com.emicalculator.app.presentation.compare.CompareScreen
import com.emicalculator.app.presentation.history.HistoryScreen
import com.emicalculator.app.presentation.home.HomeScreen
import com.emicalculator.app.presentation.loans.LoanDetailScreen
import com.emicalculator.app.presentation.loans.MyLoansScreen
import com.emicalculator.app.presentation.partpayment.PartPaymentScreen
import com.emicalculator.app.presentation.result.ResultScreen
import com.emicalculator.app.presentation.settings.SettingsScreen
import com.emicalculator.app.presentation.settings.ThemesScreen
import com.emicalculator.app.presentation.tools.AllToolsScreen
import com.emicalculator.app.presentation.tools.EligibilityScreen
import com.emicalculator.app.presentation.tools.FlatVsReducingScreen
import com.emicalculator.app.presentation.tools.TenureFinderScreen

/** Custom [NavType] for [Double], since navigation 2.8.x has no built-in DoubleType. */
private val DoubleType = object : NavType<Double>(isNullableAllowed = false) {
    override fun get(bundle: Bundle, key: String): Double = bundle.getDouble(key)
    override fun parseValue(value: String): Double = value.toDouble()
    override fun put(bundle: Bundle, key: String, value: Double) = bundle.putDouble(key, value)
    override fun serializeAsValue(value: Double): String = value.toString()
}

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val color: Color
)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Home", Icons.Default.Home, AppPalette.Primary),
    BottomItem(Routes.LOANS, "My Loans", Icons.Default.AccountBalance, AppPalette.Primary),
    BottomItem(Routes.HISTORY, "History", Icons.Default.History, AppPalette.Primary),
    BottomItem(Routes.SETTINGS, "Settings", Icons.Default.Settings, AppPalette.Primary)
)

private val bottomBarRoutes = bottomItems.map { it.route }.toSet()

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (showBottomBar) AppBottomBar(navController, currentRoute)
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onCalculate = { navController.navigate(Routes.CALCULATOR) },
                    onPartPayment = { navController.navigate(Routes.PART_PAYMENT) },
                    onCompare = { navController.navigate(Routes.COMPARE) },
                    onEligibility = { navController.navigate(Routes.ELIGIBILITY) },
                    onAllTools = { navController.navigate(Routes.ALL_TOOLS) },
                    onOpenHistory = {
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onViewAllLoans = {
                        navController.navigate(Routes.LOANS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.LOANS) {
                MyLoansScreen(
                    onOpenLoan = { id -> navController.navigate(Routes.loanDetail(id)) },
                    onOpenCalculator = { navController.navigate(Routes.CALCULATOR) }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onOpenCalculator = { navController.navigate(Routes.CALCULATOR) })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onOpenThemes = { navController.navigate(Routes.THEMES) })
            }
            composable(Routes.THEMES) {
                ThemesScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.CALCULATOR) {
                CalculatorScreen(
                    onNavigateAmortization = { p, r, t ->
                        navController.navigate(Routes.amortization(p, r, t))
                    },
                    onNavigateLoans = {
                        navController.navigate(Routes.LOANS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                Routes.RESULT,
                arguments = listOf(
                    navArgument("principal") { type = DoubleType },
                    navArgument("rate") { type = DoubleType },
                    navArgument("tenure") { type = NavType.IntType },
                    navArgument("mode") { type = NavType.StringType }
                )
            ) {
                ResultScreen(
                    onBack = { navController.popBackStack() },
                    onAmortization = { p, r, t ->
                        navController.navigate(Routes.amortization(p, r, t))
                    }
                )
            }
            composable(
                Routes.AMORTIZATION,
                arguments = listOf(
                    navArgument("principal") { type = DoubleType },
                    navArgument("rate") { type = DoubleType },
                    navArgument("tenure") { type = NavType.IntType }
                )
            ) {
                AmortizationScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.PART_PAYMENT) {
                PartPaymentScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.COMPARE) {
                CompareScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ELIGIBILITY) {
                EligibilityScreen(
                    onBack = { navController.popBackStack() },
                    onCalculateWithAmount = { navController.navigate(Routes.CALCULATOR) }
                )
            }
            composable(Routes.FLAT_VS_REDUCING) {
                FlatVsReducingScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ALL_TOOLS) {
                AllToolsScreen(
                    onBack = { navController.popBackStack() },
                    onCalculate = { navController.navigate(Routes.CALCULATOR) },
                    onCompare = { navController.navigate(Routes.COMPARE) },
                    onPartPayment = { navController.navigate(Routes.PART_PAYMENT) },
                    onEligibility = { navController.navigate(Routes.ELIGIBILITY) },
                    onFlatVsReducing = { navController.navigate(Routes.FLAT_VS_REDUCING) },
                    onTenureFinder = { navController.navigate(Routes.TENURE_FINDER) }
                )
            }
            composable(Routes.TENURE_FINDER) {
                TenureFinderScreen(onBack = { navController.popBackStack() })
            }
            composable(
                Routes.LOAN_DETAIL,
                arguments = listOf(navArgument("loanId") { type = NavType.LongType })
            ) {
                LoanDetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun AppBottomBar(navController: NavHostController, currentRoute: String?) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer)) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
            bottomItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 3.dp)
                                        .width(36.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
