package com.example.data.repository

import com.example.data.dao.ParcelDao
import com.example.data.model.ParcelBooking
import com.example.data.model.TrackingEvent
import com.example.data.model.Notification
import kotlinx.coroutines.flow.Flow

class ParcelRepository(private val parcelDao: ParcelDao) {

    val allBookings: Flow<List<ParcelBooking>> = parcelDao.getAllBookings()
    val allNotifications: Flow<List<Notification>> = parcelDao.getAllNotifications()

    fun getBookingFlowByTrackingId(trackingId: String): Flow<ParcelBooking?> {
        return parcelDao.getBookingFlowByTrackingId(trackingId)
    }

    suspend fun getBookingByTrackingId(trackingId: String): ParcelBooking? {
        return parcelDao.getBookingByTrackingId(trackingId)
    }

    suspend fun insertBooking(booking: ParcelBooking): Long {
        return parcelDao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: ParcelBooking) {
        parcelDao.updateBooking(booking)
    }

    fun getTrackingEventsForBooking(trackingId: String): Flow<List<TrackingEvent>> {
        return parcelDao.getTrackingEventsForBooking(trackingId)
    }

    suspend fun insertTrackingEvent(event: TrackingEvent) {
        parcelDao.insertTrackingEvent(event)
    }

    suspend fun deleteTrackingEventsForBooking(trackingId: String) {
        parcelDao.deleteTrackingEventsForBooking(trackingId)
    }

    suspend fun insertNotification(notification: Notification) {
        parcelDao.insertNotification(notification)
    }

    suspend fun markAllNotificationsAsRead() {
        parcelDao.markAllNotificationsAsRead()
    }

    suspend fun clearAllNotifications() {
        parcelDao.clearAllNotifications()
    }
}
