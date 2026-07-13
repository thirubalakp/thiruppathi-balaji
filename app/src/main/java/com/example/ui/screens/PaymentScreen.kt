package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParcelBooking
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    draftBooking: ParcelBooking?,
    onNavigateBack: () -> Unit,
    onPaymentSuccess: (paymentMethod: String) -> Unit
) {
    if (draftBooking == null) return

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Payment Methods
    var selectedMethod by remember { mutableStateOf("UPI") }

    // Form inputs
    var upiId by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    
    val bankOptions = listOf("State Bank of India (SBI)", "HDFC Bank", "ICICI Bank", "Axis Bank", "Canara Bank")
    var selectedBank by remember { mutableStateOf(bankOptions[0]) }
    var bankDropdownExpanded by remember { mutableStateOf(false) }

    // Loading & Success simulation
    var isProcessing by remember { mutableStateOf(false) }
    var showSuccessAnimation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Digital Checkout", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("payment_back_button")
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Checkout Invoice Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Booking Invoice",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = draftBooking.trackingId,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))

                        InvoiceRow(label = "Sender", value = draftBooking.senderName)
                        InvoiceRow(label = "Receiver", value = draftBooking.receiverName)
                        InvoiceRow(label = "Route", value = "${draftBooking.pickupHub.substringBefore(" ")} ➜ ${draftBooking.deliveryHub.substringBefore(" ")}")
                        InvoiceRow(label = "Parcel Type", value = draftBooking.parcelType)
                        InvoiceRow(label = "Weight", value = "${draftBooking.weight} kg")

                        Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Fare (inclusive of GST)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format("₹%.2f", draftBooking.paymentAmount),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Payment Options Header
                Text(
                    text = "Select Digital Payment Option",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Option Selectors List
                PaymentMethodRow(
                    id = "UPI",
                    title = "Unified Payments Interface (UPI)",
                    icon = Icons.Default.QrCode,
                    isSelected = selectedMethod == "UPI",
                    onSelect = { selectedMethod = "UPI" }
                )

                PaymentMethodRow(
                    id = "CARD",
                    title = "Credit or Debit Card",
                    icon = Icons.Default.CreditCard,
                    isSelected = selectedMethod == "CARD",
                    onSelect = { selectedMethod = "CARD" }
                )

                PaymentMethodRow(
                    id = "NET",
                    title = "Net Banking",
                    icon = Icons.Default.AccountBalance,
                    isSelected = selectedMethod == "NET",
                    onSelect = { selectedMethod = "NET" }
                )

                PaymentMethodRow(
                    id = "COD",
                    title = "Cash on Pickup / Delivery",
                    icon = Icons.Default.LocalShipping,
                    isSelected = selectedMethod == "COD",
                    onSelect = { selectedMethod = "COD" }
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Detail form based on selected option
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    AnimatedContent(
                        targetState = selectedMethod,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "form_animation"
                    ) { method ->
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (method) {
                                "UPI" -> {
                                    Text("Enter UPI Address", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    OutlinedTextField(
                                        value = upiId,
                                        onValueChange = { upiId = it },
                                        label = { Text("UPI ID (e.g. mobile@upi, name@okhdfc)") },
                                        placeholder = { Text("yourname@upi") },
                                        modifier = Modifier.fillMaxWidth().testTag("upi_id_input"),
                                        singleLine = true
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                        Text("Accepts GPay, PhonePe, Paytm, BHIM and secure bank apps", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }

                                "CARD" -> {
                                    Text("Card details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    
                                    // Visual card model preview
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primary,
                                                        MaterialTheme.colorScheme.tertiary
                                                    )
                                                )
                                            )
                                            .padding(16.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Payment, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                                Text("DIGITAL CARD", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            Text(
                                                text = if (cardNumber.isEmpty()) "•••• •••• •••• ••••" else cardNumber.chunked(4).joinToString(" "),
                                                color = Color.White,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 2.sp
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = "EXPIRES: " + if (cardExpiry.isEmpty()) "MM/YY" else cardExpiry, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                                                Text(text = "CVV: " + if (cardCvv.isEmpty()) "•••" else "•••", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = cardNumber,
                                        onValueChange = { if (it.length <= 16) cardNumber = it },
                                        label = { Text("Card Number") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().testTag("card_number_input"),
                                        singleLine = true
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = cardExpiry,
                                            onValueChange = { if (it.length <= 5) cardExpiry = it },
                                            label = { Text("Expiry (MM/YY)") },
                                            placeholder = { Text("12/29") },
                                            modifier = Modifier.weight(1f).testTag("card_expiry_input"),
                                            singleLine = true
                                        )

                                        OutlinedTextField(
                                            value = cardCvv,
                                            onValueChange = { if (it.length <= 3) cardCvv = it },
                                            label = { Text("CVV") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f).testTag("card_cvv_input"),
                                            singleLine = true
                                        )
                                    }
                                }

                                "NET" -> {
                                    Text("Select Bank", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Box {
                                        OutlinedButton(
                                            onClick = { bankDropdownExpanded = true },
                                            modifier = Modifier.fillMaxWidth().testTag("netbank_dropdown"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(selectedBank)
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = bankDropdownExpanded,
                                            onDismissRequest = { bankDropdownExpanded = false },
                                            modifier = Modifier.fillMaxWidth(0.85f)
                                        ) {
                                            bankOptions.forEach { bank ->
                                                DropdownMenuItem(
                                                    text = { Text(bank) },
                                                    onClick = {
                                                        selectedBank = bank
                                                        bankDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Text("You will be redirected to secure retail banking portal for authentication.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }

                                "COD" -> {
                                    Text("Cash On Pickup / Delivery", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Payment will be collected by courier agent when picking up or delivering the parcel.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Confirmation Button
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isProcessing = true
                            delay(2000) // Simulating secure bank transactions
                            isProcessing = false
                            showSuccessAnimation = true
                            delay(1500) // Beautiful delay to read receipt success
                            onPaymentSuccess(selectedMethod)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_payment_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    enabled = !isProcessing && !showSuccessAnimation
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Secure")
                        Text(
                            text = "Pay Securely ₹${draftBooking.paymentAmount.toInt()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Processing / Loading Layer
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Contacting Gateway...",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Securing transaction with 256-bit encryption",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // Success Animation Layer
            if (showSuccessAnimation) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = Color.White,
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Payment Secured!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Pickup has been scheduled successfully.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PaymentMethodRow(
    id: String,
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("payment_option_$id"),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect
            )
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
