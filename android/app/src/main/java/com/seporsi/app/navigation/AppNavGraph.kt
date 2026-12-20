package com.seporsi.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.seporsi.app.AppContainer
import com.seporsi.app.core.session.Session
import com.seporsi.app.core.ui.components.SeporsiBottomBar
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.feature.auth.LoginScreen
import com.seporsi.app.feature.auth.LoginViewModel
import com.seporsi.app.feature.auth.RegisterScreen
import com.seporsi.app.feature.auth.RegisterViewModel
import com.seporsi.app.feature.dashboard.DashboardScreen
import com.seporsi.app.feature.dashboard.DashboardViewModel
import com.seporsi.app.feature.menu.CategoryViewModel
import com.seporsi.app.feature.menu.MenuFormScreen
import com.seporsi.app.feature.menu.MenuFormViewModel
import com.seporsi.app.feature.menu.MenuListScreen
import com.seporsi.app.feature.menu.MenuListViewModel
import com.seporsi.app.feature.more.MoreScreen
import com.seporsi.app.feature.more.UserManagementScreen
import com.seporsi.app.feature.more.UserViewModel
import com.seporsi.app.feature.orders.OrderDetailScreen
import com.seporsi.app.feature.orders.OrderDetailViewModel
import com.seporsi.app.feature.orders.OrderFormScreen
import com.seporsi.app.feature.orders.OrderFormViewModel
import com.seporsi.app.feature.orders.OrderListScreen
import com.seporsi.app.feature.orders.OrderListViewModel
import com.seporsi.app.feature.report.ReportScreen
import com.seporsi.app.feature.report.ReportViewModel

private sealed interface SessionLoadState {
    data object Loading : SessionLoadState
    data class Loaded(val session: Session?) : SessionLoadState
}

