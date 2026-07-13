package com.example.data.dao

import androidx.room.*
import com.example.data.model.ParcelBooking
import com.example.data.model.TrackingEvent
import com.example.data.model.Notification
import kotlinx.coroutines.flow.Flow

@Dao
interface ParcelDao {
    // Bookings
    @Query("SELECT * FROM parcel_bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<ParcelBooking>>

    @Query("SELECT * FROM parcel_bookings WHERE trackingId = :trackingId LIMIT 1")
    fun getBookingFlowByTrackingId(trackingId: String): Flow<ParcelBooking?>

    @Query("SELECT * FROM parcel_bookings WHERE trackingId = :trackingId LIMIT 1")
    suspend fun getBookingByTrackingId(trackingId: String): ParcelBooking?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: ParcelBooking): Long

    @Update
    suspend fun updateBooking(booking: ParcelBooking)

    // Tracking Events
    @Query("SELECT * FROM tracking_events WHERE bookingTrackingId = :trackingId ORDER BY timestamp ASC")
    fun getTrackingEventsForBooking(trackingId: String): Flow<List<TrackingEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackingEvent(event: TrackingEvent)

    @Query("DELETE FROM tracking_events WHERE bookingTrackingId = :trackingId")
    suspend fun deleteTrackingEventsForBooking(trackingId: String)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllNotificationsAsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()
}
