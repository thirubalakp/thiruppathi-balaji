package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ParcelViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ParcelViewModel = viewModel(
                    factory = ParcelViewModel.Factory(application)
                )

                val bookings by viewModel.allBookings.collectAsStateWithLifecycle()
                val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
                val trackedBooking by viewModel.trackedBooking.collectAsStateWithLifecycle()
                val trackingEvents by viewModel.trackingEvents.collectAsStateWithLifecycle()
                val draftBooking by viewModel.draftBooking.collectAsStateWithLifecycle()

                var currentScreen by remember { mutableStateOf("DASHBOARD") }

                val unreadNotificationsCount = remember(notifications) {
                    notifications.count { !it.isRead }
                }

                // Handle system back gesture gracefully
                BackHandler(enabled = currentScreen != "DASHBOARD") {
                    when (currentScreen) {
                        "BOOKING" -> currentScreen = "DASHBOARD"
                        "PAYMENT" -> {
                            viewModel.clearDraft()
                            currentScreen = "BOOKING"
                        }
                        "TRACKING" -> currentScreen = "DASHBOARD"
                        "HUBS" -> currentScreen = "DASHBOARD"
                        "NOTIFICATIONS" -> currentScreen = "DASHBOARD"
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Show bottom navigation bar only on main top-level hubs
                        if (currentScreen == "DASHBOARD" || currentScreen == "HUBS" || currentScreen == "NOTIFICATIONS") {
                            NavigationBar(
                                modifier = Modifier.testTag("main_bottom_navigation")
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "DASHBOARD",
                                    onClick = { currentScreen = "DASHBOARD" },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Dashboard") },
                                    modifier = Modifier.testTag("nav_dashboard")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "HUBS",
                                    onClick = { currentScreen = "HUBS" },
                                    icon = { Icon(Icons.Default.Business, contentDescription = "Hubs") },
                                    label = { Text("Hub Network") },
                                    modifier = Modifier.testTag("nav_hubs")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == "NOTIFICATIONS",
                                    onClick = { currentScreen = "NOTIFICATIONS" },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (unreadNotificationsCount > 0) {
                                                    Badge { Text(unreadNotificationsCount.toString()) }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                                        }
                                    },
                                    label = { Text("Alerts") },
                                    modifier = Modifier.testTag("nav_notifications")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screen_transition"
                        ) { screen ->
                            when (screen) {
                                "DASHBOARD" -> {
                                    DashboardScreen(
                                        bookings = bookings,
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        onNavigateToBooking = { currentScreen = "BOOKING" },
                                        onNavigateToHubs = { currentScreen = "HUBS" },
                                        onNavigateToNotifications = { currentScreen = "NOTIFICATIONS" },
                                        onTrackBooking = { query ->
                                            viewModel.searchBooking(query)
                                            currentScreen = "TRACKING"
                                        }
                                    )
                                }

                                "BOOKING" -> {
                                    BookingScreen(
                                        onNavigateBack = { currentScreen = "DASHBOARD" },
                                        onProceedToPayment = { senderName, senderPhone, receiverName, receiverPhone, pickupAddress, deliveryAddress, pickupHub, deliveryHub, weight, parcelType, date, slot ->
                                            viewModel.createDraftBooking(
                                                senderName = senderName,
                                                senderPhone = senderPhone,
                                                receiverName = receiverName,
                                                receiverPhone = receiverPhone,
                                                pickupAddress = pickupAddress,
                                                deliveryAddress = deliveryAddress,
                                                pickupHubName = pickupHub,
                                                deliveryHubName = deliveryHub,
                                                weight = weight,
                                                parcelType = parcelType,
                                                scheduledDate = date,
                                                scheduledTimeSlot = slot
                                            )
                                            currentScreen = "PAYMENT"
                                        }
                                    )
                                }

                                "PAYMENT" -> {
                                    PaymentScreen(
                                        draftBooking = draftBooking,
                                        onNavigateBack = {
                                            viewModel.clearDraft()
                                            currentScreen = "BOOKING"
                                        },
                                        onPaymentSuccess = { paymentMethod ->
                                            viewModel.confirmBookingAndPay(paymentMethod)
                                            currentScreen = "DASHBOARD"
                                        }
                                    )
                                }

                                "TRACKING" -> {
                                    TrackingScreen(
                                        booking = trackedBooking,
                                        trackingEvents = trackingEvents,
                                        onNavigateBack = { currentScreen = "DASHBOARD" }
                                    )
                                }

                                "HUBS" -> {
                                    HubsScreen(
                                        onNavigateBack = { currentScreen = "DASHBOARD" }
                                    )
                                }

                                "NOTIFICATIONS" -> {
                                    NotificationsScreen(
                                        notifications = notifications,
                                        onMarkAllRead = { viewModel.markAllNotificationsAsRead() },
                                        onClearAll = { viewModel.clearAllNotifications() },
                                        onNavigateBack = { currentScreen = "DASHBOARD" }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
