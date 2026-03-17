package com.example.centinel

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.centinel.ui.components.NavigationItem
import com.example.centinel.data.WalletEditOrigin
import com.example.centinel.data.repository.interfaces.BudgetRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.NotificationRepository
import com.example.centinel.data.repository.interfaces.ReminderRepository
import com.example.centinel.data.repository.interfaces.StreakRepository
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import com.example.centinel.ui.pages.BudgetTransactionsScreen
import com.example.centinel.ui.pages.BudgetsScreen
import com.example.centinel.ui.pages.CategoriesScreen
import com.example.centinel.ui.pages.CreateBudgetScreen
import com.example.centinel.ui.pages.CreateCategoryScreen
import com.example.centinel.ui.pages.CreateTemplateScreen
import com.example.centinel.ui.pages.CreateTransactionScreen
import com.example.centinel.ui.pages.CreateWalletScreen
import com.example.centinel.ui.pages.ForgotPasswordScreen
import com.example.centinel.ui.pages.HomeScreen
import com.example.centinel.ui.pages.Screen
import com.example.centinel.ui.pages.SettingsScreen
import com.example.centinel.ui.pages.SignInScreen
import com.example.centinel.ui.pages.SignUpScreen
import com.example.centinel.ui.pages.TemplatesScreen
import com.example.centinel.ui.pages.TransactionsScreen
import com.example.centinel.ui.pages.UpdateBudgetScreen
import com.example.centinel.ui.pages.UpdateCategoryScreen
import com.example.centinel.ui.pages.UpdateTemplateScreen
import com.example.centinel.ui.pages.UpdateTransactionScreen
import com.example.centinel.ui.pages.UpdateWalletScreen
import com.example.centinel.ui.pages.WalletTransactionsScreen
import com.example.centinel.ui.pages.WalletsScreen
import com.example.centinel.ui.theme.*
import com.example.centinel.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

//Root Activity
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userRepository: UserRepository
    @Inject lateinit var walletRepository: WalletRepository
    @Inject lateinit var categoryRepository: CategoryRepository
    @Inject lateinit var transactionRepository: TransactionRepository
    @Inject lateinit var budgetRepository: BudgetRepository
    @Inject lateinit var templateRepository: TemplateRepository
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var notificationRepository: NotificationRepository
    @Inject lateinit var streakRepository: StreakRepository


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

        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // This is what makes light mode stop forcing a white background
            window.isNavigationBarContrastEnforced = false
        }

//        DatabaseSeeder.seedAll(
//            userRepository,
//            walletRepository,
//            categoryRepository,
//            transactionRepository,
//            budgetRepository,
//            templateRepository,
//            reminderRepository,
//            notificationRepository,
//            streakRepository
//        )

        setContent {
            CentinelTheme {
                AppRoot()
            }
        }
    }
}

// Graph object to separate main graph and full-screen routes
object Graph {
    const val AUTH = "graph_auth"
    const val MAIN = "graph_main"
}

