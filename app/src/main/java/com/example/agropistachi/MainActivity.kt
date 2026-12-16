package com.example.agropistachi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import com.example.agropistachi.data.model.UserRole
import com.example.agropistachi.ui.screens.SettingsScreen
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily

import com.example.agropistachi.ui.AgroAlertaViewModel
import com.example.agropistachi.ui.components.ConnectionPill
import com.example.agropistachi.ui.screens.AlertsScreen
import com.example.agropistachi.ui.screens.DashboardScreen
import com.example.agropistachi.ui.screens.EventHistoryScreen
import com.example.agropistachi.ui.screens.LoginScreen
import com.example.agropistachi.ui.screens.ProfileScreen
import com.example.agropistachi.ui.screens.TelemetryDetailScreen
import com.example.agropistachi.ui.theme.AgropistachiTheme
import kotlinx.coroutines.CoroutineScope

class MainActivity : ComponentActivity() {

    private val viewModel: AgroAlertaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkNotificationPermission()
        setContent {
            AgropistachiTheme {
                val currentUser by viewModel.currentUser.collectAsState()
                if (currentUser == null) {
                    LoginScreen(viewModel = viewModel)
                } else {
                    MainApp(viewModel = viewModel)
                }
            }
        }
    }

    private fun checkNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: AgroAlertaViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val userRole by viewModel.currentUserRole.collectAsState()
    val isAsti = userRole == UserRole.ASTI_TEAM

    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    val selectedCuartelId by viewModel.selectedCuartelId.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val activeAlerts by viewModel.activeAlerts.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    LaunchedEffect(isAsti) {
        if (selectedTab >= 3) {
            selectedTab = 0
            pagerState.scrollToPage(0)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (selectedTab != page) {
                selectedTab = page
            }
        }
    }

    if (selectedCuartelId != null && !isAsti) {
        BackHandler {
            viewModel.selectCuartel(null)
        }
        TelemetryDetailScreen(
            cuartelId = selectedCuartelId!!,
            viewModel = viewModel,
            onBack = { viewModel.selectCuartel(null) }
        )
    } else {
        BackHandler(enabled = selectedTab > 0) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        }
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.pistachos),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color(0xFF0B1310).copy(alpha = 0.88f))
                    )
                    TopAppBar(
                        title = {
                            Text(
                                text = "AgroAlerta · Agrícola",
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        actions = {
                            ConnectionPill(
                                isOnline = isOnline,
                                isSyncing = isSyncing,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 12.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        if (isAsti) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = {
                                    selectedTab = 0
                                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                },
                                icon = { Icon(imageVector = Icons.Default.Tune, contentDescription = "Configuración") },
                                label = { Text("CONFIG") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = {
                                    selectedTab = 1
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                },
                                icon = { Icon(imageVector = Icons.Default.History, contentDescription = "Historial") },
                                label = { Text("HISTORIAL") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = {
                                    selectedTab = 2
                                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                },
                                icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Perfil") },
                                label = { Text("PERFIL") }
                            )
                        } else {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = {
                                    selectedTab = 0
                                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                                },
                                icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                label = { Text("DASHBOARD") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = {
                                    selectedTab = 1
                                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                                },
                                icon = {
                                    if (activeAlerts.isNotEmpty()) {
                                        BadgedBox(
                                            badge = { Badge { Text("${activeAlerts.size}") } }
                                        ) {
                                            Icon(imageVector = Icons.Default.Notifications, contentDescription = "Alertas")
                                        }
                                    } else {
                                        Icon(imageVector = Icons.Default.Notifications, contentDescription = "Alertas")
                                    }
                                },
                                label = { Text("ALERTAS") }
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = {
                                    selectedTab = 2
                                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                },
                                icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Perfil") },
                                label = { Text("PERFIL") }
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            HorizontalPager(
                state = pagerState,
                key = { page -> page },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { page ->
                if (isAsti) {
                    when (page) {
                        0 -> SettingsScreen(viewModel = viewModel)
                        1 -> EventHistoryScreen(viewModel = viewModel)
                        2 -> ProfileScreen(viewModel = viewModel)
                    }
                } else {
                    when (page) {
                        0 -> DashboardScreen(
                            viewModel = viewModel,
                            onSelectCuartel = { id -> viewModel.selectCuartel(id) }
                        )
                        1 -> AlertsScreen(viewModel = viewModel)
                        2 -> ProfileScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
