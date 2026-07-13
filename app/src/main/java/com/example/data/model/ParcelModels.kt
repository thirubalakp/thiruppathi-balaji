package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parcel_bookings")
data class ParcelBooking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trackingId: String,
    val senderName: String,
    val senderPhone: String,
    val receiverName: String,
    val receiverPhone: String,
    val pickupAddress: String,
    val deliveryAddress: String,
    val pickupHub: String,
    val deliveryHub: String,
    val weight: Double,
    val parcelType: String,
    val status: String, // "Pickup Scheduled", "Picked Up", "In Transit", "Reached Hub", "Out for Delivery", "Delivered"
    val paymentStatus: String, // "Pending", "Paid"
    val paymentMethod: String, // "UPI", "Card", "NetBanking", "COD"
    val paymentAmount: Double,
    val scheduledDate: String,
    val scheduledTimeSlot: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tracking_events")
data class TrackingEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingTrackingId: String,
    val status: String,
    val location: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
