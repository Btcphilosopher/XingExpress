package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class LogisticsRepository(private val db: AppDatabase) {

    val allAddresses: Flow<List<SavedAddress>> = db.savedAddressDao().getAllAddresses()
    val allShipments: Flow<List<Shipment>> = db.shipmentDao().getAllShipments()
    val allNotifications: Flow<List<NotificationMessage>> = db.notificationMessageDao().getAllNotifications()
    val unreadNotificationsCount: Flow<Int> = db.notificationMessageDao().getUnreadCount()
    val allTasks: Flow<List<CourierTask>> = db.courierTaskDao().getAllTasks()

    fun searchShipments(query: String): Flow<List<Shipment>> = db.shipmentDao().searchShipments(query)

    suspend fun getShipmentByTracking(trackingNumber: String): Shipment? =
        db.shipmentDao().getShipmentByTrackingNumber(trackingNumber)

    suspend fun insertAddress(address: SavedAddress) = db.savedAddressDao().insertAddress(address)

    suspend fun deleteAddress(id: Int) = db.savedAddressDao().deleteAddress(id)

    suspend fun insertShipment(shipment: Shipment): Long {
        val id = db.shipmentDao().insertShipment(shipment)
        // Also automatically create a courier task if the status is "已下单" (Pickup task) or "到达派送网点" (Delivery task)
        val tracking = shipment.trackingNumber
        if (shipment.status == "已下单") {
            db.courierTaskDao().insertTask(
                CourierTask(
                    shipmentId = id.toInt(),
                    trackingNumber = tracking,
                    taskType = "PICKUP",
                    clientName = shipment.senderName,
                    clientPhone = shipment.senderPhone,
                    address = shipment.senderAddress,
                    status = "PENDING",
                    reward = 4.50
                )
            )
        }
        return id
    }

    suspend fun updateShipment(shipment: Shipment) = db.shipmentDao().updateShipment(shipment)

    suspend fun deleteShipment(id: Int) = db.shipmentDao().deleteShipment(id)

    suspend fun insertNotification(notification: NotificationMessage) =
        db.notificationMessageDao().insertNotification(notification)

    suspend fun markNotificationAsRead(id: Int) = db.notificationMessageDao().markAsRead(id)

    suspend fun markAllNotificationsAsRead() = db.notificationMessageDao().markAllAsRead()

    suspend fun insertTask(task: CourierTask) = db.courierTaskDao().insertTask(task)

    suspend fun updateTask(task: CourierTask) = db.courierTaskDao().updateTask(task)

    // Simulates the flow of a package from order creation to delivery, adding a transition log
    suspend fun progressShipmentStatus(trackingNumber: String): Shipment? {
        val shipment = db.shipmentDao().getShipmentByTrackingNumber(trackingNumber) ?: return null
        val nextStatus = when (shipment.status) {
            "已下单" -> "已揽收"
            "已揽收" -> "分拨中心转运"
            "分拨中心转运" -> "干线干线运输"
            "干线干线运输" -> "到达派送网点"
            "到达派送网点" -> "派送中"
            "派送中" -> "已签收"
            else -> return shipment // Already signed for or completed
        }

        val logTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val logDesc = when (nextStatus) {
            "已揽收" -> "【上海市】您的包裹已由快递员[张星]揽收，正发往上海中心分拨点。"
            "分拨中心转运" -> "【上海分拨点】您的包裹在上海分拨中心完成智能分拣，正装车发往北京市分拨中心。"
            "干线干线运输" -> "【干线干线】包裹已上京沪高速干线运输车，GPS监控正常，预计明日送达。"
            "到达派送网点" -> "【北京市】您的包裹已抵达北京朝阳区朝外街道网点，正准备分拨派送。"
            "派送中" -> "【北京市】北京市朝阳区派件员[李达](电话: 13812345678)正在为您派件，请保持手机畅通。"
            "已签收" -> "【已签收】您的包裹已签收，签收人：本人签收（放置在自提柜）。感谢使用星递物流！"
            else -> "包裹状态变更"
        }

        // Add log entry to progress JSON
        val currentLogs = parseProgressJson(shipment.progressJson).toMutableList()
        currentLogs.add(ProgressLog(logTime, logDesc, nextStatus))
        val newProgressJson = serializeProgressLogs(currentLogs)

        val updatedShipment = shipment.copy(
            status = nextStatus,
            progressJson = newProgressJson
        )
        db.shipmentDao().updateShipment(updatedShipment)

        // Also add a system notification
        db.notificationMessageDao().insertNotification(
            NotificationMessage(
                title = "运单状态更新: ${shipment.trackingNumber}",
                content = logDesc,
                type = "TRANSIT"
            )
        )

        // Update corresponding courier task status if applicable
        val tasks = db.courierTaskDao().getAllTasks().first()
        val matchTask = tasks.find { it.trackingNumber == trackingNumber }
        if (matchTask != null) {
            val updatedTaskStatus = when (nextStatus) {
                "已揽收" -> if (matchTask.taskType == "PICKUP") "COMPLETED" else matchTask.status
                "已签收" -> if (matchTask.taskType == "DELIVERY") "COMPLETED" else matchTask.status
                "派送中" -> if (matchTask.taskType == "DELIVERY") "ONGOING" else matchTask.status
                else -> matchTask.status
            }
            if (updatedTaskStatus != matchTask.status) {
                db.courierTaskDao().updateTask(matchTask.copy(status = updatedTaskStatus))
            }
        }

        return updatedShipment
    }

    suspend fun seedInitialDataIfEmpty() {
        // Only seed if shipments are empty
        val currentShipments = db.shipmentDao().getAllShipments().first()
        if (currentShipments.isNotEmpty()) return

        // 1. Seed Saved Addresses
        val seedAddresses = listOf(
            SavedAddress(name = "王小明", phone = "13588889999", area = "北京市朝阳区", detail = "建国路88号SOHO现代城B座2501室", tag = "公司", isDefault = true),
            SavedAddress(name = "李华", phone = "18611112222", area = "上海市浦东新区", detail = "张江高科技园区科苑路399号", tag = "学校", isDefault = false),
            SavedAddress(name = "张桂兰", phone = "13900008888", area = "四川省成都市武侯区", detail = "科华北路100号蓝天小区3栋2单元501", tag = "家", isDefault = false)
        )
        for (addr in seedAddresses) {
            db.savedAddressDao().insertAddress(addr)
        }

        // 2. Seed Shipments with realistic histories
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val now = System.currentTimeMillis()

        // Package 1: Just ordered, pending pickup
        val p1Logs = listOf(
            ProgressLog(format.format(Date(now - 3600000)), "【已下单】商家已提报发货，星递物流正等待上门揽收。", "已下单")
        )
        val s1 = Shipment(
            trackingNumber = "XE8801923485CN",
            senderName = "张桂兰",
            senderPhone = "13900008888",
            senderAddress = "四川省成都市武侯区科华北路100号",
            receiverName = "王小明",
            receiverPhone = "13588889999",
            receiverAddress = "北京市朝阳区建国路88号SOHO现代城",
            weight = 1.5,
            size = "标准",
            category = "食品",
            price = 15.0,
            insurance = 0.0,
            status = "已下单",
            progressJson = serializeProgressLogs(p1Logs),
            timestamp = now - 3600000,
            note = "易碎品，请小心轻放"
        )

        // Package 2: In transit
        val p2Logs = listOf(
            ProgressLog(format.format(Date(now - 72000000)), "【已下单】寄件人已提交寄件申请。", "已下单"),
            ProgressLog(format.format(Date(now - 64000000)), "【广州市】快递员[周星]已上门揽收货物。", "已揽收"),
            ProgressLog(format.format(Date(now - 50000000)), "【广州分拨点】快件到达广州智能转运中心，进行快速分选装车。", "分拨中心转运"),
            ProgressLog(format.format(Date(now - 30000000)), "【干线干线】京广物流通道特快卡车已发车，预计明日清晨到达北京中心。", "干线干线运输")
        )
        val s2 = Shipment(
            trackingNumber = "XE8811094328CN",
            senderName = "陈经理",
            senderPhone = "13766667777",
            senderAddress = "广东省广州市天河区珠江新城花城大道66号",
            receiverName = "王小明",
            receiverPhone = "13588889999",
            receiverAddress = "北京市朝阳区建国路88号SOHO现代城",
            weight = 0.8,
            size = "文件",
            category = "其他",
            price = 22.0,
            insurance = 2000.0,
            status = "干线干线运输",
            progressJson = serializeProgressLogs(p2Logs),
            timestamp = now - 72000000,
            note = "重要商业机密文件，必须本人签收"
        )

        // Package 3: Delivered
        val p3Logs = listOf(
            ProgressLog("2026-07-06 10:12:00", "【已下单】寄件订单建立。", "已下单"),
            ProgressLog("2026-07-06 14:05:00", "【上海市】快递员[张星]已揽收快件。", "已揽收"),
            ProgressLog("2026-07-06 18:30:00", "【上海分拨点】分拨中心智能分拣装车发往成都市。", "分拨中心转运"),
            ProgressLog("2026-07-07 09:20:00", "【成都市】快件抵达成都分拨中心。", "分拨中心转运"),
            ProgressLog("2026-07-07 11:15:00", "【成都市】朝阳分部派送员[刘超]开始派送。", "派送中"),
            ProgressLog("2026-07-07 13:45:00", "【已签收】已签收，签收人：[张桂兰]本人签收。感谢您信任星递物流！", "已签收")
        )
        val s3 = Shipment(
            trackingNumber = "XE8805521937CN",
            senderName = "李华",
            senderPhone = "18611112222",
            senderAddress = "上海市浦东新区张江高科技园区",
            receiverName = "张桂兰",
            receiverPhone = "13900008888",
            receiverAddress = "四川省成都市武侯区科华北路100号",
            weight = 4.2,
            size = "标准",
            category = "电子产品",
            price = 35.0,
            insurance = 5000.0,
            status = "已签收",
            progressJson = serializeProgressLogs(p3Logs),
            timestamp = now - 180000000,
            note = "电子配件，防潮包装"
        )

        val id1 = db.shipmentDao().insertShipment(s1)
        val id2 = db.shipmentDao().insertShipment(s2)
        val id3 = db.shipmentDao().insertShipment(s3)

        // 3. Seed Notification Messages
        val seedNotifications = listOf(
            NotificationMessage(title = "欢迎使用星递物流！", content = "您的数字物流账户已注册成功。我们为您提供全国首创的秒级智能路由追踪和AI智能快递客服服务，一站式解决您的包裹托运需求。", type = "SYSTEM"),
            NotificationMessage(title = "快件在途提醒", content = "您的运单 XE8811094328CN 包裹已经完成分拣，搭载星递1号京广航空班机/高速专线运输车发往北京分拨中心。", type = "TRANSIT"),
            NotificationMessage(title = "签收成功提醒", content = "您的运单 XE8805521937CN 已于2026-07-07由张桂兰签收成功，签收方式：本人签收。感谢使用星递服务！", type = "DELIVERY")
        )
        for (notif in seedNotifications) {
            db.notificationMessageDao().insertNotification(notif)
        }

        // 4. Seed Courier Tasks for today
        val seedTasks = listOf(
            CourierTask(shipmentId = id1.toInt(), trackingNumber = s1.trackingNumber, taskType = "PICKUP", clientName = s1.senderName, clientPhone = s1.senderPhone, address = s1.senderAddress, status = "PENDING", reward = 5.00),
            CourierTask(shipmentId = id2.toInt(), trackingNumber = s2.trackingNumber, taskType = "DELIVERY", clientName = s2.receiverName, clientPhone = s2.receiverPhone, address = s2.receiverAddress, status = "PENDING", reward = 4.50),
            CourierTask(shipmentId = 999, trackingNumber = "XE8899120485CN", taskType = "PICKUP", clientName = "周女士", clientPhone = "13699998888", address = "四川省成都市武侯区玉林路1号玉林小区", status = "COMPLETED", reward = 5.20)
        )
        for (task in seedTasks) {
            db.courierTaskDao().insertTask(task)
        }
    }

    // Helper functions for parsing and serializing simple progress logs (we use hand-rolled string splitting to avoid dependency issues or heavy parsing)
    fun parseProgressJson(json: String): List<ProgressLog> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<ProgressLog>()
        val blocks = json.split("|||")
        for (block in blocks) {
            if (block.isBlank()) continue
            val parts = block.split("###")
            if (parts.size >= 3) {
                list.add(ProgressLog(parts[0], parts[1], parts[2]))
            }
        }
        return list
    }

    fun serializeProgressLogs(logs: List<ProgressLog>): String {
        return logs.joinToString("|||") { "${it.time}###${it.desc}###${it.status}" }
    }
}

data class ProgressLog(
    val time: String,
    val desc: String,
    val status: String
)
