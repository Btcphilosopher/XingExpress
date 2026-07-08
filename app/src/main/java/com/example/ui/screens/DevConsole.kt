package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import java.util.*

@Composable
fun DevConsole(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val activeDevTab by viewModel.devScreen.collectAsState()

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0F172A))) { // Tech Navy Dark Background
        // Dev Console Tab Selectors
        ScrollableTabRow(
            selectedTabIndex = when (activeDevTab) {
                "spring_boot" -> 0
                "postgres" -> 1
                "rabbitmq" -> 2
                "elasticsearch" -> 3
                "k8s" -> 4
                else -> 0
            },
            edgePadding = 16.dp,
            containerColor = Color(0xFF1E293B),
            contentColor = Color(0xFF38BDF8) // Light blue sci-fi tone
        ) {
            Tab(selected = activeDevTab == "spring_boot", onClick = { viewModel.setDevScreen("spring_boot") }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("Spring Boot", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeDevTab == "postgres", onClick = { viewModel.setDevScreen("postgres") }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Storage, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("PostgreSQL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeDevTab == "rabbitmq", onClick = { viewModel.setDevScreen("rabbitmq") }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.SyncAlt, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("RabbitMQ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeDevTab == "elasticsearch", onClick = { viewModel.setDevScreen("elasticsearch") }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("Elasticsearch", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeDevTab == "k8s", onClick = { viewModel.setDevScreen("k8s") }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.CloudQueue, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Text("K8s/Docker", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(modifier = Modifier.weight(1f).padding(16.dp)) {
            AnimatedContent(
                targetState = activeDevTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "DevTabTransition"
            ) { targetDevTab ->
                when (targetDevTab) {
                    "spring_boot" -> SpringBootConsole(viewModel)
                    "postgres" -> PostgresConsole(viewModel)
                    "rabbitmq" -> RabbitMqConsole(viewModel)
                    "elasticsearch" -> ElasticSearchConsole(viewModel)
                    "k8s" -> K8sConsole()
                    else -> SpringBootConsole(viewModel)
                }
            }
        }
    }
}

// 1. Spring Boot Controller endpoint trigger
@Composable
fun SpringBootConsole(viewModel: MainViewModel) {
    var selectedMethod by remember { mutableStateOf("POST") } // POST, GET, GET_BY_TRACKING
    var selectedUrl by remember { mutableStateOf("/api/v1/shipments") }

    val responseBody by viewModel.apiResponseJson.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Spring Boot Microservice REST API Sandbox",
            color = Color(0xFF38BDF8),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        // API Endpoint selectors
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select REST Target Endpoint:", color = Color.LightGray, fontSize = 12.sp)

                // Row 1
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            selectedMethod = "POST"
                            selectedUrl = "/api/v1/shipments"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedMethod == "POST") Color(0xFFF97316) else Color(0xFF334155)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("POST /shipments", fontSize = 10.sp, color = Color.White)
                    }
                    Button(
                        onClick = {
                            selectedMethod = "GET"
                            selectedUrl = "/api/v1/shipments"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedMethod == "GET" && selectedUrl == "/api/v1/shipments") Color(0xFF3B82F6) else Color(0xFF334155)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GET /shipments", fontSize = 10.sp, color = Color.White)
                    }
                }

                // Row 2
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            selectedMethod = "GET"
                            selectedUrl = "/api/v1/tracking/XE8801923485CN"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedUrl.startsWith("/api/v1/tracking/")) Color(0xFF3B82F6) else Color(0xFF334155)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GET /tracking/{id}", fontSize = 10.sp, color = Color.White)
                    }
                    Button(
                        onClick = {
                            selectedMethod = "GET"
                            selectedUrl = "/actuator/health"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedUrl.contains("health")) Color(0xFF22C55E) else Color(0xFF334155)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GET /actuator/health", fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }

        // Action invoke
        Button(
            onClick = { viewModel.executeSpringBootApiCall(selectedUrl, selectedMethod) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Text("Invoke API REST Call", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        // Request URL printout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(8.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedMethod,
                color = when (selectedMethod) {
                    "POST" -> Color(0xFFF97316)
                    else -> Color(0xFF3B82F6)
                },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                text = "https://api.xingexpress.com$selectedUrl",
                color = Color.Green,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }

        // HTTP response body logger
        Text(text = "Response Payload (Spring Boot format):", color = Color.LightGray, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 240.dp)
                .background(Color.Black, RoundedCornerShape(8.dp))
                .border(1.dp, Color.DarkGray, RoundedCornerShape(8.dp))
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text(
                text = responseBody.ifBlank { "Click 'Invoke API REST Call' above to execute API and see live Tomcat response payload." },
                color = if (responseBody.isBlank()) Color.Gray else Color.Green,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

// 2. PostgreSQL + PostGIS SQL Query executor
@Composable
fun PostgresConsole(viewModel: MainViewModel) {
    var sqlInput by remember { mutableStateOf("SELECT * FROM shipments;") }
    val queryResult by viewModel.postgresQueryResult.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "PostgreSQL + PostGIS Live Database Sandbox",
            color = Color(0xFF38BDF8),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Text("Select a PostgreSQL query template or write custom SQL below:", color = Color.LightGray, fontSize = 11.sp)

        // Selectable queries templates
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val templates = listOf(
                "SELECT * FROM shipments;" to "查询运单表",
                "SELECT * FROM saved_addresses;" to "查询地址表",
                "SELECT * FROM courier_tasks;" to "查询揽派任务",
                "SELECT sum(price) FROM shipments;" to "聚合财务价格",
                "SELECT grid_branch_name, ST_Distance(geom, ST_MakePoint(116.45, 39.91)) FROM postgis_grid;" to "PostGIS 空间寻路距离分析"
            )
            templates.forEach { temp ->
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp))
                        .clickable { sqlInput = temp.first }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = temp.second, color = Color.White, fontSize = 10.sp)
                }
            }
        }

        // Custom SQL input
        OutlinedTextField(
            value = sqlInput,
            onValueChange = { sqlInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.Green),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Black,
                unfocusedContainerColor = Color.Black,
                focusedBorderColor = Color(0xFF38BDF8),
                unfocusedBorderColor = Color.DarkGray
            )
        )

        Button(
            onClick = { viewModel.executeSqlSandbox(sqlInput) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
        ) {
            Text("Execute Query", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        // Render response database table (Very high fidelity!)
        if (queryResult == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Execute PostgreSQL query to view tabular grids output.", color = Color.Gray, fontSize = 11.sp)
            }
        } else {
            val res = queryResult!!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color.Black, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "STATUS: ${res.statusMessage}",
                    color = Color.Yellow,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Scrollable table rendering
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                        .verticalScroll(rememberScrollState())
                ) {
                    Column {
                        // Header Row
                        Row {
                            res.columns.forEach { col ->
                                Text(
                                    text = col.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF38BDF8),
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .width(100.dp)
                                        .border(0.5.dp, Color.DarkGray)
                                        .padding(4.dp)
                                )
                            }
                        }
                        // Rows
                        res.rows.forEach { row ->
                            Row {
                                row.forEach { cell ->
                                    Text(
                                        text = cell,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .width(100.dp)
                                            .border(0.5.dp, Color.DarkGray)
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. RabbitMQ Message monitor loop
@Composable
fun RabbitMqConsole(viewModel: MainViewModel) {
    var routeInput by remember { mutableStateOf("parcel.status.updated") }
    var payloadInput by remember { mutableStateOf("{\"trackingNumber\":\"XE8801923485CN\",\"status\":\"ARRIVED_NET\"}") }

    val logs by viewModel.rabbitmqLogs.collectAsState()
    val scrollState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        scrollState.animateScrollToItem(logs.size - 1)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "RabbitMQ Message Broker Monitor Console",
            color = Color(0xFF38BDF8),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Manual Message Publisher:", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = routeInput,
                    onValueChange = { routeInput = it },
                    label = { Text("Routing Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = payloadInput,
                    onValueChange = { payloadInput = it },
                    label = { Text("Payload Msg") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Button(
                    onClick = { viewModel.publishRabbitMQMessage(routeInput, payloadInput) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316))
                ) {
                    Text("Publish to Exchange 'logistics.topic'", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("AMQP Message broker output stream:", color = Color.LightGray, fontSize = 11.sp)

        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(logs) { log ->
                Text(
                    text = log,
                    color = if (log.contains("Exchange") || log.contains("PUBLISHER")) Color(0xFFFB923C)
                    else if (log.contains("System") || log.contains("ONLINE")) Color(0xFF38BDF8)
                    else Color.Green,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
        }
    }
}

// 4. Elasticsearch Console
@Composable
fun ElasticSearchConsole(viewModel: MainViewModel) {
    var searchInput by remember { mutableStateOf("") }
    val results by viewModel.elasticsearchResults.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Elasticsearch Cluster Search Node Sandbox",
            color = Color(0xFF38BDF8),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("全文搜索寄件人/收件人/地址/类别...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.Black,
                    unfocusedContainerColor = Color.Black
                )
            )

            Button(
                onClick = { viewModel.executeElasticSearch(searchInput) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
            ) {
                Text("Search", color = Color.Black)
            }
        }

        Text("Cluster Node 'es-cluster-01' Results stream:", color = Color.LightGray, fontSize = 11.sp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (results.isEmpty()) {
                item {
                    Text(
                        text = "Enter query (e.g. '王小明', '食品', '建国路') to perform Lucene full-text analyzer queries matching index.",
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            } else {
                items(results) { line ->
                    Text(
                        text = line,
                        color = if (line.contains("Metrics")) Color(0xFF38BDF8) else Color.Green,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// 5. K8s & Docker deploy configurations
@Composable
fun K8sConsole() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Docker & Kubernetes (K8s) Production YAMLs",
            color = Color(0xFF38BDF8),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        Text(
            text = "Docker configuration and Spring Boot deployment files for cloud clusters.",
            color = Color.LightGray,
            fontSize = 11.sp
        )

        Text("1. Dockerfile (Spring Boot Target)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        CodeBox(
            code = """
            # Dockerfile
            FROM openjdk:17-jdk-slim
            VOLUME /tmp
            COPY target/xingexpress-logistics-backend.jar app.jar
            ENV SPRING_PROFILES_ACTIVE=prod
            ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]
            EXPOSE 8080
            """.trimIndent()
        )

        Text("2. kubernetes-deployment.yaml", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        CodeBox(
            code = """
            apiVersion: apps/v1
            kind: Deployment
            metadata:
              name: xingexpress-backend
              namespace: logistics-prod
              labels:
                app: xingexpress-backend
            spec:
              replicas: 3
              selector:
                matchLabels:
                  app: xingexpress-backend
              template:
                metadata:
                  labels:
                    app: xingexpress-backend
                spec:
                  containers:
                  - name: xingexpress-backend
                    image: xingexpress/backend:v1.0.0
                    ports:
                    - containerPort: 8080
                    env:
                    - name: SPRING_DATASOURCE_URL
                      value: "jdbc:postgresql://postgres-postgis:5432/xingexpress"
                    - name: SPRING_RABBITMQ_HOST
                      value: "rabbitmq-service"
                    - name: SPRING_ELASTICSEARCH_URIS
                      value: "http://elasticsearch:9200"
                    resources:
                      limits:
                        cpu: "2"
                        memory: 2Gi
                      requests:
                        cpu: "500m"
                        memory: 512Mi
            """.trimIndent()
        )
    }
}

@Composable
fun CodeBox(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black, RoundedCornerShape(8.dp))
            .border(1.dp, Color.DarkGray, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = code,
            color = Color.Green,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }
}
