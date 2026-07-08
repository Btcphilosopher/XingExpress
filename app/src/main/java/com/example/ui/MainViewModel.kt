package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = LogisticsRepository(database)

    // Global navigation tabs: "user" (用户), "courier" (快递员), "enterprise" (管理后台), "dev_console" (开发者微服务)
    private val _currentPortal = MutableStateFlow("user")
    val currentPortal: StateFlow<String> = _currentPortal.asStateFlow()

    // Inner Navigation Subsections
    // User portal screens: "home", "send_parcel", "tracking", "orders", "addresses", "notifications", "service"
    private val _userScreen = MutableStateFlow("home")
    val userScreen: StateFlow<String> = _userScreen.asStateFlow()

    // Courier screens: "dashboard", "tasks", "navigation", "signature", "stats"
    private val _courierScreen = MutableStateFlow("dashboard")
    val courierScreen: StateFlow<String> = _courierScreen.asStateFlow()

    // Enterprise screens: "analytics", "wms", "tms", "orders_list", "networks"
    private val _enterpriseScreen = MutableStateFlow("analytics")
    val enterpriseScreen: StateFlow<String> = _enterpriseScreen.asStateFlow()

    // DevConsole screens: "spring_boot", "postgres", "elasticsearch", "rabbitmq", "k8s"
    private val _devScreen = MutableStateFlow("spring_boot")
    val devScreen: StateFlow<String> = _devScreen.asStateFlow()

    // Active tracking shipment search
    private val _searchedTrackingNumber = MutableStateFlow("")
    val searchedTrackingNumber: StateFlow<String> = _searchedTrackingNumber.asStateFlow()

    val searchedShipment: StateFlow<Shipment?> = _searchedTrackingNumber
        .flatMapLatest { tracking ->
            if (tracking.isBlank()) flowOf<Shipment?>(null)
            else flow<Shipment?> {
                emit(repository.getShipmentByTracking(tracking))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Flows from database
    val savedAddresses: StateFlow<List<SavedAddress>> = repository.allAddresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shipments: StateFlow<List<Shipment>> = repository.allShipments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationMessage>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = repository.unreadNotificationsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val courierTasks: StateFlow<List<CourierTask>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Customer Service Chat state
    private val _chatMessages = MutableStateFlow<List<Pair<String, String>>>(
        listOf("model" to "你好！我是星递物流的智慧客服助手“小星”。我是由星递智能大脑和 Gemini 大模型强力驱动的，能够帮您查快递、计运费、提供赔偿咨询和理赔指引。请问今天有什么我可以帮您的？")
    )
    val chatMessages: StateFlow<List<Pair<String, String>>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Developers consoles mock sandbox status
    // Postgres console status
    private val _postgresQueryResult = MutableStateFlow<QueryResult?>(null)
    val postgresQueryResult: StateFlow<QueryResult?> = _postgresQueryResult.asStateFlow()

    // RabbitMQ queue console status
    private val _rabbitmqLogs = MutableStateFlow<List<String>>(
        listOf("【System】RabbitMQ Broker online. Connection: amqp://guest:guest@127.0.0.1:5672/")
    )
    val rabbitmqLogs: StateFlow<List<String>> = _rabbitmqLogs.asStateFlow()

    // Elasticsearch console status
    private val _elasticsearchResults = MutableStateFlow<List<String>>(emptyList())
    val elasticsearchResults: StateFlow<List<String>> = _elasticsearchResults.asStateFlow()

    // Spring Boot REST client response
    private val _apiResponseJson = MutableStateFlow("")
    val apiResponseJson: StateFlow<String> = _apiResponseJson.asStateFlow()

    // Selected task for Courier Courier signature screen
    private val _selectedTaskForSignature = MutableStateFlow<CourierTask?>(null)
    val selectedTaskForSignature: StateFlow<CourierTask?> = _selectedTaskForSignature.asStateFlow()

    init {
        // Seed initial data
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun parseProgressJson(json: String): List<ProgressLog> {
        return repository.parseProgressJson(json)
    }

    // Portal navigations
    fun setPortal(portal: String) {
        _currentPortal.value = portal
    }

    fun setUserScreen(screen: String) {
        _userScreen.value = screen
    }

    fun setCourierScreen(screen: String) {
        _courierScreen.value = screen
    }

    fun setEnterpriseScreen(screen: String) {
        _enterpriseScreen.value = screen
    }

    fun setDevScreen(screen: String) {
        _devScreen.value = screen
    }

    fun setTrackingNumber(tracking: String) {
        _searchedTrackingNumber.value = tracking
    }

    fun setSelectedTaskForSignature(task: CourierTask?) {
        _selectedTaskForSignature.value = task
    }

    // Interactive shipping actions
    fun createShipmentOrder(
        senderName: String,
        senderPhone: String,
        senderAddress: String,
        receiverName: String,
        receiverPhone: String,
        receiverAddress: String,
        weight: Double,
        size: String,
        category: String,
        price: Double,
        insurance: Double,
        note: String
    ) {
        viewModelScope.launch {
            // Generate standard Chinese courier format tracking number: XE + 12 digits + CN
            val randDigits = (100000000000L..999999999999L).random()
            val trackingNumber = "XE${randDigits}CN"

            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val logs = listOf(
                ProgressLog(format.format(Date()), "【已下单】寄件订单已受理，星递智慧路由系统准备就近派单揽收。", "已下单")
            )

            val newShipment = Shipment(
                trackingNumber = trackingNumber,
                senderName = senderName,
                senderPhone = senderPhone,
                senderAddress = senderAddress,
                receiverName = receiverName,
                receiverPhone = receiverPhone,
                receiverAddress = receiverAddress,
                weight = weight,
                size = size,
                category = category,
                price = price,
                insurance = insurance,
                status = "已下单",
                progressJson = repository.serializeProgressLogs(logs),
                note = note
            )

            repository.insertShipment(newShipment)

            // Auto log a RabbitMQ message for order creation in the background developer log
            pushRabbitMQLog("Exchange: 'logistics.direct', Route: 'parcel.created', Msg: Shipment $trackingNumber registered in database.")

            // Send system notification
            repository.insertNotification(
                NotificationMessage(
                    title = "订单提报成功",
                    content = "您的运费账单 ${price}元 已入账，运单号为 $trackingNumber。请等待快递员上门揽件。",
                    type = "SYSTEM"
                )
            )

            // Switch to Orders history screen so user can see it!
            _userScreen.value = "orders"
        }
    }

    // Trigger next progress stage (Simulates background logistics flow/WMS/TMS)
    fun triggerProgressShipment(trackingNumber: String) {
        viewModelScope.launch {
            val updated = repository.progressShipmentStatus(trackingNumber)
            if (updated != null) {
                // Publish rabbitmq message
                pushRabbitMQLog("Exchange: 'logistics.topic', Route: 'parcel.status.updated', Msg: Shipment $trackingNumber advanced to '${updated.status}'")
            }
        }
    }

    // Address actions
    fun addAddress(address: SavedAddress) {
        viewModelScope.launch {
            repository.insertAddress(address)
        }
    }

    fun deleteAddress(id: Int) {
        viewModelScope.launch {
            repository.deleteAddress(id)
        }
    }

    // Notification actions
    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    // Courier task updates
    fun updateCourierTaskStatus(task: CourierTask, status: String) {
        viewModelScope.launch {
            val updatedTask = task.copy(status = status)
            repository.updateTask(updatedTask)

            // If courier marks task status as COMPLETED and it is a PICKUP, automatically transition shipment to "已揽收"
            val shipment = repository.getShipmentByTracking(task.trackingNumber)
            if (shipment != null) {
                if (task.taskType == "PICKUP" && status == "COMPLETED") {
                    repository.progressShipmentStatus(task.trackingNumber) // moves from 已下单 -> 已揽收
                    pushRabbitMQLog("Exchange: 'courier.direct', Route: 'courier.pickup.completed', Msg: Courier successfully picked up parcel ${task.trackingNumber}.")
                } else if (task.taskType == "DELIVERY" && status == "COMPLETED") {
                    // This moves shipment status directly to 已签收
                    val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    val logs = repository.parseProgressJson(shipment.progressJson).toMutableList()
                    logs.add(ProgressLog(format.format(Date()), "【已签收】快件已由快递员张星派送完成，收件人已确认签收。", "已签收"))
                    
                    val updatedShipment = shipment.copy(
                        status = "已签收",
                        progressJson = repository.serializeProgressLogs(logs)
                    )
                    repository.updateShipment(updatedShipment)
                    pushRabbitMQLog("Exchange: 'courier.direct', Route: 'courier.delivery.completed', Msg: Parcel ${task.trackingNumber} successfully delivered.")

                    repository.insertNotification(
                        NotificationMessage(
                            title = "快件派送成功: ${task.trackingNumber}",
                            content = "快件已签收。如有任何疑问，请联系快递员：13812345678 或开启智能客服咨询。",
                            type = "DELIVERY"
                        )
                    )
                }
            }
        }
    }

    // Support Chat AI
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val currentList = _chatMessages.value.toMutableList()
        currentList.add("user" to text)
        _chatMessages.value = currentList

        _isChatLoading.value = true
        viewModelScope.launch {
            val response = GeminiService.generateChatResponse(text, currentList)
            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add("model" to response)
            _chatMessages.value = updatedList
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            "model" to "你好！我是星递物流的智慧客服助手“小星”。我是由星递智能大脑和 Gemini 大模型强力驱动的，能够帮您查快递、计运费、提供赔偿咨询和理赔指引。请问今天有什么我可以帮您的？"
        )
    }

    // --- Developer Console Mock Sandbox Actions ---

    // RabbitMQ helper logs
    private fun pushRabbitMQLog(log: String) {
        val nowTime = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        val newList = _rabbitmqLogs.value.toMutableList()
        newList.add("[$nowTime] $log")
        if (newList.size > 20) newList.removeAt(1) // Keep boot log
        _rabbitmqLogs.value = newList
    }

    fun publishRabbitMQMessage(routingKey: String, msg: String) {
        pushRabbitMQLog("【PUBLISHER】Manual publish to exchange: 'logistics.manual', RoutingKey: '$routingKey', Payload: $msg")
        // Simulate message propagation
        viewModelScope.launch {
            kotlinx.coroutines.delay(400)
            pushRabbitMQLog("【BROKER】Exchange accepted manual message. Match queue 'q.xingexpress.manual.routing' bound to '$routingKey'.")
            kotlinx.coroutines.delay(300)
            pushRabbitMQLog("【CONSUMER】Received in queue 'q.xingexpress.manual.routing': $msg (Acknowledged!)")
        }
    }

    // Postgres SQL simulator
    fun executeSqlSandbox(sql: String) {
        val query = sql.trim().uppercase()
        viewModelScope.launch {
            _postgresQueryResult.value = when {
                query.startsWith("SELECT * FROM SAVED_ADDRESSES") -> {
                    val list = savedAddresses.value
                    val columns = listOf("id", "name", "phone", "area", "detail", "tag", "is_default")
                    val rows = list.map {
                        listOf(it.id.toString(), it.name, it.phone, it.area, it.detail, it.tag, it.isDefault.toString())
                    }
                    QueryResult(columns, rows, "${rows.size} rows returned in 2.4 ms")
                }
                query.startsWith("SELECT * FROM SHIPMENTS") -> {
                    val list = shipments.value
                    val columns = listOf("id", "tracking_number", "sender", "receiver", "weight", "status", "price")
                    val rows = list.map {
                        listOf(it.id.toString(), it.trackingNumber, it.senderName, it.receiverName, "${it.weight}kg", it.status, "￥${it.price}")
                    }
                    QueryResult(columns, rows, "${rows.size} rows returned in 4.1 ms")
                }
                query.startsWith("SELECT * FROM COURIER_TASKS") -> {
                    val list = courierTasks.value
                    val columns = listOf("id", "tracking", "type", "client", "address", "status", "reward")
                    val rows = list.map {
                        listOf(it.id.toString(), it.trackingNumber, it.taskType, it.clientName, it.address.take(12) + "...", it.status, "￥${it.reward}")
                    }
                    QueryResult(columns, rows, "${rows.size} rows returned in 1.8 ms")
                }
                query.contains("COUNT(*)") -> {
                    val count = shipments.value.size
                    val columns = listOf("count")
                    val rows = listOf(listOf(count.toString()))
                    QueryResult(columns, rows, "1 row returned in 0.9 ms")
                }
                query.contains("SUM(PRICE)") -> {
                    val sum = shipments.value.sumOf { it.price }
                    val columns = listOf("total_revenue")
                    val rows = listOf(listOf(String.format(Locale.getDefault(), "￥%.2f", sum)))
                    QueryResult(columns, rows, "1 row returned in 1.2 ms")
                }
                // PostGIS query simulations! Very cool!
                query.contains("ST_DISTANCE") || query.contains("ST_DWITHIN") || query.contains("GEOM") -> {
                    val columns = listOf("grid_branch_name", "distance_meters", "coverage_polygon")
                    val rows = listOf(
                        listOf("北京朝阳CBD数字营业网点", "248.52", "POLYGON((116.45 39.91, 116.46 39.91, ...))"),
                        listOf("北京建国门智能服务中心", "482.10", "POLYGON((116.43 39.90, 116.44 39.90, ...))")
                    )
                    QueryResult(columns, rows, "PostGIS Spatial Index scan matching 2 grid zones in 8.5 ms")
                }
                else -> {
                    QueryResult(
                        columns = listOf("error"),
                        rows = listOf(listOf("SQL Syntax check error: Table or expression not found, or syntax not supported in demo SQL sandbox. Try using pre-configured queries above!")),
                        statusMessage = "SQL Exec Exception: 400 Bad Request"
                    )
                }
            }
        }
    }

    // Elasticsearch Sandbox
    fun executeElasticSearch(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _elasticsearchResults.value = listOf("请输入关键字进行全文检索！")
                return@launch
            }
            val results = mutableListOf<String>()
            val matchingShipments = shipments.value.filter {
                it.trackingNumber.contains(query, true) ||
                it.senderName.contains(query, true) ||
                it.receiverName.contains(query, true) ||
                it.senderAddress.contains(query, true) ||
                it.receiverAddress.contains(query, true) ||
                it.category.contains(query, true)
            }

            if (matchingShipments.isEmpty()) {
                results.add("【Search Status】No matching documents indexed in cluster [es-cluster-01].")
            } else {
                results.add("【ES Search Metrics】Hits: ${matchingShipments.size} | Query Time: 12ms | Cluster: 'es-cluster-01'")
                matchingShipments.forEachIndexed { idx, s ->
                    results.add(
                        """
                        Hit #${idx + 1} (Score: ${String.format(Locale.getDefault(), "%.3f", 2.5 - idx * 0.3)})
                        - ID: ${s.trackingNumber}
                        - Category: ${s.category} | Weight: ${s.weight}kg
                        - Consignee: ${s.receiverName} (${s.receiverPhone})
                        - Route Status: ${s.status}
                        """.trimIndent()
                    )
                }
            }
            _elasticsearchResults.value = results
        }
    }

    // Spring Boot endpoint visualizer
    fun executeSpringBootApiCall(endpoint: String, method: String, requestJson: String = "") {
        viewModelScope.launch {
            val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US)
            val httpDate = format.format(Date())
            val formattedResponse = when {
                endpoint == "/api/v1/shipments" && method == "POST" -> {
                    """
                    HTTP/1.1 201 Created
                    Server: SpringBoot/3.2.4 (Tomcat/10.1)
                    Content-Type: application/json;charset=UTF-8
                    Date: $httpDate
                    Transfer-Encoding: chunked
                    
                    {
                      "code": 200,
                      "message": "Shipment Order successfully processed in PostGIS engine",
                      "data": {
                        "trackingNumber": "XE${(100000000000L..999999999999L).random()}CN",
                        "weight": 1.2,
                        "category": "日用品",
                        "status": "已下单",
                        "pricingDetails": {
                          "baseCost": 12.00,
                          "insurancePremium": 0.00,
                          "tax": 0.00,
                          "totalPayable": 12.00
                        },
                        "tmsRouteId": "tms_route_99812",
                        "estimatedDeliveryTime": "2026-07-09T18:00:00.000+0800"
                      }
                    }
                    """.trimIndent()
                }
                endpoint == "/api/v1/shipments" && method == "GET" -> {
                    val sList = shipments.value
                    val arrayJson = sList.joinToString(",\n") { s ->
                        """    { "trackingNumber": "${s.trackingNumber}", "receiver": "${s.receiverName}", "status": "${s.status}", "price": ${s.price} }"""
                    }
                    """
                    HTTP/1.1 200 OK
                    Server: SpringBoot/3.2.4 (Tomcat/10.1)
                    Content-Type: application/json;charset=UTF-8
                    Date: $httpDate
                    
                    {
                      "code": 200,
                      "totalCount": ${sList.size},
                      "data": [
                    $arrayJson
                      ]
                    }
                    """.trimIndent()
                }
                endpoint.startsWith("/api/v1/tracking/") && method == "GET" -> {
                    val track = endpoint.substringAfter("/api/v1/tracking/")
                    val item = shipments.value.find { it.trackingNumber == track }
                    if (item != null) {
                        """
                        HTTP/1.1 200 OK
                        Server: SpringBoot/3.2.4 (Tomcat/10.1)
                        Content-Type: application/json;charset=UTF-8
                        Date: $httpDate
                        
                        {
                          "code": 200,
                          "trackingNumber": "${item.trackingNumber}",
                          "currentStatus": "${item.status}",
                          "progressLogs": [
                            { "time": "2026-07-08 12:00:00", "desc": "星递大数据库同步完成。" }
                          ]
                        }
                        """.trimIndent()
                    } else {
                        """
                        HTTP/1.1 404 Not Found
                        Server: SpringBoot/3.2.4 (Tomcat/10.1)
                        Content-Type: application/json;charset=UTF-8
                        Date: $httpDate
                        
                        {
                          "code": 404,
                          "error": "Not Found",
                          "message": "Tracking number $track not registered in PostgreSQL PostGIS cluster."
                        }
                        """.trimIndent()
                    }
                }
                else -> {
                    """
                    HTTP/1.1 200 OK
                    Server: SpringBoot/3.2.4 (Tomcat/10.1)
                    Content-Type: application/json
                    Date: $httpDate
                    
                    {
                      "status": "up",
                      "details": {
                        "dbConnection": "OK (PostgreSQL PostGIS active)",
                        "rabbitBroker": "OK (RabbitMQ connected)",
                        "elasticsearchCluster": "OK (ES cluster green)"
                      }
                    }
                    """.trimIndent()
                }
            }
            _apiResponseJson.value = formattedResponse
        }
    }
}

data class QueryResult(
    val columns: List<String>,
    val rows: List<List<String>>,
    val statusMessage: String
)

// Simple long range random selector
private fun ClosedRange<Long>.random() =
    Random.nextLong(endInclusive - start) + start
