package com.example.centinel

import UpdateBudgetViewModel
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.centinel.components.NavigationItem
import com.example.centinel.pages.*
import com.example.centinel.ui.theme.*
import com.example.centinel.viewmodel.CreateBudgetViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.centinel.validation.BudgetValidatorImpl
import com.example.centinel.validation.CategoryValidatorImpl
import com.example.centinel.validation.TemplateValidatorImpl
import com.example.centinel.validation.TransactionValidatorImpl
import com.example.centinel.validation.WalletValidatorImpl
import com.example.centinel.viewmodel.CreateCategoryViewModel
import com.example.centinel.viewmodel.CreateTemplateViewModel
import com.example.centinel.viewmodel.CreateTransactionViewModel
import com.example.centinel.viewmodel.CreateWalletViewModel
import com.example.centinel.viewmodel.ForgotPasswordViewModel
import com.example.centinel.viewmodel.SignInViewModel
import com.example.centinel.viewmodel.SignUpViewModel
import com.example.centinel.viewmodel.UpdateCategoryViewModel
import com.example.centinel.viewmodel.UpdateTemplateViewModel
import com.example.centinel.viewmodel.UpdateTransactionViewModel
import com.example.centinel.viewmodel.UpdateWalletViewModel

//Root Activity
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

        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            // This is what makes light mode stop forcing a white background
            window.isNavigationBarContrastEnforced = false
        }


        setContent {
            CentinelTheme {
                AppRoot()
            }
        }
    }
}

//Graph object to separate main graph and full-screen routes
object Graph {
    const val MAIN = "graph_main"
}

//Root NavHost
@Composable
fun AppRoot() {
    val rootNavController = rememberNavController()

    // initialize ViewModels
    val signInViewModel: SignInViewModel = viewModel()
    val signUpViewModel: SignUpViewModel = viewModel()
    val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()

    NavHost(
        navController = rootNavController,
        startDestination = Screen.SignIn.screen
        //startDestination = Graph.MAIN //for easy debugging, lets go straight to home page for now
    ) {

        composable(Screen.SignUp.screen) {
            SignUpScreen(
                viewModel=signUpViewModel,
                onSignUpSuccess = { rootNavController.navigate(Graph.MAIN) { popUpTo(0); launchSingleTop = true } },
                onGoogle = { /* TODO */ },
                onGoToSignIn = { rootNavController.navigate(Screen.SignIn.screen) }
            )
        }
        composable(Screen.SignIn.screen) {
            SignInScreen(
                viewModel = signInViewModel,
                onSignIn = { rootNavController.navigate(Graph.MAIN) { popUpTo(0); launchSingleTop = true } },
                onForgotPassword = { rootNavController.navigate(Screen.ForgotPassword.screen) },
                onGoogle = { /* TODO */ },
                onGoToSignUp = { rootNavController.navigate(Screen.SignUp.screen) }
            )
        }
        composable(Screen.ForgotPassword.screen) {
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onSendReset = { /* TODO */ },
                onGoToSignIn = { rootNavController.navigate(Screen.SignIn.screen) }
            )
        }
        composable(Screen.Lock.screen) {
            LockScreen(
                onUseBiometric = {
                    rootNavController.navigate(Graph.MAIN) {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                /* TODO trigger BiometricPrompt */
                },
                onUsePin = {
                    rootNavController.navigate(Graph.MAIN) {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }
            )
        }

        // Main graph (with bottom bar and FAB)
        composable(Graph.MAIN) {
            MainScaffold(rootNavController = rootNavController)
        }

        // Full-screen (no bottom bar/FAB)
        composable(Screen.CreateTransaction.screen) {
            val viewModel: CreateTransactionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CreateTransactionViewModel(
                            validator = TransactionValidatorImpl()
                        ) as T
                    }
                }
            )
            CreateTransactionScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { transaction ->
                    // TODO: save to repo / db
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.Wallets.screen) {
            WalletsScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateWallet = { rootNavController.navigate(Screen.CreateWallet.screen) },
                onOpenWallet = { rootNavController.navigate(Screen.WalletTransactions.screen) }
            )
        }

        composable(Screen.CreateWallet.screen) {
            val viewModel: CreateWalletViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CreateWalletViewModel(
                            validator = WalletValidatorImpl()
                        ) as T
                    }
                }
            )

            CreateWalletScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { wallet ->
                    // TODO: save to repo / db
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.WalletTransactions.screen) {
            WalletTransactionsScreen(
                onBack = { rootNavController.popBackStack() },
                walletName = "GCash",
                onUpdateWallet = { rootNavController.navigate(Screen.UpdateWallet.screen) },
                onOpenTransaction = { rootNavController.navigate(Screen.UpdateTransaction.screen) }
            )
        }

        composable(Screen.UpdateWallet.screen) {
            val viewModel: UpdateWalletViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return UpdateWalletViewModel(
                            validator = WalletValidatorImpl()
                        ) as T
                    }
                }
            )

            UpdateWalletScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { updatedWallet ->
                    // TODO: update repo / db
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.UpdateTransaction.screen) {
            val viewModel: UpdateTransactionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return UpdateTransactionViewModel(
                            validator = TransactionValidatorImpl()
                        ) as T
                    }
                }
            )
            UpdateTransactionScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { updatedTransaction ->
                    // TODO: update repo / db
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.CreateBudget.screen) {

            val viewModel: CreateBudgetViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CreateBudgetViewModel(
                            validator = BudgetValidatorImpl()
                        ) as T
                    }
                }
            )

            CreateBudgetScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { budget ->
                    // TODO: save to repository / database
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.UpdateBudget.screen) {

            val viewModel: UpdateBudgetViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return UpdateBudgetViewModel(
                            validator = BudgetValidatorImpl()
                        ) as T
                    }
                }
            )

            UpdateBudgetScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { updatedBudget ->
                    // TODO: update to repository / database
                    rootNavController.popBackStack()
                }
            )
        }


        composable(Screen.BudgetTransactions.screen) {
            BudgetTransactionsScreen(
                onBack = { rootNavController.popBackStack() },
                budgetName = "Monthly Groceries",
                onUpdateBudget = { rootNavController.navigate(Screen.UpdateBudget.screen) },
                onOpenTransaction = { rootNavController.navigate(Screen.UpdateTransaction.screen) }
            )
        }

        composable(Screen.Templates.screen) {
            TemplatesScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateTemplate = { rootNavController.navigate(Screen.CreateTemplate.screen) },
                onOpenTemplate = { rootNavController.navigate(Screen.UpdateTemplate.screen) }
            )
        }

        composable(Screen.CreateTemplate.screen) {
            val viewModel: CreateTemplateViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CreateTemplateViewModel(
                            validator = TemplateValidatorImpl()
                        ) as T
                    }
                }
            )

            CreateTemplateScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { template ->
                    // TODO: save to repository
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.UpdateTemplate.screen) {
            val viewModel: UpdateTemplateViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return UpdateTemplateViewModel(
                            validator = TemplateValidatorImpl()
                        ) as T
                    }
                }
            )

            UpdateTemplateScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = { template ->
                    // TODO: update repository
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.Categories.screen) {
            CategoriesScreen(
                onBack = { rootNavController.popBackStack() },
                onCreateCategory = { rootNavController.navigate(Screen.CreateCategory.screen) },
                onOpenCategory = { rootNavController.navigate(Screen.UpdateCategory.screen) }
            )
        }

        composable(Screen.CreateCategory.screen) {
            val viewModel: CreateCategoryViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CreateCategoryViewModel(
                            validator = CategoryValidatorImpl()
                        ) as T
                    }
                }
            )

            CreateCategoryScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = {
                    // TODO: save category
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.UpdateCategory.screen) {
            val viewModel: UpdateCategoryViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return UpdateCategoryViewModel(
                            validator = CategoryValidatorImpl()
                        ) as T
                    }
                }
            )

            UpdateCategoryScreen(
                viewModel = viewModel,
                onBack = { rootNavController.popBackStack() },
                onSave = {
                    // TODO: update category
                    rootNavController.popBackStack()
                }
            )
        }

    }
}