// Root NavHost
@Composable
fun AppRoot(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val rootNavController = rememberNavController()
    val isLoggedIn = authViewModel.isUserLoggedIn()

    NavHost(
        navController = rootNavController,
       // startDestination = Graph.MAIN //for easy debugging, lets go straight to home page for now
        startDestination = if (isLoggedIn) Graph.MAIN else Graph.AUTH
    ) {
        // Auth scaffold
        composable(Graph.AUTH) {
            AuthScaffold(rootNavController = rootNavController)
        }

        // Main scaffold (with bottom bar and FAB)
        composable(Graph.MAIN) {
            MainScaffold(rootNavController = rootNavController)
        }

        // Root Screens

        // Wallets
        composable<Screen.Wallets> {
            WalletsScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateWallet = {
                    rootNavController.navigate(Screen.CreateWallet)
                },
                onOpenWallet = { walletId ->
                    rootNavController.navigate(
                        Screen.WalletTransactions(walletId)
                    )
                }
            )
        }

        composable<Screen.CreateWallet> {
            CreateWalletScreen(
                onBack = { rootNavController.popBackStack() }
            )
        }

        composable<Screen.WalletTransactions> { entry ->
            val args = entry.toRoute<Screen.WalletTransactions>()

            WalletTransactionsScreen(
                walletId = args.walletId,
                onBack = { rootNavController.popBackStack() },
                onUpdateWallet = {
                    rootNavController.navigate(
                        Screen.UpdateWallet(
                            walletId = args.walletId,
                            origin = WalletEditOrigin.WALLETS
                        )
                    )
                },
                onOpenTransaction = { transactionId ->
                    rootNavController.navigate(
                        Screen.UpdateTransaction(transactionId)
                    )
                }
            )
        }

        composable<Screen.UpdateWallet> { entry ->
            val args = entry.toRoute<Screen.UpdateWallet>()

            UpdateWalletScreen(
                walletId = args.walletId,
                onBack = { rootNavController.popBackStack() },
                onDeleted = {
                    when (args.origin) {
                        WalletEditOrigin.HOME -> {
                            // Go back to Home Screen
                            rootNavController.navigate(Graph.MAIN) {
                                popUpTo(Graph.MAIN) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }

                        WalletEditOrigin.WALLETS -> {
                            // Go back to Wallets Screen
                            rootNavController.navigate(Screen.Wallets) {
                                popUpTo(Graph.MAIN) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            )
        }

        // Transactions
        composable<Screen.CreateTransaction> {
            CreateTransactionScreen(
                onBack = { rootNavController.popBackStack() }
            )
        }

        composable<Screen.UpdateTransaction> { entry ->
            val args = entry.toRoute<Screen.UpdateTransaction>()

            UpdateTransactionScreen(
                transactionId = args.transactionId,
                onBack = { rootNavController.popBackStack() },
                onDeleted = {
                    rootNavController.popBackStack()
                }
            )
        }

        // Budgets
        composable<Screen.CreateBudget> {
            CreateBudgetScreen(
                onBack = { rootNavController.popBackStack() }
            )
        }

        composable<Screen.UpdateBudget> { entry ->
            val args = entry.toRoute<Screen.UpdateBudget>()

            UpdateBudgetScreen(
                budgetId = args.budgetId,
                onBack = { rootNavController.popBackStack() },
                onDeleted = {
                    rootNavController.navigate(Graph.MAIN) {
                        popUpTo(Graph.MAIN) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }

            )
        }

        composable<Screen.BudgetTransactions> { entry ->
            val args = entry.toRoute<Screen.BudgetTransactions>()

            BudgetTransactionsScreen(
                budgetId = args.budgetId,
                onBack = { rootNavController.popBackStack() },
                onUpdateBudget = {
                    rootNavController.navigate(
                        Screen.UpdateBudget(
                            budgetId = args.budgetId
                        )
                    )
                },
                onOpenTransaction = { transactionId ->
                    rootNavController.navigate(
                        Screen.UpdateTransaction(transactionId)
                    )
                }
            )
        }

        // Templates
        composable<Screen.Templates> {
            TemplatesScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateTemplate = {
                    rootNavController.navigate(Screen.CreateTemplate)
                },
                onOpenTemplate = { templateId ->
                    rootNavController.navigate(
                        Screen.UpdateTemplate(templateId)
                    )
                }
            )
        }

        composable<Screen.CreateTemplate> {
            CreateTemplateScreen(
                onBack = { rootNavController.popBackStack() }
            )
        }

        composable<Screen.UpdateTemplate> { entry ->
            val args = entry.toRoute<Screen.UpdateTemplate>()

            UpdateTemplateScreen(
                templateId = args.templateId,
                onBack = { rootNavController.popBackStack() },
                onDeleted = {
                    rootNavController.popBackStack()
                }
            )
        }

        // Categories
        composable<Screen.Categories> {
            CategoriesScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateCategory = { type ->
                    rootNavController.navigate(Screen.CreateCategory(type))
                },
                onOpenCategory = { id ->
                    rootNavController.navigate(Screen.UpdateCategory(id))
                }
            )
        }

        composable<Screen.CreateCategory> { entry ->
            val args = entry.toRoute<Screen.CreateCategory>()

            CreateCategoryScreen(
                initialType = args.type,
                onBack = { rootNavController.popBackStack() }
            )
        }

        composable<Screen.UpdateCategory> { entry ->
            val args = entry.toRoute<Screen.UpdateCategory>()

            UpdateCategoryScreen(
                categoryId = args.categoryId,
                onBack = { rootNavController.popBackStack() }
            )
        }
    }
}


// Main Scaffold with its own tab NavHost
@Composable
fun MainScaffold(rootNavController: NavHostController) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()

    val tabs = listOf(
        NavigationItem("Home", Icons.Filled.Home, Icons.Outlined.Home, Screen.Home),
        NavigationItem("Transactions", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, Screen.Transactions),
        NavigationItem("Budgets", Icons.Filled.PieChart, Icons.Outlined.PieChart, Screen.Budgets),
        NavigationItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, Screen.Settings)
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { rootNavController.navigate(Screen.CreateTransaction) },
                containerColor = Blue,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Transaction")
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { item ->
                    val selected = backStackEntry?.destination?.route ==
                            item.screen::class.qualifiedName
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(item.screen) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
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
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Screen.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Home page
            composable<Screen.Home> {
                HomeScreen(
                    onViewAllWallets = {
                        rootNavController.navigate(Screen.Wallets)
                    },
                    onOpenWallet = { walletId ->
                        rootNavController.navigate(
                            Screen.WalletTransactions(walletId)
                        )
                    }
                )
            }

            // Transactions page
            composable<Screen.Transactions> {
                TransactionsScreen(
                    onOpenTransaction = { transactionId ->
                        rootNavController.navigate(
                            Screen.UpdateTransaction(transactionId)
                        )
                    }
                )
            }

            // Budgets page
            composable<Screen.Budgets> {
                BudgetsScreen(
                    onCreateBudget = {
                        rootNavController.navigate(Screen.CreateBudget)
                    },
                    onOpenBudget = { budgetId ->
                        rootNavController.navigate(
                            Screen.BudgetTransactions(budgetId)
                        )
                    }
                )
            }

            // Settings page
            composable<Screen.Settings> {
                SettingsScreen(
                    onSignOut = {
                        rootNavController.navigate(Graph.AUTH) {
                            popUpTo(Graph.MAIN) { inclusive = true }
                            launchSingleTop = true
                        }
                        // rootNavController.navigate(Screen.SignIn)
                    },
                    onManageCategories = {
                        rootNavController.navigate(Screen.Categories)
                    },
                    onManageTemplates = {
                        rootNavController.navigate(Screen.Templates)
                    }
                )
            }
        }
    }
}

@Composable
fun AuthScaffold(
    rootNavController: NavHostController
) {
    val authNavController = rememberNavController()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->

        NavHost(
            navController = authNavController,
            startDestination = Screen.SignIn,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable<Screen.SignIn> {
                SignInScreen(
                    onSignIn = {
                        rootNavController.navigate(Graph.MAIN) {
                            popUpTo(Graph.AUTH) { inclusive = true }
                        }
                    },
                    onForgotPassword = {
                        authNavController.navigate(Screen.ForgotPassword)
                    },
                    onGoToSignUp = {
                        authNavController.navigate(Screen.SignUp)
                    }
                )
            }

            composable<Screen.SignUp> {
                SignUpScreen(
                    onSignUp = {
                        rootNavController.navigate(Graph.MAIN) {
                            popUpTo(Graph.AUTH) { inclusive = true }
                        }
                    },
                    onGoToSignIn = {
                        authNavController.navigate(Screen.SignIn)
                    }
                )
            }

            composable<Screen.ForgotPassword> {
                ForgotPasswordScreen(
                    onSendReset = { },
                    onGoToSignIn = {
                        authNavController.navigate(Screen.SignIn)
                    }
                )
            }

            // Screen Lock (pending feature)
//        composable<Screen.Lock> {
//            LockScreen(
//                onUseBiometric = {
//                    rootNavController.navigate(Graph.MAIN) {
//                        popUpTo(0)
//                        launchSingleTop = true
//                    }
//                },
//                onUsePin = {
//                    rootNavController.navigate(Graph.MAIN) {
//                        popUpTo(0)
//                        launchSingleTop = true
//                    }
//                }
//            )
//        }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAppScaffold() {
    CentinelTheme {
        AppRoot()
    }
}