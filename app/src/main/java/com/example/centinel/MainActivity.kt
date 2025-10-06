package com.example.centinel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.centinel.ui.theme.CentinelTheme
import com.example.centinel.pages.*
import com.example.centinel.components.NavigationItem
import com.example.centinel.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            CentinelTheme {
                AppScaffold()
            }
        }
    }
}


@Composable
fun AppScaffold() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route?.substringBefore("?")

    val items = listOf(
        NavigationItem("Home", Icons.Filled.Home, Icons.Outlined.Home, Screen.Home.screen),
        NavigationItem("Transactions", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, Screen.Transactions.screen),
        NavigationItem("Budgets", Icons.Filled.PieChart, Icons.Outlined.PieChart, Screen.Budgets.screen),
        NavigationItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, Screen.Settings.screen),
    )

    // Routes where bottom navigation bar and FAB must be hidden
//    val hideChromeRoutes = setOf(Screen.CreateTransaction.screen)
//    val showBottomBar = currentRoute !in hideChromeRoutes
//    val showFab = showBottomBar && (currentRoute == Screen.Home.screen || currentRoute == Screen.Transactions.screen || currentRoute == Screen.Budgets.screen || currentRoute == Screen.Settings.screen)
    // helper to map route -> Screen
    fun routeToScreen(route: String?): Screen? = when (route) {
        Screen.Home.screen -> Screen.Home
        Screen.Transactions.screen -> Screen.Transactions
        Screen.Budgets.screen -> Screen.Budgets
        Screen.Settings.screen -> Screen.Settings
        Screen.CreateTransaction.screen -> Screen.CreateTransaction
        else -> null
    }

    val current = routeToScreen(currentRoute)
    val showBottomBar = current?.showBottomBar ?: true
    val showFab = (current?.showFab == true) && showBottomBar

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.CreateTransaction.screen) },
                    containerColor = Blue,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create Transaction")
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                val isSelected = currentRoute == item.route
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Blue,
                                selectedTextColor = Blue,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.screen,
        modifier = modifier
    ) {
        composable(Screen.Home.screen) { HomeScreen() }
        composable(Screen.Transactions.screen) { TransactionsScreen() }
        composable(Screen.Budgets.screen) { BudgetsScreen() }
        composable(Screen.Settings.screen) { SettingsScreen() }

        // Full-screen create transaction (no bottom bar/FAB)
        composable(Screen.CreateTransaction.screen) {
            CreateTransactionScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAppScaffold() {
    CentinelTheme {
        AppScaffold()
    }
}