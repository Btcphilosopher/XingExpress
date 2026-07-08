package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedAddressDao {
    @Query("SELECT * FROM saved_addresses ORDER BY isDefault DESC, id DESC")
    fun getAllAddresses(): Flow<List<SavedAddress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: SavedAddress)

    @Query("DELETE FROM saved_addresses WHERE id = :id")
    suspend fun deleteAddress(id: Int)
}

@Dao
interface ShipmentDao {
    @Query("SELECT * FROM shipments ORDER BY timestamp DESC")
    fun getAllShipments(): Flow<List<Shipment>>

    @Query("SELECT * FROM shipments WHERE trackingNumber = :trackingNumber LIMIT 1")
    suspend fun getShipmentByTrackingNumber(trackingNumber: String): Shipment?

    @Query("SELECT * FROM shipments WHERE trackingNumber LIKE '%' || :query || '%' OR receiverName LIKE '%' || :query || '%' OR senderName LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchShipments(query: String): Flow<List<Shipment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShipment(shipment: Shipment): Long

    @Update
    suspend fun updateShipment(shipment: Shipment)

    @Query("DELETE FROM shipments WHERE id = :id")
    suspend fun deleteShipment(id: Int)
}

@Dao
interface NotificationMessageDao {
    @Query("SELECT * FROM notification_messages ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationMessage>>

    @Query("SELECT COUNT(*) FROM notification_messages WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationMessage)

    @Query("UPDATE notification_messages SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notification_messages SET isRead = 1")
    suspend fun markAllAsRead()
}

@Dao
interface CourierTaskDao {
    @Query("SELECT * FROM courier_tasks ORDER BY timestamp DESC")
    fun getAllTasks(): Flow<List<CourierTask>>

    @Query("SELECT * FROM courier_tasks WHERE status = :status ORDER BY timestamp DESC")
    fun getTasksByStatus(status: String): Flow<List<CourierTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: CourierTask)

    @Update
    suspend fun updateTask(task: CourierTask)
}

@Database(
    entities = [
        SavedAddress::class,
        Shipment::class,
        NotificationMessage::class,
        CourierTask::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedAddressDao(): SavedAddressDao
    abstract fun shipmentDao(): ShipmentDao
    abstract fun notificationMessageDao(): NotificationMessageDao
    abstract fun courierTaskDao(): CourierTaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "xingexpress_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
