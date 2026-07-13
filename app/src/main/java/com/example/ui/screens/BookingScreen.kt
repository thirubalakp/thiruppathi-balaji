package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Hub

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    onNavigateBack: () -> Unit,
    onProceedToPayment: (
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        pickupAddress: String,
        deliveryAddress: String,
        pickupHub: String,
        deliveryHub: String,
        weight: Double,
        parcelType: String,
        scheduledDate: String,
        scheduledTimeSlot: String
    ) -> Unit
) {
    val scrollState = rememberScrollState()

    // Form States
    var senderName by remember { mutableStateOf("") }
    var senderPhone by remember { mutableStateOf("") }
    var receiverName by remember { mutableStateOf("") }
    var receiverPhone by remember { mutableStateOf("") }
    var pickupAddress by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }

    // Hubs dropdown
    val hubs = Hub.TAMIL_NADU_HUBS
    var pickupHubExpanded by remember { mutableStateOf(false) }
    var selectedPickupHub by remember { mutableStateOf(hubs[0]) }

    var deliveryHubExpanded by remember { mutableStateOf(false) }
    var selectedDeliveryHub by remember { mutableStateOf(hubs[1]) }

    // Parcel Type
    val parcelTypes = listOf("Documents", "Electronics", "Clothes", "Food / Grocery", "Others")
    var parcelTypeExpanded by remember { mutableStateOf(false) }
    var selectedParcelType by remember { mutableStateOf(parcelTypes[0]) }

    // Weight slider (0.1kg - 50kg)
    var weightSliderValue by remember { mutableStateOf(1.0f) }

    // Date/Time States (Simulated simplified picker)
    val availableDates = listOf("Today", "Tomorrow", "Day After Tomorrow")
    var dateExpanded by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(availableDates[0]) }

    val availableTimeSlots = listOf(
        "09:00 AM - 12:00 PM",
        "12:00 PM - 03:00 PM",
        "03:00 PM - 06:00 PM",
        "06:00 PM - 09:00 PM"
    )
    var timeSlotExpanded by remember { mutableStateOf(false) }
    var selectedTimeSlot by remember { mutableStateOf(availableTimeSlots[0]) }

    // Validation state
    var showErrorAlert by remember { mutableStateOf(false) }
    var validationErrorMessage by remember { mutableStateOf("") }

    // Price calculation
    val currentEstimatedPrice = remember(weightSliderValue, selectedPickupHub, selectedDeliveryHub) {
        val baseFare = 50.0
        val perKgFare = 15.0
        val isSameHub = selectedPickupHub.id == selectedDeliveryHub.id
        val distanceMultiplier = if (isSameHub) 1.0 else 2.5
        (baseFare + (weightSliderValue * perKgFare)) * distanceMultiplier
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Schedule Pickup", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("booking_back_button")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sender Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Sender Details (From)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = senderName,
                            onValueChange = { senderName = it },
                            label = { Text("Sender Name") },
                            modifier = Modifier.fillMaxWidth().testTag("sender_name_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = senderPhone,
                            onValueChange = { senderPhone = it },
                            label = { Text("Sender Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("sender_phone_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pickupAddress,
                            onValueChange = { pickupAddress = it },
                            label = { Text("Doorstep Pickup Address") },
                            modifier = Modifier.fillMaxWidth().testTag("pickup_address_input"),
                            maxLines = 3
                        )

                        // Pickup Hub Dropdown
                        Text(
                            text = "Select Nearest Booking Hub",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            OutlinedButton(
                                onClick = { pickupHubExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("pickup_hub_dropdown"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedPickupHub.name + " (" + selectedPickupHub.region.substringBefore(" ") + ")")
                                    Icon(
                                        imageVector = if (pickupHubExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = pickupHubExpanded,
                                onDismissRequest = { pickupHubExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                hubs.forEach { hub ->
                                    DropdownMenuItem(
                                        text = { Text(hub.name) },
                                        onClick = {
                                            selectedPickupHub = hub
                                            pickupHubExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Receiver Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Receiver Details (To)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = receiverName,
                            onValueChange = { receiverName = it },
                            label = { Text("Receiver Name") },
                            modifier = Modifier.fillMaxWidth().testTag("receiver_name_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = receiverPhone,
                            onValueChange = { receiverPhone = it },
                            label = { Text("Receiver Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("receiver_phone_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("Receiver Delivery Address") },
                            modifier = Modifier.fillMaxWidth().testTag("delivery_address_input"),
                            maxLines = 3
                        )

                        // Delivery Hub Dropdown
                        Text(
                            text = "Select Nearest Destination Hub",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            OutlinedButton(
                                onClick = { deliveryHubExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("delivery_hub_dropdown"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedDeliveryHub.name + " (" + selectedDeliveryHub.region.substringBefore(" ") + ")")
                                    Icon(
                                        imageVector = if (deliveryHubExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = deliveryHubExpanded,
                                onDismissRequest = { deliveryHubExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                hubs.forEach { hub ->
                                    DropdownMenuItem(
                                        text = { Text(hub.name) },
                                        onClick = {
                                            selectedDeliveryHub = hub
                                            deliveryHubExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Parcel Specs Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Parcel Specifications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Parcel Type dropdown
                        Text(
                            text = "Parcel Type",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            OutlinedButton(
                                onClick = { parcelTypeExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("parcel_type_dropdown"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedParcelType)
                                    Icon(
                                        imageVector = if (parcelTypeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = parcelTypeExpanded,
                                onDismissRequest = { parcelTypeExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                parcelTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            selectedParcelType = type
                                            parcelTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Weight Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Parcel Weight",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format("%.1f kg", weightSliderValue),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = weightSliderValue,
                            onValueChange = { weightSliderValue = it },
                            valueRange = 0.1f..50.0f,
                            modifier = Modifier.fillMaxWidth().testTag("weight_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0.1 kg", style = MaterialTheme.typography.bodySmall)
                            Text("50 kg", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Schedule Pickup Card (Date & Time)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Pickup Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Pickup Date dropdown
                        Text(
                            text = "Select Date",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            OutlinedButton(
                                onClick = { dateExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("pickup_date_dropdown"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedDate)
                                    Icon(
                                        imageVector = if (dateExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = dateExpanded,
                                onDismissRequest = { dateExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                availableDates.forEach { date ->
                                    DropdownMenuItem(
                                        text = { Text(date) },
                                        onClick = {
                                            selectedDate = date
                                            dateExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Time Slot dropdown
                        Text(
                            text = "Select Time Slot",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Box {
                            OutlinedButton(
                                onClick = { timeSlotExpanded = true },
                                modifier = Modifier.fillMaxWidth().testTag("pickup_time_slot_dropdown"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(selectedTimeSlot)
                                    Icon(
                                        imageVector = if (timeSlotExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = null
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = timeSlotExpanded,
                                onDismissRequest = { timeSlotExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                availableTimeSlots.forEach { slot ->
                                    DropdownMenuItem(
                                        text = { Text(slot) },
                                        onClick = {
                                            selectedTimeSlot = slot
                                            timeSlotExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Bar Booking Action & Dynamic Pricing Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Estimated Fare",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format("₹%.2f", currentEstimatedPrice),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Button(
                        onClick = {
                            // Validation check
                            if (senderName.trim().isEmpty() || senderPhone.trim().isEmpty() || pickupAddress.trim().isEmpty() ||
                                receiverName.trim().isEmpty() || receiverPhone.trim().isEmpty() || deliveryAddress.trim().isEmpty()
                            ) {
                                validationErrorMessage = "Please complete all fields before proceeding."
                                showErrorAlert = true
                            } else if (senderPhone.length < 10 || receiverPhone.length < 10) {
                                validationErrorMessage = "Please enter valid 10-digit mobile numbers."
                                showErrorAlert = true
                            } else {
                                onProceedToPayment(
                                    senderName,
                                    senderPhone,
                                    receiverName,
                                    receiverPhone,
                                    pickupAddress,
                                    deliveryAddress,
                                    selectedPickupHub.name,
                                    selectedDeliveryHub.name,
                                    weightSliderValue.toDouble(),
                                    selectedParcelType,
                                    selectedDate,
                                    selectedTimeSlot
                                )
                            }
                        },
                        modifier = Modifier
                            .width(180.dp)
                            .height(50.dp)
                            .testTag("proceed_payment_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Pay & Schedule",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        // Error Dialog
        if (showErrorAlert) {
            AlertDialog(
                onDismissRequest = { showErrorAlert = false },
                icon = { Icon(Icons.Default.Info, contentDescription = "Error", tint = Color.Red) },
                title = { Text("Validation Error") },
                text = { Text(validationErrorMessage) },
                confirmButton = {
                    TextButton(onClick = { showErrorAlert = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}
