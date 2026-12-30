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
import com.example.ui.components.SecurityLockGate
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DocumentVaultScreen
import com.example.ui.screens.FamilyProfilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PackagesScreen
import com.example.ui.screens.PdfBuilderScreen
import com.example.ui.screens.QuickOrderSheet
import com.example.ui.screens.ReceiptsStatsScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SavedRecordsScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.SmartGuideScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WalletScreen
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
    val vaultDocuments by mainViewModel.vaultDocuments.collectAsStateWithLifecycle()
    val walletTransactions by mainViewModel.walletTransactions.collectAsStateWithLifecycle()
    val reminders by mainViewModel.reminders.collectAsStateWithLifecycle()
    val familyMembers by mainViewModel.familyMembers.collectAsStateWithLifecycle()
    val savedRecords by mainViewModel.savedRecords.collectAsStateWithLifecycle()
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
    var pendingPackagePromo by remember { mutableStateOf<Pair<String, String>?>(null) }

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

    fun openRouteGuarded(route: String) {
        if (!session.isLoggedIn) {
            mainViewModel.showToast("برای استفاده از این بخش ابتدا وارد حساب کاربری خود شوید.")
            navController.navigate(AppRoutes.AUTH)
        } else {
            navController.navigate(route)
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
                        onVaultClick = { openRouteGuarded(AppRoutes.DOCUMENT_VAULT) },
                        onWalletClick = { openRouteGuarded(AppRoutes.WALLET) },
                        onRemindersClick = { openRouteGuarded(AppRoutes.REMINDERS) },
                        onPackagesClick = { navController.navigate(AppRoutes.PACKAGES) },
                        onPdfBuilderClick = { navController.navigate(AppRoutes.PDF_BUILDER) },
                        onFamilyClick = { openRouteGuarded(AppRoutes.FAMILY_PROFILES) },
                        onSavedRecordsClick = { openRouteGuarded(AppRoutes.SAVED_RECORDS) },
                        onStatsClick = { openRouteGuarded(AppRoutes.RECEIPTS_STATS) },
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
                        val prefill = remember(serviceId) { mainViewModel.consumeReorderPrefill(serviceId) }
                        val initialPromo = remember(serviceId) {
                            val p = pendingPackagePromo
                            if (p != null && p.first == serviceId) {
                                pendingPackagePromo = null
                                p.second
                            } else null
                        }
                        ServiceDetailScreen(
                            service = service,
                            category = category,
                            isLoggedIn = session.isLoggedIn,
                            vaultDocuments = vaultDocuments,
                            familyMembers = familyMembers,
                            easyModeEnabled = session.easyModeEnabled,
                            initialPromoCode = initialPromo,
                            walletBalanceToman = user?.walletBalanceToman ?: 0L,
                            prefillFieldsJson = prefill,
                            onBack = { navController.popBackStack() },
                            onSubmitOrder = { fieldValues, notes, uri, promoCode, discountToman, paymentMode, voicePath, voiceSec, isExpress, expressFeeToman, deliverySlotFa, forFamilyMemberName ->
                                mainViewModel.createOrder(
                                    service = service,
                                    fieldValues = fieldValues,
                                    notes = notes,
                                    attachmentUri = uri,
                                    promoCode = promoCode,
                                    discountToman = discountToman,
                                    paymentMode = paymentMode,
                                    voiceNotePath = voicePath,
                                    voiceDurationSec = voiceSec,
                                    isExpress = isExpress,
                                    expressFeeToman = expressFeeToman,
                                    deliverySlotFa = deliverySlotFa,
                                    forFamilyMemberName = forFamilyMemberName,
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
                        onReorderClick = { ord ->
                            mainViewModel.setReorderPrefill(ord.serviceId, ord.submittedFieldsJson)
                            openServiceGuarded(ord.serviceId)
                        },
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
                        userFullName = user?.fullName.orEmpty(),
                        vaultDocuments = vaultDocuments,
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text -> mainViewModel.sendOrderMessage(orderId, text) },
                        onSendVoiceMessage = { path, sec -> mainViewModel.sendOrderVoiceMessage(orderId, path, sec) },
                        onResolveMissingDoc = mainViewModel::resolveMissingDoc,
                        onSettleRemaining = mainViewModel::settleRemainingOrderPayment,
                        onSubmitRating = mainViewModel::submitOrderRating,
                        onReorderClick = { ord ->
                            mainViewModel.setReorderPrefill(ord.serviceId, ord.submittedFieldsJson)
                            openServiceGuarded(ord.serviceId)
                        },
                        onNotify = mainViewModel::showToast,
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
                        vaultLockEnabled = session.vaultLockEnabled,
                        easyModeEnabled = session.easyModeEnabled,
                        ordersCount = orders.size,
                        vaultCount = vaultDocuments.size,
                        activeRemindersCount = reminders.count { !it.isDone },
                        familyCount = familyMembers.size,
                        savedRecordsCount = savedRecords.size,
                        onThemeModeChange = mainViewModel::setThemeMode,
                        onNotificationsEnabledChange = mainViewModel::setNotificationsEnabled,
                        onVaultLockChange = mainViewModel::setVaultLockEnabled,
                        onEasyModeChange = mainViewModel::setEasyModeEnabled,
                        onGuestGenderChange = mainViewModel::setGuestGender,
                        onUpdateProfile = mainViewModel::updateProfile,
                        onOpenOrders = { navigateBottomTab(BottomNavTab.ORDERS) },
                        onOpenSmartGuide = { navController.navigate(AppRoutes.SMART_GUIDE) },
                        onOpenVault = { openRouteGuarded(AppRoutes.DOCUMENT_VAULT) },
                        onOpenWallet = { openRouteGuarded(AppRoutes.WALLET) },
                        onOpenReminders = { openRouteGuarded(AppRoutes.REMINDERS) },
                        onOpenFamily = { openRouteGuarded(AppRoutes.FAMILY_PROFILES) },
                        onOpenPackages = { navController.navigate(AppRoutes.PACKAGES) },
                        onOpenSavedRecords = { openRouteGuarded(AppRoutes.SAVED_RECORDS) },
                        onOpenPdfBuilder = { navController.navigate(AppRoutes.PDF_BUILDER) },
                        onOpenReceiptsStats = { openRouteGuarded(AppRoutes.RECEIPTS_STATS) },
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

                composable(AppRoutes.DOCUMENT_VAULT) {
                    SecurityLockGate(
                        enabled = session.vaultLockEnabled,
                        titleFa = "ورود امن به کیف مدارک",
                        subtitleFa = "مدارک شناسایی شما فقط روی این گوشی نگهداری می‌شوند و با اثر انگشت یا رمز گوشی محافظت می‌شوند.",
                        onBack = { navController.popBackStack() },
                    ) {
                        DocumentVaultScreen(
                            documents = vaultDocuments,
                            vaultLockEnabled = session.vaultLockEnabled,
                            onToggleVaultLock = mainViewModel::setVaultLockEnabled,
                            onSaveDocument = { docType, titleFa, uri ->
                                mainViewModel.saveVaultDocument(docType, titleFa, uri)
                            },
                            onDeleteDocument = mainViewModel::deleteVaultDocument,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                composable(AppRoutes.WALLET) {
                    SecurityLockGate(
                        enabled = session.vaultLockEnabled,
                        titleFa = "ورود امن به کیف پول",
                        subtitleFa = "برای مشاهده موجودی و تراکنش‌ها، هویت خود را تأیید کنید.",
                        onBack = { navController.popBackStack() },
                    ) {
                        WalletScreen(
                            user = user,
                            transactions = walletTransactions,
                            onTopUp = mainViewModel::topUpWallet,
                            onApplyReferralCode = mainViewModel::applyReferralCode,
                            onCopyNotice = mainViewModel::showToast,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                composable(AppRoutes.REMINDERS) {
                    RemindersScreen(
                        reminders = reminders,
                        onAddReminder = mainViewModel::addReminder,
                        onToggleDone = mainViewModel::toggleReminderDone,
                        onDeleteReminder = mainViewModel::deleteReminder,
                        onNotify = mainViewModel::showToast,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.FAMILY_PROFILES) {
                    FamilyProfilesScreen(
                        members = familyMembers,
                        onSaveMember = mainViewModel::saveFamilyMember,
                        onDeleteMember = mainViewModel::deleteFamilyMember,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.PACKAGES) {
                    PackagesScreen(
                        onSelectPackageService = { serviceId, promoCode ->
                            pendingPackagePromo = serviceId to promoCode
                            openServiceGuarded(serviceId)
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.SAVED_RECORDS) {
                    SavedRecordsScreen(
                        records = savedRecords,
                        onSaveRecord = mainViewModel::saveArchiveRecord,
                        onDeleteRecord = mainViewModel::deleteArchiveRecord,
                        onCopyNotice = mainViewModel::showToast,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.PDF_BUILDER) {
                    PdfBuilderScreen(
                        onNotify = mainViewModel::showToast,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(AppRoutes.RECEIPTS_STATS) {
                    ReceiptsStatsScreen(
                        orders = orders,
                        userFullName = user?.fullName.orEmpty(),
                        onOrderClick = { id -> navController.navigate(AppRoutes.orderDetail(id)) },
                        onNotify = mainViewModel::showToast,
                        onBack = { navController.popBackStack() },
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
