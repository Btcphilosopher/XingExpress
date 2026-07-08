@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SavedAddress
import com.example.data.Shipment
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPortal(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val screen by viewModel.userScreen.collectAsState()

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "UserPortalNavigation"
        ) { targetScreen ->
            when (targetScreen) {
                "home" -> UserHomeScreen(viewModel)
                "send_parcel" -> SendParcelScreen(viewModel)
                "tracking" -> TrackingScreen(viewModel)
                "orders" -> OrdersScreen(viewModel)
                "addresses" -> AddressBookScreen(viewModel)
                "notifications" -> NotificationsScreen(viewModel)
                "service" -> ServiceScreen(viewModel)
                else -> UserHomeScreen(viewModel)
            }
        }
    }
}

// User Home Screen
@Composable
fun UserHomeScreen(viewModel: MainViewModel) {
    val scrollState = rememberScrollState()
    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()
    val shipments by viewModel.shipments.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Brand Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "星递物流",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "XingExpress • 智慧供应链与绿色货运",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { viewModel.setUserScreen("notifications") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notification Center",
                    tint = MaterialTheme.colorScheme.primary
                )
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = unreadCount.toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Hero Image Illustration - loaded dynamically from generated static resource!
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Smart Logistics Technology Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Dark Gradient overlay to make text pop
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        )
                    )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "星驰天下 快递速达",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "依托 AI 大模型 + PostGIS 智能路由，全国特快当日必达",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Quick Search Tracking Bar
        var trackingInput by remember { mutableStateOf("") }
        OutlinedTextField(
            value = trackingInput,
            onValueChange = { trackingInput = it },
            placeholder = { Text("输入14位运单号进行秒级实时追踪 (如 XE...)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_input"),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (trackingInput.isNotBlank()) {
                            viewModel.setTrackingNumber(trackingInput.trim())
                            viewModel.setUserScreen("tracking")
                        }
                    },
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Tracker",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Primary Logistics Actions Grid
        Text(text = "智慧物流核心服务", fontSize = 14.sp, fontWeight = FontWeight.Bold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LogisticsHomeButton(
                title = "我要寄件",
                subtitle = "上门揽件/冷链大件",
                icon = Icons.Default.LocalShipping,
                backgroundColor = MaterialTheme.colorScheme.primary,
                textColor = Color.White,
                modifier = Modifier.weight(1f).testTag("action_send_parcel")
            ) {
                viewModel.setUserScreen("send_parcel")
            }

            LogisticsHomeButton(
                title = "智能追踪",
                subtitle = "GIS路径/预计送达",
                icon = Icons.Default.MyLocation,
                backgroundColor = MaterialTheme.colorScheme.tertiary,
                textColor = Color.White,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setUserScreen("tracking")
            }
        }

        // Small Secondary Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryMenuButton(
                title = "我的运单",
                icon = Icons.Default.ReceiptLong,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setUserScreen("orders")
            }
            SecondaryMenuButton(
                title = "常用地址",
                icon = Icons.Default.Contacts,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setUserScreen("addresses")
            }
            SecondaryMenuButton(
                title = "AI 智能客服",
                icon = Icons.Default.QuestionAnswer,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setUserScreen("service")
            }
        }

        // Recent Parcels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "我的最近包裹", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "查看全部",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { viewModel.setUserScreen("orders") }
            )
        }

        if (shipments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "暂无寄件历史，快去体验一分钟极速寄件吧！", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            shipments.take(3).forEach { shipment ->
                RecentShipmentCard(shipment = shipment) {
                    viewModel.setTrackingNumber(shipment.trackingNumber)
                    viewModel.setUserScreen("tracking")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun LogisticsHomeButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textColor
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun SecondaryMenuButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun RecentShipmentCard(shipment: Shipment, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (shipment.status == "已签收") MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (shipment.status == "已签收") Icons.Default.CheckCircle else Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = if (shipment.status == "已签收") Color.Gray else MaterialTheme.colorScheme.primary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = shipment.trackingNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    Text(
                        text = shipment.status,
                        color = if (shipment.status == "已签收") Color.Gray else MaterialTheme.colorScheme.tertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${shipment.senderName} 寄往 ${shipment.receiverName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "品类: ${shipment.category} | 重量: ${shipment.weight}kg",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

// Send Parcel Screen
@Composable
fun SendParcelScreen(viewModel: MainViewModel) {
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    var senderName by remember { mutableStateOf("") }
    var senderPhone by remember { mutableStateOf("") }
    var senderAddress by remember { mutableStateOf("") }

    var receiverName by remember { mutableStateOf("") }
    var receiverPhone by remember { mutableStateOf("") }
    var receiverAddress by remember { mutableStateOf("") }

    var weightInput by remember { mutableStateOf("1.0") }
    var sizeSelection by remember { mutableStateOf("标准") } // Standard, Document, Heavy
    var categorySelection by remember { mutableStateOf("日用品") } // Household, Digital, Food, Apparel
    var insuranceInput by remember { mutableStateOf("0") }
    var noteInput by remember { mutableStateOf("") }

    var selectedService by remember { mutableStateOf("标快") } // 标快, 特快, 冷链

    // Dynamic price calculation
    val price: Double = remember(weightInput, selectedService, insuranceInput) {
        val w = weightInput.toDoubleOrNull() ?: 1.0
        val ins = insuranceInput.toDoubleOrNull() ?: 0.0
        val base = when (selectedService) {
            "特快" -> 18.0 + (w - 1.0).coerceAtLeast(0.0) * 8.0
            "大件/冷链" -> 35.0 + (w - 1.0).coerceAtLeast(0.0) * 5.0
            else -> 10.0 + (w - 1.0).coerceAtLeast(0.0) * 3.5 // 标快
        }
        val insPremium = ins * 0.001 // 0.1% insurance fee
        base + insPremium
    }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("新建寄件订单", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Address import selection dialog helper
            if (savedAddresses.isNotEmpty()) {
                var showAddressSelector by remember { mutableStateOf(false) }
                var activeAddressTarget by remember { mutableStateOf("sender") } // sender or receiver

                Text(
                    text = "📥 从常用地址簿导入：",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        activeAddressTarget = "sender"
                        showAddressSelector = true
                    }
                )

                if (showAddressSelector) {
                    AlertDialog(
                        onDismissRequest = { showAddressSelector = false },
                        title = { Text("选择常用地址") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { activeAddressTarget = "sender" },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (activeAddressTarget == "sender") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (activeAddressTarget == "sender") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Text("导入发件人")
                                    }
                                    Button(
                                        onClick = { activeAddressTarget = "receiver" },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (activeAddressTarget == "receiver") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (activeAddressTarget == "receiver") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Text("导入收件人")
                                    }
                                }
                                Divider(modifier = Modifier.padding(vertical = 4.dp))
                                LazyColumn(modifier = Modifier.height(200.dp)) {
                                    items(savedAddresses) { addr ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clickable {
                                                    if (activeAddressTarget == "sender") {
                                                        senderName = addr.name
                                                        senderPhone = addr.phone
                                                        senderAddress = "${addr.area} ${addr.detail}"
                                                    } else {
                                                        receiverName = addr.name
                                                        receiverPhone = addr.phone
                                                        receiverAddress = "${addr.area} ${addr.detail}"
                                                    }
                                                    showAddressSelector = false
                                                },
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text("${addr.name} - ${addr.phone}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text("${addr.area}${addr.detail}", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showAddressSelector = false }) { Text("关闭") }
                        }
                    )
                }
            }

            // Sender Details Block
            Text(text = "📤 发件人信息", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = senderName,
                onValueChange = { senderName = it },
                label = { Text("姓名") },
                modifier = Modifier.fillMaxWidth().testTag("sender_name_input")
            )
            OutlinedTextField(
                value = senderPhone,
                onValueChange = { senderPhone = it },
                label = { Text("电话手机") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = senderAddress,
                onValueChange = { senderAddress = it },
                label = { Text("发件地址") },
                modifier = Modifier.fillMaxWidth()
            )

            // Receiver Details Block
            Text(text = "📥 收件人信息", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
            OutlinedTextField(
                value = receiverName,
                onValueChange = { receiverName = it },
                label = { Text("姓名") },
                modifier = Modifier.fillMaxWidth().testTag("receiver_name_input")
            )
            OutlinedTextField(
                value = receiverPhone,
                onValueChange = { receiverPhone = it },
                label = { Text("电话手机") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = receiverAddress,
                onValueChange = { receiverAddress = it },
                label = { Text("收件地址") },
                modifier = Modifier.fillMaxWidth()
            )

            // Parcel Specs
            Text(text = "📦 包裹规格", fontSize = 14.sp, fontWeight = FontWeight.Bold)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("包裹重量 (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = insuranceInput,
                    onValueChange = { insuranceInput = it },
                    label = { Text("保价金额 (元)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Service selection
            Text(text = "⚡ 配送服务对比与计算", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("标快", "特快", "大件/冷链").forEach { service ->
                    Button(
                        onClick = { selectedService = service },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedService == service) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selectedService == service) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(service, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Cost summary card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("服务类型", fontSize = 12.sp)
                        Text(selectedService, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("保价金额", fontSize = 12.sp)
                        Text("￥${insuranceInput.toDoubleOrNull() ?: 0.0}", fontSize = 12.sp)
                    }
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("总预估费用", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = String.format(Locale.getDefault(), "￥%.2f", price),
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("备注 (如：易碎品、本人签收等)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (senderName.isBlank() || receiverName.isBlank() || senderAddress.isBlank() || receiverAddress.isBlank()) {
                        // Normally display toast, but we can do validation
                        return@Button
                    }
                    viewModel.createShipmentOrder(
                        senderName = senderName,
                        senderPhone = senderPhone,
                        senderAddress = senderAddress,
                        receiverName = receiverName,
                        receiverPhone = receiverPhone,
                        receiverAddress = receiverAddress,
                        weight = weightInput.toDoubleOrNull() ?: 1.0,
                        size = sizeSelection,
                        category = categorySelection,
                        price = price,
                        insurance = insuranceInput.toDoubleOrNull() ?: 0.0,
                        note = noteInput
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_order_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("确认极速寄件（生成电子面单）", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Tracking & Maps Canvas Screen
@Composable
fun TrackingScreen(viewModel: MainViewModel) {
    val searchedTrackingNumber by viewModel.searchedTrackingNumber.collectAsState()
    val shipment by viewModel.searchedShipment.collectAsState()

    var inputTrack by remember { mutableStateOf(searchedTrackingNumber) }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("秒级实时物流追踪", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputTrack,
                    onValueChange = { inputTrack = it },
                    placeholder = { Text("请输入运单号 (XE...)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Button(
                    onClick = { viewModel.setTrackingNumber(inputTrack.trim()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("查询")
                }
            }

            if (shipment == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Text("暂未查询到运单轨迹信息", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("输入以 XE 开头的测试单号，或新建寄件订单后在此追踪。", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            } else {
                val s = shipment!!
                val logs = remember(s) { viewModel.parseProgressJson(s.progressJson) }

                // Interactive Custom Drawn Map Canvas (Highly detailed!)
                Text(text = "🗺️ 实时动态GIS路由网络监控", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                
                InteractiveRouteMap(status = s.status)

                Text(
                    text = "运单状态: ${s.status} | 号码: ${s.trackingNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                // Timeline Logs List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(logs.reversed()) { log ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Status timeline point
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (log.status == s.status) MaterialTheme.colorScheme.tertiary
                                            else Color.LightGray
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(40.dp)
                                        .background(Color.LightGray)
                                )
                            }
                            Column {
                                Text(text = log.time, fontSize = 10.sp, color = Color.Gray)
                                Text(
                                    text = log.desc,
                                    fontSize = 12.sp,
                                    fontWeight = if (log.status == s.status) FontWeight.Bold else FontWeight.Normal,
                                    color = if (log.status == s.status) MaterialTheme.colorScheme.onBackground else Color.Gray
                                )
                            }
                        }
                    }
                }

                // Quick Simulation Action: Allow advancing package status on screen to test!
                Button(
                    onClick = { viewModel.triggerProgressShipment(s.trackingNumber) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("💡 模拟物流流转（前进一个转运状态）")
                }
            }
        }
    }
}

// Custom drawn route map to simulate GPS coordinate and trajectory tracking beautifully without network risks
@Composable
fun InteractiveRouteMap(status: String) {
    val progressFactor = when (status) {
        "已下单" -> 0.05f
        "已揽收" -> 0.2f
        "分拨中心转运" -> 0.4f
        "干线干线运输" -> 0.6f
        "到达派送网点" -> 0.8f
        "派送中" -> 0.92f
        "已签收" -> 1.0f
        else -> 0.05f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE2E8F0))
            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. Draw elegant background grid lines representing spatial grids
            val paintEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            for (i in 0..6) {
                val x = (width / 6) * i
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
            }
            for (i in 0..4) {
                val y = (height / 4) * i
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            // 2. Draw standard Beijing-Shanghai route path
            val startNode = Offset(width * 0.15f, height * 0.75f) // Representing Chengdu or Shanghai
            val endNode = Offset(width * 0.85f, height * 0.25f)   // Representing Beijing

            // Draw connecting curved route line
            val controlPoint = Offset(width * 0.5f, height * 0.35f)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(startNode.x, startNode.y)
                quadraticTo(controlPoint.x, controlPoint.y, endNode.x, endNode.y)
            }
            drawPath(
                path = path,
                color = Color.Gray,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                )
            )

            // Draw covered route path (highlighted in orange!)
            val currentPos = getBezierCoordinate(startNode, controlPoint, endNode, progressFactor)
            val activePath = androidx.compose.ui.graphics.Path().apply {
                moveTo(startNode.x, startNode.y)
                // Draw a simple straight line up to current position
                val steps = 30
                for (step in 0..(steps * progressFactor).toInt()) {
                    val t = step.toFloat() / steps
                    val pt = getBezierCoordinate(startNode, controlPoint, endNode, t)
                    lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                path = activePath,
                color = Color(0xFFF97316), // Accent orange
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
            )

            // 3. Draw Stations and nodes
            // Start Station (Chengdu / Shanghai)
            drawCircle(color = Color(0xFF1E3A8A), radius = 10f, center = startNode)
            drawCircle(color = Color.White, radius = 4f, center = startNode)

            // Destination Station (Beijing)
            drawCircle(color = Color(0xFF1E3A8A), radius = 10f, center = endNode)
            drawCircle(color = Color.White, radius = 4f, center = endNode)

            // 4. Draw Current Truck GPS Node
            drawCircle(color = Color(0xFFF97316), radius = 14f, center = currentPos)
            drawCircle(color = Color.White, radius = 6f, center = currentPos)
        }

        // Floating overlays labels
        Text(
            text = "成发/沪派发拨中心",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp)
        )
        Text(
            text = "北京中心一号网点",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 12.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "GPS 116.40:39.90 • 实时计算中",
                color = Color.White,
                fontSize = 8.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }
    }
}

private fun getBezierCoordinate(start: Offset, control: Offset, end: Offset, t: Float): Offset {
    val x = (1 - t) * (1 - t) * start.x + 2 * (1 - t) * t * control.x + t * t * end.x
    val y = (1 - t) * (1 - t) * start.y + 2 * (1 - t) * t * control.y + t * t * end.y
    return Offset(x, y)
}

// My Orders History Screen
@Composable
fun OrdersScreen(viewModel: MainViewModel) {
    val shipments by viewModel.shipments.collectAsState()

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("我的快递运单", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (shipments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("暂无任何运单记录")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shipments) { s ->
                    RecentShipmentCard(shipment = s) {
                        viewModel.setTrackingNumber(s.trackingNumber)
                        viewModel.setUserScreen("tracking")
                    }
                }
            }
        }
    }
}

// Address Book Screen
@Composable
fun AddressBookScreen(viewModel: MainViewModel) {
    val addresses by viewModel.savedAddresses.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("常用地址簿", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Address")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (addresses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无保存的常用地址，点击右下角按钮添加。")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(addresses) { addr ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = addr.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(text = addr.phone, fontSize = 12.sp, color = Color.Gray)
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = addr.tag, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "${addr.area} ${addr.detail}", fontSize = 12.sp)
                                }
                                IconButton(onClick = { viewModel.deleteAddress(addr.id) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialog for adding address
        if (showAddDialog) {
            var inputName by remember { mutableStateOf("") }
            var inputPhone by remember { mutableStateOf("") }
            var inputArea by remember { mutableStateOf("北京市朝阳区") }
            var inputDetail by remember { mutableStateOf("") }
            var inputTag by remember { mutableStateOf("家") }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("新增常用地址") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = inputName, onValueChange = { inputName = it }, label = { Text("姓名") })
                        OutlinedTextField(value = inputPhone, onValueChange = { inputPhone = it }, label = { Text("电话") })
                        OutlinedTextField(value = inputArea, onValueChange = { inputArea = it }, label = { Text("省/市/区") })
                        OutlinedTextField(value = inputDetail, onValueChange = { inputDetail = it }, label = { Text("详细地址") })
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("家", "公司", "学校", "其他").forEach { tag ->
                                FilterChip(
                                    selected = inputTag == tag,
                                    onClick = { inputTag = tag },
                                    label = { Text(tag) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputName.isNotBlank() && inputPhone.isNotBlank()) {
                                viewModel.addAddress(
                                    SavedAddress(
                                        name = inputName,
                                        phone = inputPhone,
                                        area = inputArea,
                                        detail = inputDetail,
                                        tag = inputTag
                                    )
                                )
                                showAddDialog = false
                            }
                        }
                    ) {
                        Text("保存")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) { Text("取消") }
                }
            )
        }
    }
}

// Notification Center
@Composable
fun NotificationsScreen(viewModel: MainViewModel) {
    val list by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("消息通知中心", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                        Text("全部已读", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("暂无任何消息通知")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list) { notif ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.markNotificationRead(notif.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (notif.type) {
                                            "DELIVERY" -> Icons.Default.MarkunreadMailbox
                                            "TRANSIT" -> Icons.Default.LocalShipping
                                            else -> Icons.Default.Notifications
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(text = notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(
                                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(notif.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = notif.content, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// AI Customer Service Screen (Gemini integration!)
@Composable
fun ServiceScreen(viewModel: MainViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()

    var inputMessage by remember { mutableStateOf("") }
    val listState = rememberScrollState()

    LaunchedEffect(messages.size) {
        // Auto scroll to bottom on new message
        listState.animateScrollTo(listState.maxValue)
    }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Column {
                        Text("AI 智能客服小星", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("星递大模型大智慧引擎驱动", fontSize = 10.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setUserScreen("home") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Clear Chat", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Chat history window
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(listState)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                messages.forEach { msg ->
                    val isUser = msg.first == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 280.dp),
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isUser) 12.dp else 0.dp,
                                bottomEnd = if (isUser) 0.dp else 12.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.second,
                                    fontSize = 12.sp,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                if (isLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.widthIn(max = 280.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("小星正在思考中...", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Quick Question Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("我要寄快递怎么寄？", "运费是如何计算的？", "损坏或者弄丢了怎么赔？", "什么是微服务架构？").forEach { suggestion ->
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .clickable {
                                inputMessage = suggestion
                                viewModel.sendChatMessage(suggestion)
                                inputMessage = ""
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = suggestion, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Text Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("向小星咨询任何物流或平台问题...") },
                    modifier = Modifier.weight(1f).testTag("service_chat_input"),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                IconButton(
                    onClick = {
                        if (inputMessage.isNotBlank()) {
                            viewModel.sendChatMessage(inputMessage.trim())
                            inputMessage = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("service_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
