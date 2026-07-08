package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "saved_addresses")
data class SavedAddress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val area: String, // Province, City, District
    val detail: String,
    val tag: String, // "家", "公司", "学校", "其他"
    val isDefault: Boolean = false
) : Serializable

@Entity(tableName = "shipments")
data class Shipment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trackingNumber: String,
    val senderName: String,
    val senderPhone: String,
    val senderAddress: String,
    val receiverName: String,
    val receiverPhone: String,
    val receiverAddress: String,
    val weight: Double,
    val size: String, // "标准", "大件", "文件"
    val category: String, // "日用品", "电子产品", "食品", "服饰", "其他"
    val price: Double,
    val insurance: Double,
    val status: String, // "已下单", "已揽收", "分拨中心转运", "干线干线运输", "到达派送网点", "派送中", "已签收"
    val progressJson: String, // TypeConverter JSON list of shipment history logs
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val courierId: String = ""
) : Serializable

@Entity(tableName = "notification_messages")
data class NotificationMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String // "DELIVERY", "TRANSIT", "SYSTEM"
) : Serializable

@Entity(tableName = "courier_tasks")
data class CourierTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val shipmentId: Int,
    val trackingNumber: String,
    val taskType: String, // "PICKUP" (收件), "DELIVERY" (派件)
    val clientName: String,
    val clientPhone: String,
    val address: String,
    val status: String, // "PENDING", "ONGOING", "COMPLETED", "FAILED"
    val reward: Double,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
