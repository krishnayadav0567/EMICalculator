package com.emicalculator.app.presentation.navigation

import android.os.Bundle
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

/** Custom [NavType] for [Double], since navigation 2.8.x has no built-in DoubleType. */
private val DoubleType = object : NavType<Double>(isNullableAllowed = false) {
    override fun get(bundle: Bundle, key: String): Double? = bundle.get(key) as? Double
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
    BottomItem(Routes.LOANS, "My Loans", Icons.Default.AccountBalance, AppPalette.AccentOrange),
    BottomItem(Routes.HISTORY, "History", Icons.Default.History, AppPalette.AccentTeal),
    BottomItem(Routes.SETTINGS, "Settings", Icons.Default.Settings, AppPalette.AccentPurple)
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
                    onOpenLoan = { id -> navController.navigate(Routes.loanDetail(id)) },
                    onViewAllLoans = { navController.navigate(Routes.LOANS) }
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
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.CALCULATOR) {
                CalculatorScreen(
                    onNavigateResult = { p, r, t, m ->
                        navController.navigate(Routes.result(p, r, t, m))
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
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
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
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = item.color,
                    selectedTextColor = item.color,
                    indicatorColor = item.color.copy(alpha = 0.15f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
