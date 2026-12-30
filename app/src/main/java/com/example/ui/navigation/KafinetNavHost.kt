package com.example.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.OrderStatus
import com.example.ui.components.ArsamBottomNavigationBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.QuickOrderSheet
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SmartGuideScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SmartGuideViewModel

@Composable
fun KafinetNavHost(
    mainViewModel: MainViewModel,
    isDarkTheme: Boolean,
) {
    val navController = rememberNavController()
    val smartGuideViewModel: SmartGuideViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    val sessionLoaded by mainViewModel.sessionLoaded.collectAsStateWithLifecycle()
    val session by mainViewModel.sessionState.collectAsStateWithLifecycle()
    val user by mainViewModel.currentUser.collectAsStateWithLifecycle()
    val catalog by mainViewModel.catalog.collectAsStateWithLifecycle()
    val orders by mainViewModel.orders.collectAsStateWithLifecycle()
    val notifications by mainViewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by mainViewModel.unreadCount.collectAsStateWithLifecycle()
    val authState by mainViewModel.authState.collectAsStateWithLifecycle()
    val searchQuery by mainViewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val toastMessage by mainViewModel.toastMessage.collectAsStateWithLifecycle()
    val smartGuideState by smartGuideViewModel.uiState.collectAsStateWithLifecycle()

    val activeOrdersCount = remember(orders) {
        orders.count {
            val st = OrderStatus.fromCode(it.statusCode)
            st == OrderStatus.PENDING || st == OrderStatus.REVIEWING || st == OrderStatus.IN_PROGRESS
        }
    }

    // Keep AI Smart Guide synced with live catalog updates
    LaunchedEffect(catalog) {
        smartGuideViewModel.updateCatalog(catalog)
    }

    var showQuickSheet by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == AppRoutes.HOME ||
        currentRoute?.startsWith("services") == true ||
        currentRoute == AppRoutes.ORDERS ||
        currentRoute == AppRoutes.ACCOUNT

    fun navigateBottomTab(tab: BottomNavTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openServiceGuarded(serviceId: String) {
        if (!session.isLoggedIn) {
            mainViewModel.setPendingService(serviceId)
            mainViewModel.showToast("برای مشاهده و ثبت این خدمت ابتدا وارد شوید یا ثبت‌نام کنید.")
            navController.navigate(AppRoutes.AUTH)
        } else {
            navController.navigate(AppRoutes.serviceDetail(serviceId))
        }
    }

    fun completeAuthNavigation() {
        val pendingId = mainViewModel.consumePendingService()
        navController.navigate(AppRoutes.HOME) {
            popUpTo(0) { inclusive = true }
        }
        if (!pendingId.isNullOrBlank()) {
            navController.navigate(AppRoutes.serviceDetail(pendingId))
        }
    }

    if (showQuickSheet) {
        QuickOrderSheet(
            catalog = catalog,
            onDismiss = { showQuickSheet = false },
            onSelectService = ::openServiceGuarded,
            onOpenSmartGuide = { navController.navigate(AppRoutes.SMART_GUIDE) },
        )
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (showBottomBar) 88.dp else 12.dp),
            )
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.SPLASH,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(animationSpec = tween(300, easing = FastOutSlowInEasing)) { -it / 10 }
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(200)) +
                        slideOutHorizontally(animationSpec = tween(260)) { it / 12 }
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it / 10 }
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(200)) +
                        slideOutHorizontally(animationSpec = tween(260)) { -it / 12 }
                },
            ) {
                composable(AppRoutes.SPLASH) {
                    SplashScreen(
                        sessionLoaded = sessionLoaded,
                        isAuthenticatedOrGuest = session.canAccessApp,
                        onNavigateHome = {
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(AppRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateAuth = {
                            navController.navigate(AppRoutes.AUTH) {
                                popUpTo(AppRoutes.SPLASH) { inclusive = true }
                            }
                        },
                    )
                }

                composable(AppRoutes.AUTH) {
                    AuthScreen(
                        authState = authState,
                        previewGender = session.guestGender,
                        onPhoneChange = mainViewModel::updatePhoneInput,
                        onSubmitPhone = mainViewModel::submitPhoneForOtp,
                        onOtpChange = mainViewModel::updateOtpInput,
                        onVerifyOtp = {
                            mainViewModel.verifyOtp { completeAuthNavigation() }
                        },
                        onResendOtp = mainViewModel::resendOtp,
                        onBackToPhone = mainViewModel::backToPhoneInput,
                        onCompleteRegistration = { f, l, nc, p, c, g, e ->
                            mainViewModel.completeRegistration(f, l, nc, p, c, g, e) {
                                completeAuthNavigation()
                            }
                        },
                        onContinueAsGuest = {
                            mainViewModel.setPendingService(null)
                            mainViewModel.enterGuestMode {
                                navController.navigate(AppRoutes.HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                    )
                }

                composable(AppRoutes.HOME) {
                    HomeScreen(
                        user = user,
                        guestGender = session.guestGender,
                        catalog = catalog,
                        activeOrdersCount = activeOrdersCount,
                        unreadCount = unreadCount,
                        searchQuery = searchQuery,
                        isDarkTheme = isDarkTheme,
                        onSearchQueryChange = mainViewModel::setHomeSearchQuery,
                        onToggleThemeQuick = mainViewModel::setThemeMode,
                        onCategoryClick = { catId ->
                            navController.navigate(AppRoutes.services(catId, remoteOnly = false))
                        },
                        onRemoteServicesClick = {
                            navController.navigate(AppRoutes.services("all", remoteOnly = true))
                        },
                        onServiceClick = ::openServiceGuarded,
                        onSeeAllServices = {
                            navController.navigate(AppRoutes.services("all", remoteOnly = false))
                        },
                        onOrdersClick = { navigateBottomTab(BottomNavTab.ORDERS) },
                        onSmartGuideClick = { navController.navigate(AppRoutes.SMART_GUIDE) },
                        onNotificationsClick = { navController.navigate(AppRoutes.NOTIFICATIONS) },
                        onAccountClick = { navigateBottomTab(BottomNavTab.ACCOUNT) },
                    )
                }

                composable(
                    route = AppRoutes.SERVICES,
                    arguments = listOf(
                        navArgument("category") { type = NavType.StringType; defaultValue = "all" },
                        navArgument("remote") { type = NavType.BoolType; defaultValue = false },
                    ),
                ) { entry ->
                    val categoryId = entry.arguments?.getString("category")
                    val remoteOnly = entry.arguments?.getBoolean("remote") ?: false
                    ServicesScreen(
                        catalog = catalog,
                        initialCategoryId = categoryId,
                        initialRemoteOnly = remoteOnly,
                        onServiceClick = ::openServiceGuarded,
                        onBack = if ((categoryId != null && categoryId != "all") || remoteOnly) {
                            { navController.popBackStack() }
                        } else null,
                    )
                }

                composable(
                    route = AppRoutes.SERVICE_DETAIL,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType }),
                ) { entry ->
                    val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                    val service = catalog.getServiceById(serviceId)
                    if (service != null) {
                        val category = catalog.getCategoryById(service.categoryId)
                        ServiceDetailScreen(
                            service = service,
                            category = category,
                            isLoggedIn = session.isLoggedIn,
                            onBack = { navController.popBackStack() },
                            onSubmitOrder = { fieldValues, notes, uri ->
                                mainViewModel.createOrder(
                                    service = service,
                                    fieldValues = fieldValues,
                                    notes = notes,
                                    attachmentUri = uri,
                                    onCreated = { orderId ->
                                        navController.navigate(AppRoutes.orderDetail(orderId)) {
                                            popUpTo(AppRoutes.HOME)
                                        }
                                    },
                                    onRequireLogin = {
                                        mainViewModel.setPendingService(service.id)
                                        navController.navigate(AppRoutes.AUTH)
                                    },
                                )
                            },
                        )
                    }
                }

                composable(AppRoutes.ORDERS) {
                    OrdersScreen(
                        isLoggedIn = session.isLoggedIn,
                        orders = orders,
                        catalog = catalog,
                        onOrderClick = { id -> navController.navigate(AppRoutes.orderDetail(id)) },
                        onExploreServices = { navigateBottomTab(BottomNavTab.SERVICES) },
                        onLoginClick = { navController.navigate(AppRoutes.AUTH) },
                    )
                }

                composable(
                    route = AppRoutes.ORDER_DETAIL,
                    arguments = listOf(navArgument("orderId") { type = NavType.LongType }),
                ) { entry ->
                    val orderId = entry.arguments?.getLong("orderId") ?: 0L
                    val order by mainViewModel.observeOrder(orderId)
                        .collectAsStateWithLifecycle(initialValue = null)
                    val messages by mainViewModel.observeOrderMessages(orderId)
                        .collectAsStateWithLifecycle(initialValue = emptyList())
                    OrderDetailScreen(
                        order = order,
                        messages = messages,
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text -> mainViewModel.sendOrderMessage(orderId, text) },
                        onCancelOrder = { id, code -> mainViewModel.cancelOrder(id, code) },
                    )
                }

                composable(AppRoutes.SMART_GUIDE) {
                    SmartGuideScreen(
                        uiState = smartGuideState,
                        catalog = catalog,
                        onSendMessage = smartGuideViewModel::sendMessage,
                        onOpenService = ::openServiceGuarded,
                        onResetChat = smartGuideViewModel::resetConversation,
                        onDismissError = smartGuideViewModel::clearError,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = notifications,
                        onMarkAllRead = mainViewModel::markAllNotificationsRead,
                        onNotificationClick = { notif -> mainViewModel.markNotificationRead(notif.id) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.ACCOUNT) {
                    AccountScreen(
                        user = user,
                        guestGender = session.guestGender,
                        themeMode = session.themeMode,
                        notificationsEnabled = session.notificationsEnabled,
                        ordersCount = orders.size,
                        onThemeModeChange = mainViewModel::setThemeMode,
                        onNotificationsEnabledChange = mainViewModel::setNotificationsEnabled,
                        onGuestGenderChange = mainViewModel::setGuestGender,
                        onUpdateProfile = mainViewModel::updateProfile,
                        onOpenOrders = { navigateBottomTab(BottomNavTab.ORDERS) },
                        onOpenSmartGuide = { navController.navigate(AppRoutes.SMART_GUIDE) },
                        onLoginClick = { navController.navigate(AppRoutes.AUTH) },
                        onLogoutClick = {
                            mainViewModel.logout {
                                navController.navigate(AppRoutes.AUTH) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                    )
                }
            }

            if (showBottomBar) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    ArsamBottomNavigationBar(
                        currentRoute = currentRoute,
                        onSelectTab = ::navigateBottomTab,
                        onCenterClick = { showQuickSheet = true },
                    )
                }
            }
        }
    }
}
