package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import java.util.*

@Composable
fun EnterpriseConsole(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.enterpriseScreen.collectAsState()

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Horizontal top navigation tabs for Admin Console
        ScrollableTabRow(
            selectedTabIndex = when (activeTab) {
                "analytics" -> 0
                "wms" -> 1
                "tms" -> 2
                "networks" -> 3
                else -> 0
            },
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Tab(selected = activeTab == "analytics", onClick = { viewModel.setEnterpriseScreen("analytics") }) {
                Text("数据大屏 KPI", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, color = Color.White)
            }
            Tab(selected = activeTab == "wms", onClick = { viewModel.setEnterpriseScreen("wms") }) {
                Text("WMS 智能仓储", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, color = Color.White)
            }
            Tab(selected = activeTab == "tms", onClick = { viewModel.setEnterpriseScreen("tms") }) {
                Text("TMS 运输调度", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, color = Color.White)
            }
            Tab(selected = activeTab == "networks", onClick = { viewModel.setEnterpriseScreen("networks") }) {
                Text("多网点监控", modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "EnterpriseTabTransition"
            ) { targetTab ->
                when (targetTab) {
                    "analytics" -> AnalyticsDashboard(viewModel)
                    "wms" -> WarehouseManagementScreen(viewModel)
                    "tms" -> TransportationSchedulerScreen(viewModel)
                    "networks" -> NetworkMonitoringScreen(viewModel)
                    else -> AnalyticsDashboard(viewModel)
                }
            }
        }
    }
}

