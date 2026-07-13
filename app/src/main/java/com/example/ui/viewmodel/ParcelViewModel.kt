package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.ParcelDatabase
import com.example.data.model.Hub
import com.example.data.model.Notification
import com.example.data.model.ParcelBooking
import com.example.data.model.TrackingEvent
import com.example.data.repository.ParcelRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ParcelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ParcelRepository
    val allBookings: StateFlow<List<ParcelBooking>>
    val allNotifications: StateFlow<List<Notification>>

    // Search and Track state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _trackedBooking = MutableStateFlow<ParcelBooking?>(null)
    val trackedBooking = _trackedBooking.asStateFlow()

    private val _trackingEvents = MutableStateFlow<List<TrackingEvent>>(emptyList())
    val trackingEvents = _trackingEvents.asStateFlow()

    // Booking Wizard state
    private val _draftBooking = MutableStateFlow<ParcelBooking?>(null)
    val draftBooking = _draftBooking.asStateFlow()

    init {
        val database = ParcelDatabase.getDatabase(application)
        repository = ParcelRepository(database.parcelDao())
        
        allBookings = repository.allBookings
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allNotifications = repository.allNotifications
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Automatically load tracking events when tracked booking changes
        viewModelScope.launch {
            _trackedBooking.collectLatest { booking ->
                if (booking != null) {
                    repository.getTrackingEventsForBooking(booking.trackingId).collect { events ->
                        _trackingEvents.value = events
                    }
                } else {
                    _trackingEvents.value = emptyList()
                }
            }
        }
    }

    // Search for a booking by tracking ID
    fun searchBooking(id: String) {
        _searchQuery.value = id
        viewModelScope.launch {
            if (id.trim().isEmpty()) {
                _trackedBooking.value = null
                return@launch
            }
            val booking = repository.getBookingByTrackingId(id.trim().uppercase())
            _trackedBooking.value = booking
        }
    }

    // Create a draft booking to proceed to payment
    fun createDraftBooking(
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        pickupAddress: String,
        deliveryAddress: String,
        pickupHubName: String,
        deliveryHubName: String,
        weight: Double,
        parcelType: String,
        scheduledDate: String,
        scheduledTimeSlot: String
    ) {
        val trackingId = "TN" + (100000 + Random().nextInt(900000)).toString()
        val calculatedAmount = calculateAmount(weight, pickupHubName, deliveryHubName)

        val newBooking = ParcelBooking(
            trackingId = trackingId,
            senderName = senderName,
            senderPhone = senderPhone,
            receiverName = receiverName,
            receiverPhone = receiverPhone,
            pickupAddress = pickupAddress,
            deliveryAddress = deliveryAddress,
            pickupHub = pickupHubName,
            deliveryHub = deliveryHubName,
            weight = weight,
            parcelType = parcelType,
            status = "Pickup Scheduled",
            paymentStatus = "Pending",
            paymentMethod = "COD",
            paymentAmount = calculatedAmount,
            scheduledDate = scheduledDate,
            scheduledTimeSlot = scheduledTimeSlot
        )
        _draftBooking.value = newBooking
    }

    // Process secure digital payment & insert booking into Room DB
    fun confirmBookingAndPay(paymentMethod: String) {
        val draft = _draftBooking.value ?: return
        val paidBooking = draft.copy(
            paymentStatus = "Paid",
            paymentMethod = paymentMethod
        )

        viewModelScope.launch {
            repository.insertBooking(paidBooking)
            
            // Insert initial tracking event
            val initialEvent = TrackingEvent(
                bookingTrackingId = paidBooking.trackingId,
                status = "Pickup Scheduled",
                location = paidBooking.pickupHub,
                details = "Courier agent assigned for pickup from: ${paidBooking.pickupAddress}. Scheduled Slot: ${paidBooking.scheduledTimeSlot}"
            )
            repository.insertTrackingEvent(initialEvent)

            // Trigger pickup scheduled notification
            val bookingNotification = Notification(
                title = "Pickup Scheduled successfully!",
                message = "Your pickup request for parcel ${paidBooking.trackingId} has been scheduled for ${paidBooking.scheduledDate} at ${paidBooking.pickupHub}."
            )
            repository.insertNotification(bookingNotification)

            // Clear draft
            _draftBooking.value = null

            // Start background simulation for tracking updates
            simulateTrackingJourney(paidBooking.trackingId)
        }
    }

    // Clear current booking draft
    fun clearDraft() {
        _draftBooking.value = null
    }

    // Mark notifications as read
    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    // Clear notifications
    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    // Simulate real-time transit journey across Tamil Nadu
    private fun simulateTrackingJourney(trackingId: String) {
        viewModelScope.launch {
            // Wait 15 seconds, transition to "Picked Up"
            delay(15000)
            updateStatus(trackingId, "Picked Up", "Parcel safely collected from sender. Transporting to ${getOriginHubName(trackingId)}.")

            // Wait 15 seconds, transition to "In Transit"
            delay(15000)
            updateStatus(trackingId, "In Transit", "In transit from ${getOriginHubName(trackingId)} to ${getDestinationHubName(trackingId)} via national highway logistics route.")

            // Wait 15 seconds, transition to "Reached Hub"
            delay(15000)
            updateStatus(trackingId, "Reached Hub", "Arrived at sorting facility: ${getDestinationHubName(trackingId)}. Sorted and bagged for local delivery area.")

            // Wait 15 seconds, transition to "Out for Delivery"
            delay(15000)
            updateStatus(trackingId, "Out for Delivery", "Parcel is out with delivery agent. OTP has been sent to receiver.")

            // Wait 15 seconds, transition to "Delivered"
            delay(15000)
            updateStatus(trackingId, "Delivered", "Parcel successfully delivered. Thank you for booking with TN Parcel Express!")
        }
    }

    private suspend fun updateStatus(trackingId: String, status: String, details: String) {
        val currentBooking = repository.getBookingByTrackingId(trackingId) ?: return
        val updatedBooking = currentBooking.copy(status = status)
        repository.updateBooking(updatedBooking)

        // Insert new tracking event
        val eventLocation = if (status == "In Transit") {
            "${currentBooking.pickupHub} ➜ ${currentBooking.deliveryHub}"
        } else if (status == "Reached Hub" || status == "Out for Delivery" || status == "Delivered") {
            currentBooking.deliveryHub
        } else {
            currentBooking.pickupHub
        }

        repository.insertTrackingEvent(
            TrackingEvent(
                bookingTrackingId = trackingId,
                status = status,
                location = eventLocation,
                details = details
            )
        )

        // Add corresponding automated notification
        repository.insertNotification(
            Notification(
                title = "Parcel Status Update: $status",
                message = "Parcel $trackingId status changed to $status: $details"
            )
        )

        // If this is currently tracked booking, refresh the details
        val currentTracked = _trackedBooking.value
        if (currentTracked != null && currentTracked.trackingId == trackingId) {
            _trackedBooking.value = updatedBooking
        }
    }

    private suspend fun getOriginHubName(trackingId: String): String {
        return repository.getBookingByTrackingId(trackingId)?.pickupHub ?: "Origin Hub"
    }

    private suspend fun getDestinationHubName(trackingId: String): String {
        return repository.getBookingByTrackingId(trackingId)?.deliveryHub ?: "Destination Hub"
    }

    // Simple calculation based on weight & region distance
    private fun calculateAmount(weight: Double, pickup: String, delivery: String): Double {
        val baseFare = 50.0
        val perKgFare = 15.0
        
        // Add distance weight
        val isSameHub = pickup == delivery
        val distanceMultiplier = if (isSameHub) 1.0 else 2.5
        
        return (baseFare + (weight * perKgFare)) * distanceMultiplier
    }

    // Factory Provider
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ParcelViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ParcelViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
