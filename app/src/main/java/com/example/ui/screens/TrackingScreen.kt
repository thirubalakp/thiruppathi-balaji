package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Hub
import com.example.data.model.ParcelBooking
import com.example.data.model.TrackingEvent
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    booking: ParcelBooking?,
    trackingEvents: List<TrackingEvent>,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real-Time Tracker", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("tracking_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (booking == null) {
            // Error / Not Found State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.SearchOff,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Booking Not Found",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = "Verify tracking ID and search again",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onNavigateBack) {
                    Text("Go back to Dashboard")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Booking Info Summary Header
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "TRACKING ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = booking.trackingId,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = when (booking.status) {
                                        "Delivered" -> Color(0xFFE8F5E9)
                                        "Pickup Scheduled" -> Color(0xFFE3F2FD)
                                        else -> Color(0xFFFFF3E0)
                                    },
                                    contentColor = when (booking.status) {
                                        "Delivered" -> Color(0xFF2E7D32)
                                        "Pickup Scheduled" -> MaterialTheme.colorScheme.primary
                                        else -> Color(0xFFE65100)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = booking.status.uppercase(),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("From Hub", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(booking.pickupHub.substringBefore(" "), fontWeight = FontWeight.Bold)
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp).align(Alignment.CenterVertically)
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("To Hub", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(booking.deliveryHub.substringBefore(" "), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Interactive Tamil Nadu Mini Map Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Tamil Nadu Logistics Route Map",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Custom Map canvas drawing
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val pickupHub = Hub.TAMIL_NADU_HUBS.find { it.name == booking.pickupHub }
                                val deliveryHub = Hub.TAMIL_NADU_HUBS.find { it.name == booking.deliveryHub }

                                // Infinite transit transition animation
                                val infiniteTransition = rememberInfiniteTransition(label = "truck_transit")
                                val progress by infiniteTransition.animateFloat(
                                    initialValue = 0f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(4000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "progress"
                                )

                                val primaryColor = MaterialTheme.colorScheme.primary
                                val secondaryColor = MaterialTheme.colorScheme.secondary
                                val density = LocalDensity.current
                                val nodeRadiusLarge = with(density) { 8.dp.toPx() }
                                val nodeRadiusSmall = with(density) { 4.dp.toPx() }
                                val strokeWidth3 = with(density) { 3.dp.toPx() }
                                val strokeWidth2 = with(density) { 2.dp.toPx() }
                                val strokeWidth10 = with(density) { 10.dp.toPx() }
                                val strokeWidth4 = with(density) { 4.dp.toPx() }

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val width = size.width
                                    val height = size.height

                                    // Let's map coordinates of Tamil Nadu hubs onto our canvas box.
                                    // TN latitude limits: ~8.0N (Kanyakumari) to ~13.5N (Chennai)
                                    // TN longitude limits: ~76.2E (Coimbatore) to ~80.3E (Chennai)
                                    val minLat = 8.0f
                                    val maxLat = 14.0f
                                    val minLng = 76.0f
                                    val maxLng = 81.0f

                                    fun getCanvasCoords(lat: Float, lng: Float): Offset {
                                        // Mercator-like custom projection bounds
                                        val x = ((lng - minLng) / (maxLng - minLng)) * width
                                        // Latitudes are drawn inverted in Canvas
                                        val y = (1.0f - ((lat - minLat) / (maxLat - minLat))) * height
                                        return Offset(x, y)
                                    }

                                    // Draw connection line between hubs in the background
                                    Hub.TAMIL_NADU_HUBS.forEach { h1 ->
                                        Hub.TAMIL_NADU_HUBS.forEach { h2 ->
                                            if (h1.id != h2.id) {
                                                val p1 = getCanvasCoords(h1.latitude, h1.longitude)
                                                val p2 = getCanvasCoords(h2.latitude, h2.longitude)
                                                drawLine(
                                                    color = Color.LightGray.copy(alpha = 0.15f),
                                                    start = p1,
                                                    end = p2,
                                                    strokeWidth = 1f
                                                )
                                            }
                                        }
                                    }

                                    // Draw all Hub nodes
                                    Hub.TAMIL_NADU_HUBS.forEach { hub ->
                                        val coord = getCanvasCoords(hub.latitude, hub.longitude)
                                        val isPickup = hub.id == pickupHub?.id
                                        val isDelivery = hub.id == deliveryHub?.id

                                        val nodeColor = when {
                                            isPickup -> primaryColor
                                            isDelivery -> secondaryColor
                                            else -> Color.Gray.copy(alpha = 0.4f)
                                        }

                                        val nodeRadius = when {
                                            isPickup || isDelivery -> nodeRadiusLarge
                                            else -> nodeRadiusSmall
                                        }

                                        drawCircle(
                                            color = nodeColor,
                                            radius = nodeRadius,
                                            center = coord
                                        )

                                        if (isPickup || isDelivery) {
                                            // Draw concentric glowing pulse rings
                                            drawCircle(
                                                color = nodeColor.copy(alpha = 0.2f),
                                                radius = nodeRadius * 2,
                                                center = coord,
                                                style = Stroke(width = strokeWidth2)
                                            )
                                        }
                                    }

                                    // Draw Active Route path highlighted with dashed lines
                                    if (pickupHub != null && deliveryHub != null) {
                                        val p1 = getCanvasCoords(pickupHub.latitude, pickupHub.longitude)
                                        val p2 = getCanvasCoords(deliveryHub.latitude, deliveryHub.longitude)

                                        drawLine(
                                            color = primaryColor,
                                            start = p1,
                                            end = p2,
                                            strokeWidth = strokeWidth3,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                        )

                                        // Draw the moving logistics cargo container/truck node
                                        val movingPosition = when (booking.status) {
                                            "Pickup Scheduled" -> p1
                                            "Picked Up" -> p1
                                            "In Transit" -> Offset(
                                                x = p1.x + (p2.x - p1.x) * progress,
                                                y = p1.y + (p2.y - p1.y) * progress
                                            )
                                            "Reached Hub" -> p2
                                            "Out for Delivery" -> p2
                                            "Delivered" -> p2
                                            else -> p1
                                        }

                                        drawCircle(
                                            color = Color.Red,
                                            radius = strokeWidth10,
                                            center = movingPosition
                                        )

                                        drawCircle(
                                            color = Color.White,
                                            radius = strokeWidth4,
                                            center = movingPosition
                                        )
                                    }
                                }

                                // Legend tags overlay
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pickup", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delivery", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(8.dp).background(Color.Red, CircleShape))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Transit Container", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tracking Timeline Log Header
                item {
                    Text(
                        text = "Detailed Tracking Log",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // Timeline List
                if (trackingEvents.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    itemsIndexed(trackingEvents.reversed()) { index, event ->
                        TimelineItem(
                            event = event,
                            isLatest = index == 0,
                            isFirst = index == trackingEvents.size - 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineItem(
    event: TrackingEvent,
    isLatest: Boolean,
    isFirst: Boolean
) {
    val dateFormatter = remember { SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()) }
    val formattedTime = remember(event.timestamp) { dateFormatter.format(Date(event.timestamp)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracking_log_event_${event.status}")
    ) {
        // Vertical Step Indicator Line & Icon
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isLatest) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (event.status) {
                        "Delivered" -> Icons.Default.Check
                        "Out for Delivery" -> Icons.Default.DirectionsRun
                        "Reached Hub" -> Icons.Default.Storefront
                        "In Transit" -> Icons.Default.LocalShipping
                        "Picked Up" -> Icons.Default.Inventory
                        else -> Icons.Default.PendingActions
                    },
                    contentDescription = null,
                    tint = if (isLatest) Color.White else Color.Gray,
                    modifier = Modifier.size(12.dp)
                )
            }

            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(60.dp)
                        .background(Color.Gray.copy(alpha = 0.2f))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Card Content
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isLatest) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
            ),
            border = if (isLatest) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)) else null
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.status,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLatest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formattedTime,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = event.location,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(
                    text = event.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
