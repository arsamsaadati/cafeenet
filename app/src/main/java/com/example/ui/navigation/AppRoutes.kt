package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

object AppRoutes {
    const val SPLASH = "splash"
    const val AUTH = "auth"
    const val HOME = "home"
    const val SERVICES = "services?category={category}&remote={remote}"
    const val SERVICE_DETAIL = "service_detail/{serviceId}"
    const val ORDERS = "orders"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    const val SMART_GUIDE = "smart_guide"
    const val NOTIFICATIONS = "notifications"
    const val ACCOUNT = "account"
    const val DOCUMENT_VAULT = "document_vault"
    const val WALLET = "wallet"
    const val REMINDERS = "reminders"
    const val FAMILY_PROFILES = "family_profiles"
    const val PACKAGES = "packages"
    const val SAVED_RECORDS = "saved_records"
    const val PDF_BUILDER = "pdf_builder"
    const val RECEIPTS_STATS = "receipts_stats"

    fun services(categoryId: String? = null, remoteOnly: Boolean = false): String {
        val cat = if (categoryId.isNullOrBlank()) "all" else categoryId
        return "services?category=$cat&remote=$remoteOnly"
    }

    fun serviceDetail(serviceId: String): String = "service_detail/$serviceId"

    fun orderDetail(orderId: Long): String = "order_detail/$orderId"
}

enum class BottomNavTab(
    val route: String,
    val labelFa: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(
        route = AppRoutes.HOME,
        labelFa = "خانه",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home_tab",
    ),
    SERVICES(
        route = "services?category=all&remote=false",
        labelFa = "خدمات",
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_services_tab",
    ),
    ORDERS(
        route = AppRoutes.ORDERS,
        labelFa = "سفارش‌ها",
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_orders_tab",
    ),
    ACCOUNT(
        route = AppRoutes.ACCOUNT,
        labelFa = "حساب من",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_account_tab",
    ),
}