//Main Scaffold with its own tab NavHost
@Composable
fun MainScaffold(rootNavController: NavHostController) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = listOf(
        NavigationItem("Home", Icons.Filled.Home, Icons.Outlined.Home, Screen.Home.screen),
        NavigationItem("Transactions", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, Screen.Transactions.screen),
        NavigationItem("Budgets", Icons.Filled.PieChart, Icons.Outlined.PieChart, Screen.Budgets.screen),
        NavigationItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, Screen.Settings.screen)
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { rootNavController.navigate(Screen.CreateTransaction.screen) },
                containerColor = Blue,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Transaction")
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(item.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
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
            startDestination = Screen.Home.screen,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.screen) {
                HomeScreen(
                    onViewAllWallets = { rootNavController.navigate(Screen.Wallets.screen) },
                    onOpenWallet = { rootNavController.navigate(Screen.WalletTransactions.screen) }
                )
            }
            //composable(Screen.Home.screen) { HomeScreen() }
            composable(Screen.Transactions.screen) {
                TransactionsScreen(
                    onOpenTransaction = {
                        rootNavController.navigate(Screen.UpdateTransaction.screen)
                    }
                )
            }

            //composable(Screen.Budgets.screen) { BudgetsScreen() }
            composable(Screen.Budgets.screen) {
                BudgetsScreen(
                    onCreateBudget = {
                        rootNavController.navigate(Screen.CreateBudget.screen)
                    },
                    onOpenBudget = {
                        rootNavController.navigate(Screen.BudgetTransactions.screen)
                    }
                )
            }

            composable(Screen.Settings.screen) {
                SettingsScreen(
                    onManageCategories = { rootNavController.navigate(Screen.Categories.screen) },
                    onManageTemplates = { rootNavController.navigate(Screen.Templates.screen) }
                )
            }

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