package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentPortal by viewModel.currentPortal.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("main_scaffold"),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("main_navigation_bar"),
                            containerColor = if (currentPortal == "dev_console") Color(0xFF1E293B) else MaterialTheme.colorScheme.surface,
                            contentColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary
                        ) {
                            NavigationBarItem(
                                selected = currentPortal == "user",
                                onClick = { viewModel.setPortal("user") },
                                icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "用户端") },
                                label = { Text("用户端", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_user_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = Color.Gray,
                                    selectedTextColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = Color.Gray,
                                    indicatorColor = if (currentPortal == "dev_console") Color(0xFF334155) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )

                            NavigationBarItem(
                                selected = currentPortal == "courier",
                                onClick = { viewModel.setPortal("courier") },
                                icon = { Icon(imageVector = Icons.Default.LocalShipping, contentDescription = "快递员") },
                                label = { Text("快递员", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_courier_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = Color.Gray,
                                    selectedTextColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = Color.Gray,
                                    indicatorColor = if (currentPortal == "dev_console") Color(0xFF334155) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )

                            NavigationBarItem(
                                selected = currentPortal == "enterprise",
                                onClick = { viewModel.setPortal("enterprise") },
                                icon = { Icon(imageVector = Icons.Default.Business, contentDescription = "企业后台") },
                                label = { Text("企业后台", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_enterprise_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = Color.Gray,
                                    selectedTextColor = if (currentPortal == "dev_console") Color(0xFF38BDF8) else MaterialTheme.colorScheme.primary,
                                    unselectedTextColor = Color.Gray,
                                    indicatorColor = if (currentPortal == "dev_console") Color(0xFF334155) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )

                            NavigationBarItem(
                                selected = currentPortal == "dev_console",
                                onClick = { viewModel.setPortal("dev_console") },
                                icon = { Icon(imageVector = Icons.Default.Terminal, contentDescription = "开发者后台") },
                                label = { Text("微服务沙盒", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_dev_tab"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF38BDF8),
                                    unselectedIconColor = Color.Gray,
                                    selectedTextColor = Color(0xFF38BDF8),
                                    unselectedTextColor = Color.Gray,
                                    indicatorColor = Color(0xFF334155)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentPortal,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "PortalTransition"
                        ) { targetPortal ->
                            when (targetPortal) {
                                "user" -> UserPortal(viewModel)
                                "courier" -> CourierPortal(viewModel)
                                "enterprise" -> EnterpriseConsole(viewModel)
                                "dev_console" -> DevConsole(viewModel)
                                else -> UserPortal(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