// 1. Executive Analytics dashboard
@Composable
fun AnalyticsDashboard(viewModel: MainViewModel) {
    val shipments by viewModel.shipments.collectAsState()
    val completedCount = shipments.count { it.status == "已签收" }
    val totalRevenue = shipments.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "星递物流全国数据看板 (已连接 PostgreSQL PostGIS)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Box(
                modifier = Modifier
                    .background(Color(0xFF22C55E).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = "实时监控中", color = Color(0xFF22C55E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Analytical indicators grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnalyticsIndicatorCard(
                title = "日订单包裹量",
                value = "2,482 件",
                percentage = "+12.4%",
                isPositive = true,
                modifier = Modifier.weight(1f)
            )
            AnalyticsIndicatorCard(
                title = "省际特快妥投率",
                value = "99.82%",
                percentage = "+0.15%",
                isPositive = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnalyticsIndicatorCard(
                title = "当前账面总营收",
                value = String.format(Locale.getDefault(), "￥%.2f", totalRevenue),
                percentage = "+18.2%",
                isPositive = true,
                modifier = Modifier.weight(1f)
            )
            AnalyticsIndicatorCard(
                title = "客户五星满意度",
                value = "4.98 分",
                percentage = "领先同业",
                isPositive = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Simulated thermal chart of regions
        Text(text = "📈 各行政分区揽件热力指标分布", fontSize = 13.sp, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val regions = listOf("北京市朝阳区" to 0.85f, "上海市浦东新区" to 0.92f, "广东省深圳市" to 0.76f, "四川省成都市" to 0.61f, "湖北省武汉市" to 0.42f)
                regions.forEach { region ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = region.first, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${(region.second * 100).toInt()}% 运力占用", fontSize = 10.sp, color = Color.Gray)
                        }
                        LinearProgressIndicator(
                            progress = region.second,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (region.second > 0.8f) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsIndicatorCard(
    title: String,
    value: String,
    percentage: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = percentage,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) Color(0xFF22C55E) else Color(0xFFEF4444)
                )
                Text(text = "同比昨日", fontSize = 9.sp, color = Color.Gray)
            }
        }
    }
}

// 2. WMS Warehouse screen showing Shelf grids dynamically
@Composable
fun WarehouseManagementScreen(viewModel: MainViewModel) {
    // Generate shelf list from A-101 to D-404
    val shelfItems = remember {
        val list = mutableListOf<ShelfBin>()
        val letters = listOf("A", "B", "C", "D")
        for (row in letters) {
            for (col in 1..6) {
                val isOccupied = Random().nextBoolean()
                list.add(
                    ShelfBin(
                        id = "$row-$col",
                        rack = row,
                        isOccupied = isOccupied,
                        weightClass = if (isOccupied) listOf("轻型", "普通", "重货").random() else "空闲",
                        occupantPackage = if (isOccupied) "XE${(100000L..999999L).random()}" else null
                    )
                )
            }
        }
        list
    }

    var selectedBin by remember { mutableStateOf<ShelfBin?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(text = "上海一号智能转运立体库", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "RFID多频率扫码跟踪 | 自动出入库机器人正常", fontSize = 11.sp, color = Color.Gray)
            }
            Box(modifier = Modifier.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)).padding(6.dp)) {
                Text(text = "空置率: 35%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Rack bins grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(shelfItems) { bin ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (bin.isOccupied) {
                                when (bin.weightClass) {
                                    "重货" -> Color(0xFFDC2626).copy(alpha = 0.2f) // Red occupied heavy
                                    "普通" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                                }
                            } else {
                                Color(0xFFE2E8F0) // Gray empty bin
                            }
                        )
                        .border(
                            2.dp,
                            if (bin.isOccupied) {
                                when (bin.weightClass) {
                                    "重货" -> Color(0xFFDC2626)
                                    "普通" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.tertiary
                                }
                            } else {
                                Color.Transparent
                            },
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedBin = bin },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = bin.id, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        if (bin.isOccupied) {
                            Text(text = bin.weightClass, fontSize = 8.sp, color = Color.DarkGray)
                        } else {
                            Text(text = "空闲", fontSize = 8.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Drawer detailed card if rack shelf bin selected
        AnimatedVisibility(visible = selectedBin != null) {
            if (selectedBin != null) {
                val bin = selectedBin!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "库位详情: [ 货架排 ${bin.rack} - 位置 ${bin.id} ]", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { selectedBin = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                            }
                        }
                        if (bin.isOccupied) {
                            Text(text = "关联运单: ${bin.occupantPackage}", fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            Text(text = "货物重量属性: ${bin.weightClass}", fontSize = 12.sp)
                            Text(text = "RFID电子标签状态: 已激活 (134.56 MHz)", fontSize = 11.sp, color = Color(0xFF22C55E))
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { /* simulated dispatch robot */ }, modifier = Modifier.weight(1f).height(36.dp)) {
                                    Text("指派搬运机器人出库", fontSize = 11.sp)
                                }
                            }
                        } else {
                            Text(text = "当前库位空闲，适宜投放任何规格的轻型或普通快件包袋。", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

data class ShelfBin(
    val id: String,
    val rack: String,
    val isOccupied: Boolean,
    val weightClass: String,
    val occupantPackage: String?
)

// 3. TMS Vehicle schedulers
@Composable
fun TransportationSchedulerScreen(viewModel: MainViewModel) {
    val vehicles = remember {
        listOf(
            TmsVehicle("京A-F0291", "干线重卡", "上海分拨 -> 北京分拨", "运行中", 0.75f),
            TmsVehicle("沪B-U8122", "城际中卡", "上海网点 -> 上海库房", "装货中", 0.2f),
            TmsVehicle("川A-N0092", "同城轻卡", "成都分拨 -> 派送网点", "运行中", 0.9f),
            TmsVehicle("粤B-P0022", "干线卡车", "深圳分拨 -> 广州中心", "空闲", 0.0f)
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(text = "TMS 全国干线特快车队调度", fontSize = 14.sp, fontWeight = FontWeight.Bold)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(vehicles) { v ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.LocalAirport, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                                Column {
                                    Text(text = v.plate, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = v.type, fontSize = 11.sp, color = Color.Gray)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .background(
                                        when (v.status) {
                                            "运行中" -> Color(0xFF22C55E).copy(alpha = 0.15f)
                                            "装货中" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                            else -> Color.LightGray.copy(alpha = 0.3f)
                                        },
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = v.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (v.status) {
                                        "运行中" -> Color(0xFF22C55E)
                                        "装货中" -> MaterialTheme.colorScheme.tertiary
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }

                        Text(text = "运行航路: ${v.route}", fontSize = 12.sp, fontWeight = FontWeight.Medium)

                        // Progress bar along route
                        if (v.status == "运行中") {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = v.progress,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "起程", fontSize = 8.sp, color = Color.Gray)
                                    Text(text = "${(v.progress * 100).toInt()}% 已行驶", fontSize = 8.sp, color = Color.Gray)
                                    Text(text = "抵港", fontSize = 8.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class TmsVehicle(
    val plate: String,
    val type: String,
    val route: String,
    val status: String,
    val progress: Float
)

// 4. Network Grid branches list
@Composable
fun NetworkMonitoringScreen(viewModel: MainViewModel) {
    val branches = remember {
        listOf(
            BranchInfo("北京CBD特快旗舰营业部", "北京市朝阳区建国门外大街9号", "在线", 120),
            BranchInfo("上海张江微芯片高能库房", "上海市浦东新区金科路288号", "在线", 85),
            BranchInfo("成都春熙智能中转自提点", "四川省成都市锦江区大慈寺路15号", "在线", 42)
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(text = "全国物流物理网点空间栅栏监控", fontSize = 14.sp, fontWeight = FontWeight.Bold)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(branches) { b ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = b.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = b.address, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                            Text(text = "运行中自提箱格: ${b.cabinetsCount} / 200 个", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFF22C55E).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = b.status, color = Color(0xFF22C55E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

data class BranchInfo(
    val name: String,
    val address: String,
    val status: String,
    val cabinetsCount: Int
)