@Composable
fun AppNavGraph(container: AppContainer) {
    val sessionFlowState by container.sessionStore.session.collectAsStateWithLifecycle(
        initialValue = null,
    )
    var sessionState by remember { mutableStateOf<SessionLoadState>(SessionLoadState.Loading) }

    LaunchedEffect(Unit) {
        container.sessionStore.session.collect { session ->
            sessionState = SessionLoadState.Loaded(session)
        }
    }

    val loaded = sessionState as? SessionLoadState.Loaded
    if (loaded == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Krem50)
        )
        return
    }

    val navController = rememberNavController()
    val startDestination = remember {
        if (loaded.session != null) Routes.DASHBOARD else Routes.LOGIN
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Reactive session guard: redirect to Login whenever token disappears, and to Dashboard after login.
    LaunchedEffect(sessionFlowState) {
        val route = navController.currentBackStackEntry?.destination?.route
        if (sessionFlowState == null && route != null && route != Routes.LOGIN && route != Routes.REGISTER) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (sessionFlowState != null && (route == Routes.LOGIN || route == Routes.REGISTER)) {
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val showBottomBar = currentRoute in setOf(
        Routes.DASHBOARD,
        Routes.ORDERS,
        Routes.MENU,
        Routes.MORE,
    )

    var loginBannerMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = Krem50,
        bottomBar = {
            if (showBottomBar) {
                SeporsiBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { target ->
                        navController.navigate(target) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.LOGIN) {
                val vm: LoginViewModel = viewModel(
                    factory = simpleFactory {
                        LoginViewModel(container.authRepository, container.sessionStore)
                    }
                )
                LoginScreen(
                    viewModel = vm,
                    initialMessage = loginBannerMessage,
                    onInitialMessageShown = { loginBannerMessage = null },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                )
            }

            composable(Routes.REGISTER) {
                val vm: RegisterViewModel = viewModel(
                    factory = simpleFactory {
                        RegisterViewModel(container.authRepository)
                    }
                )
                RegisterScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onRegistered = { msg ->
                        loginBannerMessage = msg
                        navController.popBackStack()
                    },
                )
            }

            composable(Routes.DASHBOARD) {
                val vm: DashboardViewModel = viewModel(
                    factory = simpleFactory {
                        DashboardViewModel(container.dashboardRepository, container.sessionStore)
                    }
                )
                DashboardScreen(
                    viewModel = vm,
                    onOrderClick = { id -> navController.navigate(Routes.orderDetail(id)) },
                    onNewOrderClick = { navController.navigate(Routes.ORDER_NEW) },
                )
            }
            composable(Routes.ORDERS) {
                val vm: OrderListViewModel = viewModel(
                    factory = simpleFactory {
                        OrderListViewModel(container.orderRepository, container.sessionStore)
                    }
                )
                OrderListScreen(
                    viewModel = vm,
                    onOrderClick = { id -> navController.navigate(Routes.orderDetail(id)) },
                )
            }

            composable(Routes.ORDER_NEW) {
                val vm: OrderFormViewModel = viewModel(
                    factory = simpleFactory {
                        OrderFormViewModel(
                            orderId = null,
                            menuRepository = container.menuRepository,
                            categoryRepository = container.categoryRepository,
                            orderRepository = container.orderRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                OrderFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { id ->
                        navController.navigate(Routes.orderDetail(id)) {
                            popUpTo(Routes.ORDER_NEW) { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = Routes.ORDER_EDIT,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val orderId = entry.arguments?.getLong("id") ?: return@composable
                val vm: OrderFormViewModel = viewModel(
                    factory = simpleFactory {
                        OrderFormViewModel(
                            orderId = orderId,
                            menuRepository = container.menuRepository,
                            categoryRepository = container.categoryRepository,
                            orderRepository = container.orderRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                OrderFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { _ -> navController.popBackStack() },
                )
            }

            composable(
                route = Routes.ORDER_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val orderId = entry.arguments?.getLong("id") ?: return@composable
                val vm: OrderDetailViewModel = viewModel(
                    factory = simpleFactory {
                        OrderDetailViewModel(
                            orderId = orderId,
                            repository = container.orderRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                OrderDetailScreen(
                    orderId = orderId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onEditOrder = { id -> navController.navigate(Routes.orderEdit(id)) },
                )
            }
            composable(Routes.MENU) {
                val menuVm: MenuListViewModel = viewModel(
                    factory = simpleFactory {
                        MenuListViewModel(
                            menuRepository = container.menuRepository,
                            categoryRepository = container.categoryRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                val categoryVm: CategoryViewModel = viewModel(
                    factory = simpleFactory {
                        CategoryViewModel(
                            repository = container.categoryRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                MenuListScreen(
                    viewModel = menuVm,
                    categoryViewModel = categoryVm,
                    onAddMenu = { navController.navigate(Routes.MENU_NEW) },
                    onEditMenu = { id -> navController.navigate(Routes.menuEdit(id)) },
                )
            }

            composable(Routes.MENU_NEW) {
                val vm: MenuFormViewModel = viewModel(
                    factory = simpleFactory {
                        MenuFormViewModel(
                            productId = null,
                            menuRepository = container.menuRepository,
                            categoryRepository = container.categoryRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                MenuFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.MENU_EDIT,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val productId = entry.arguments?.getLong("id") ?: return@composable
                val vm: MenuFormViewModel = viewModel(
                    factory = simpleFactory {
                        MenuFormViewModel(
                            productId = productId,
                            menuRepository = container.menuRepository,
                            categoryRepository = container.categoryRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                MenuFormScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.REPORT) {
                val vm: ReportViewModel = viewModel(
                    factory = simpleFactory {
                        ReportViewModel(container.reportRepository, container.sessionStore)
                    }
                )
                ReportScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.MORE) {
                val userVm: UserViewModel = viewModel(
                    factory = simpleFactory {
                        UserViewModel(
                            userRepository = container.userRepository,
                            authRepository = container.authRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                val categoryVm: CategoryViewModel = viewModel(
                    factory = simpleFactory {
                        CategoryViewModel(
                            repository = container.categoryRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                MoreScreen(
                    user = sessionFlowState?.user,
                    categoryViewModel = categoryVm,
                    onOpenReport = { navController.navigate(Routes.REPORT) },
                    onOpenUsers = { navController.navigate(Routes.USERS) },
                    onLogout = userVm::logout,
                )
            }

            composable(Routes.USERS) {
                val userVm: UserViewModel = viewModel(
                    factory = simpleFactory {
                        UserViewModel(
                            userRepository = container.userRepository,
                            authRepository = container.authRepository,
                            sessionStore = container.sessionStore,
                        )
                    }
                )
                UserManagementScreen(
                    viewModel = userVm,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
fun <T : ViewModel> simpleFactory(create: () -> T): ViewModelProvider.Factory {
    return object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            return create() as VM
        }
    }
}
