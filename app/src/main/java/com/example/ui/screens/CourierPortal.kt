@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourierTask
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierPortal(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val screen by viewModel.courierScreen.collectAsState()

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "CourierPortalNavigation"
        ) { targetScreen ->
            when (targetScreen) {
                "dashboard" -> CourierDashboard(viewModel)
                "tasks" -> CourierTasksList(viewModel)
                "scanner" -> CourierScannerScreen(viewModel)
                "signature" -> SignatureScreen(viewModel)
                "stats" -> CourierStatsScreen(viewModel)
                else -> CourierDashboard(viewModel)
            }
        }
    }
}

// 1. Courier Dashboard
@Composable
fun CourierDashboard(viewModel: MainViewModel) {
    val tasks by viewModel.courierTasks.collectAsState()
    val scrollState = rememberScrollState()

    val pendingCount = tasks.count { it.status == "PENDING" || it.status == "ONGOING" }
    val completedCount = tasks.count { it.status == "COMPLETED" }
    val todayIncome = completedCount * 4.80 // Average reward per task

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Profile Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "张", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(text = "张星 (工号: PX0982)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E)) // Green active dot
                        )
                        Text(text = "接单中 | 车辆：星递3号特快轻卡", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "网点: 朝阳CBD营业部",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Stats Summary Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "今日待办", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "$pendingCount 件",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "今日已办", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "$completedCount 件",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF22C55E)
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "今日预估收入", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = String.format(Locale.getDefault(), "￥%.1f", todayIncome),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // Major Courier Operations Grid
        Text(text = "快递揽派核心操作", fontSize = 14.sp, fontWeight = FontWeight.Bold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LogisticsHomeButton(
                title = "一键扫码收发",
                subtitle = "支持包裹/条码/批量扫描",
                icon = Icons.Default.QrCodeScanner,
                backgroundColor = MaterialTheme.colorScheme.primary,
                textColor = Color.White,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setCourierScreen("scanner")
            }

            LogisticsHomeButton(
                title = "今日任务清单",
                subtitle = "查看派件/取件时间窗",
                icon = Icons.Default.Assignment,
                backgroundColor = MaterialTheme.colorScheme.tertiary,
                textColor = Color.White,
                modifier = Modifier.weight(1f).testTag("courier_view_tasks")
            ) {
                viewModel.setCourierScreen("tasks")
            }
        }

        // Smaller Navigation Menus
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SecondaryMenuButton(
                title = "收入明细",
                icon = Icons.Default.Savings,
                modifier = Modifier.weight(1f)
            ) {
                viewModel.setCourierScreen("stats")
            }
            SecondaryMenuButton(
                title = "网点公告",
                icon = Icons.Default.Campaign,
                modifier = Modifier.weight(1f)
            ) {
                // Mock notification
            }
            SecondaryMenuButton(
                title = "地图调度",
                icon = Icons.Default.Map,
                modifier = Modifier.weight(1f)
            ) {
                // Map navigation
            }
        }

        // Active Load Orders List
        Text(text = "正在执行的揽派任务", fontSize = 14.sp, fontWeight = FontWeight.Bold)

        val activeTasks = tasks.filter { it.status == "PENDING" || it.status == "ONGOING" }
        if (activeTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "今日任务已全部完成！辛苦啦！", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            activeTasks.take(3).forEach { task ->
                CourierTaskRow(task = task, viewModel = viewModel)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// 2. Tasks list
@Composable
fun CourierTasksList(viewModel: MainViewModel) {
    val tasks by viewModel.courierTasks.collectAsState()
    var selectedTab by remember { mutableStateOf("ALL") } // ALL, PICKUP, DELIVERY

    val filteredTasks = remember(tasks, selectedTab) {
        when (selectedTab) {
            "PICKUP" -> tasks.filter { it.taskType == "PICKUP" }
            "DELIVERY" -> tasks.filter { it.taskType == "DELIVERY" }
            else -> tasks
        }
    }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("今日揽派任务清单", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setCourierScreen("dashboard") }) {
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
                .padding(horizontal = 16.dp)
        ) {
            // Task tabs selector
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "全部任务", "PICKUP" to "上门取件", "DELIVERY" to "到件派送").forEach { tab ->
                    Button(
                        onClick = { selectedTab = tab.first },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedTab == tab.first) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selectedTab == tab.first) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(text = tab.second, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("当前没有任何契合的任务条目。")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(filteredTasks) { task ->
                        CourierTaskRow(task = task, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun CourierTaskRow(task: CourierTask, viewModel: MainViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (task.taskType == "PICKUP") MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (task.taskType == "PICKUP") "上门揽件" else "快递派件",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (task.taskType == "PICKUP") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Text(
                        text = task.trackingNumber,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = when (task.status) {
                        "PENDING" -> "待执行"
                        "ONGOING" -> "执行中"
                        "COMPLETED" -> "已完成"
                        else -> "已失效"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (task.status) {
                        "COMPLETED" -> Color(0xFF22C55E)
                        "ONGOING" -> MaterialTheme.colorScheme.tertiary
                        else -> Color.Gray
                    }
                )
            }

            // Customer Contact Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "客户：${task.clientName} | ${task.clientPhone}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "地址：${task.address}", fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                }
                IconButton(onClick = { /* simulated call */ }) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Call Client", tint = MaterialTheme.colorScheme.primary)
                }
            }

            Divider(modifier = Modifier.padding(vertical = 2.dp))

            // Action buttons
            if (task.status == "PENDING" || task.status == "ONGOING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.status == "PENDING") {
                        Button(
                            onClick = { viewModel.updateCourierTaskStatus(task, "ONGOING") },
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("接单/开始配送", fontSize = 11.sp)
                        }
                    } else if (task.status == "ONGOING") {
                        if (task.taskType == "PICKUP") {
                            // Pickup doesn't need signature, just scanning/checking
                            Button(
                                onClick = { viewModel.updateCourierTaskStatus(task, "COMPLETED") },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                            ) {
                                Text("确认成功收件", fontSize = 11.sp)
                            }
                        } else {
                            // Delivery needs hand-drawn signature confirm!
                            Button(
                                onClick = {
                                    viewModel.setSelectedTaskForSignature(task)
                                    viewModel.setCourierScreen("signature")
                                },
                                modifier = Modifier.height(36.dp).testTag("sign_delivery_button"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Text("客户手写签字确认", fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "单票收入：+￥${String.format(Locale.getDefault(), "%.2f", task.reward)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "完成时间: " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.timestamp)),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// 3. Scanner Screen (High visual feedback, simulated viewfinders!)
@Composable
fun CourierScannerScreen(viewModel: MainViewModel) {
    val tasks by viewModel.courierTasks.collectAsState()
    var scanResult by remember { mutableStateOf<String?>(null) }

    val pendingTasks = remember(tasks) { tasks.filter { it.status == "PENDING" || it.status == "ONGOING" } }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("智能快递条码/面单扫描", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setCourierScreen("dashboard") }) {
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Scanner Viewfinder Drawing (Highly creative visual!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                // Drawing dynamic alignment laser lines with Canvas!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Drawing corner framing bounds
                    val length = 40f
                    val stroke = 8f
                    val margin = 60f

                    // Top Left Corner
                    drawLine(Color.White, Offset(margin, margin), Offset(margin + length, margin), stroke)
                    drawLine(Color.White, Offset(margin, margin), Offset(margin, margin + length), stroke)

                    // Top Right Corner
                    drawLine(Color.White, Offset(w - margin, margin), Offset(w - margin - length, margin), stroke)
                    drawLine(Color.White, Offset(w - margin, margin), Offset(w - margin, margin + length), stroke)

                    // Bottom Left Corner
                    drawLine(Color.White, Offset(margin, h - margin), Offset(margin + length, h - margin), stroke)
                    drawLine(Color.White, Offset(margin, h - margin), Offset(margin, h - margin - length), stroke)

                    // Bottom Right Corner
                    drawLine(Color.White, Offset(w - margin, h - margin), Offset(w - margin - length, h - margin), stroke)
                    drawLine(Color.White, Offset(w - margin, h - margin), Offset(w - margin, h - margin - length), stroke)

                    // Simulated horizontal scanning laser line (breathing/moving!)
                    val laserY = h / 2f
                    drawLine(
                        color = Color(0xFFEF4444), // Crimson laser
                        start = Offset(margin, laserY),
                        end = Offset(w - margin, laserY),
                        strokeWidth = 4f
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                    Text(text = "请对准运单电子条形码或面单二维码", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }

            // Quick Scan Options Picker: list remaining uncompleted tasks to scan
            Text(text = "🎯 模拟快递单据对焦：", fontSize = 13.sp, fontWeight = FontWeight.Bold)

            if (pendingTasks.isEmpty()) {
                Text(text = "当前没有待扫描的揽派单据", color = Color.Gray, fontSize = 12.sp)
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(pendingTasks) { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    scanResult = "扫描成功！运单号: ${task.trackingNumber}\n品类: 上门任务"
                                    viewModel.updateCourierTaskStatus(task, "COMPLETED")
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(text = "点击模拟对准: " + task.trackingNumber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = "客户: ${task.clientName} | 类型: ${task.taskType}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // Pop scanning dialog
            if (scanResult != null) {
                AlertDialog(
                    onDismissRequest = { scanResult = null },
                    title = { Text("条码自动识别成功") },
                    text = { Text(scanResult!!) },
                    confirmButton = {
                        Button(onClick = { scanResult = null }) { Text("确认已录入") }
                    }
                )
            }
        }
    }
}

// 4. Client Cursive Signature Screen (Highly custom drawings!)
@Composable
fun SignatureScreen(viewModel: MainViewModel) {
    val selectedTask by viewModel.selectedTaskForSignature.collectAsState()

    var drawnPaths = remember { mutableStateListOf<Path>() }
    var currentPath by remember { mutableStateOf<Path?>(null) }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("电子面单手写签名确认", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setCourierScreen("tasks") }) {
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
            if (selectedTask != null) {
                Text(
                    text = "运单号: ${selectedTask!!.trackingNumber} | 请收件人本人在白框中手写签字：",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // High precision Canvas Signature Pad
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val p = Path().apply { moveTo(offset.x, offset.y) }
                                currentPath = p
                                drawnPaths.add(p)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                currentPath?.lineTo(change.position.x, change.position.y)
                                // Force redraw by refreshing list
                                val last = drawnPaths.last()
                                drawnPaths.removeAt(drawnPaths.size - 1)
                                drawnPaths.add(last)
                            },
                            onDragEnd = {
                                currentPath = null
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (path in drawnPaths) {
                        drawPath(
                            path = path,
                            color = Color(0xFF0F172A), // Charcoal ink color
                            style = Stroke(width = 6f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                        )
                    }
                }

                if (drawnPaths.isEmpty()) {
                    Text(
                        text = "✍️ 触摸屏幕在此处画笔签名",
                        color = Color.LightGray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // Buttons controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { drawnPaths.clear() },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("清除重写")
                }

                Button(
                    onClick = {
                        if (selectedTask != null && drawnPaths.isNotEmpty()) {
                            viewModel.updateCourierTaskStatus(selectedTask!!, "COMPLETED")
                            viewModel.setSelectedTaskForSignature(null)
                            viewModel.setCourierScreen("dashboard")
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_signature_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    enabled = drawnPaths.isNotEmpty()
                ) {
                    Text("提交并确认签收", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 5. Courier stats screen
@Composable
fun CourierStatsScreen(viewModel: MainViewModel) {
    val tasks by viewModel.courierTasks.collectAsState()
    val completedTasks = remember(tasks) { tasks.filter { it.status == "COMPLETED" } }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("收发收入统计账单", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setCourierScreen("dashboard") }) {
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
            // General accounting
            val totalIncome = completedTasks.sumOf { it.reward }
            Text(text = "💰 财务结算汇总", fontSize = 14.sp, fontWeight = FontWeight.Bold)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "本月结算总额 (已办笔数: ${completedTasks.size})", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = String.format(Locale.getDefault(), "￥%.2f", totalIncome),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "揽件结算 (共 ${completedTasks.count { it.taskType == "PICKUP" }} 件)", fontSize = 12.sp)
                        Text(text = String.format(Locale.getDefault(), "￥%.2f", completedTasks.filter { it.taskType == "PICKUP" }.sumOf { it.reward }), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "派件结算 (共 ${completedTasks.count { it.taskType == "DELIVERY" }} 件)", fontSize = 12.sp)
                        Text(text = String.format(Locale.getDefault(), "￥%.2f", completedTasks.filter { it.taskType == "DELIVERY" }.sumOf { it.reward }), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Simulated bar chart
            Text(text = "📈 揽派小时能效柱状图", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Card(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val bars = listOf("08:00" to 0.4f, "10:00" to 0.8f, "12:00" to 0.5f, "14:00" to 0.3f, "16:00" to 0.9f, "18:00" to 0.2f)
                    bars.forEach { bar ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .fillMaxHeight(bar.second)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(text = bar.first, fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
