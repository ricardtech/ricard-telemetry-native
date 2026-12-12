package com.ricardtech.telemetry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ricardtech.telemetry.ui.components.AppSelectorBottomSheet
import com.ricardtech.telemetry.ui.components.UpdateAvailableDialog
import com.ricardtech.telemetry.ui.screens.*
import com.ricardtech.telemetry.ui.theme.RicardTelemetryTheme
import com.ricardtech.telemetry.viewmodel.TelemetryViewModel

enum class MainTab(val label: String) {
    OVERVIEW("Início"),
    ACTIVITY("Atividade"),
    ERRORS("Erros"),
    MORE("Mais")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: TelemetryViewModel = viewModel(
                factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
            )
            val state by vm.state.collectAsState()

            LaunchedEffect(Unit) {
                vm.checkForUpdates(manual = false)
            }

            RicardTelemetryTheme(darkTheme = state.darkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (!state.initialized) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (state.user == null) {
                        LoginScreen(
                            initialUrl = state.baseUrl,
                            isLoading = state.isLoading,
                            authError = state.authError,
                            onLogin = { email, pass, url -> vm.login(email, pass, url) }
                        )
                    } else {
                        TelemetryMainShell(vm = vm)
                    }

                    state.availableUpdate?.let { update ->
                        UpdateAvailableDialog(
                            updateInfo = update,
                            onDismiss = { vm.dismissUpdateDialog() }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TelemetryMainShell(vm: TelemetryViewModel) {
    val state by vm.state.collectAsState()
    var currentTab by remember { mutableStateOf(MainTab.OVERVIEW) }
    var moreSubScreen by remember { mutableStateOf(MoreSubScreen.MENU) }
    var showAppSelector by remember { mutableStateOf(false) }
    var pendingSubScreen by remember { mutableStateOf<MoreSubScreen?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Surface(
                        onClick = {
                            pendingSubScreen = null
                            showAppSelector = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Apps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.selectedApp?.name ?: "Todos os Aplicativos",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.UnfoldMore,
                                contentDescription = "Trocar aplicativo",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = { vm.refreshAll() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                MainTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        MainTab.OVERVIEW -> Icons.Default.Home
                        MainTab.ACTIVITY -> Icons.Default.Timeline
                        MainTab.ERRORS -> Icons.Default.Warning
                        MainTab.MORE -> Icons.Default.GridView
                    }
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = {
                            currentTab = tab
                            if (tab == MainTab.MORE) moreSubScreen = MoreSubScreen.MENU
                        },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (currentTab) {
                MainTab.OVERVIEW -> OverviewScreen(
                    state = state,
                    onSelectPeriod = { vm.setPeriod(it) },
                    onRefresh = { vm.refreshAll() },
                    onOpenAppAnalytics = { appId ->
                        vm.selectApp(appId)
                        currentTab = MainTab.MORE
                        moreSubScreen = MoreSubScreen.ANALYTICS
                    }
                )
                MainTab.ACTIVITY -> ActivityScreen(
                    state = state,
                    onLoadPage = { vm.loadActivityPage(it) },
                    onOpenTimeline = { vm.openSessionTimeline(it) },
                    onCloseTimeline = { vm.closeSessionTimeline() },
                    onOpenAppSelector = {
                        pendingSubScreen = null
                        showAppSelector = true
                    }
                )
                MainTab.ERRORS -> ErrorsScreen(
                    state = state,
                    onOpenError = { vm.openErrorDetail(it) },
                    onCloseError = { vm.closeErrorDetail() },
                    onOpenSessionTimeline = { sid ->
                        currentTab = MainTab.ACTIVITY
                        vm.openSessionTimeline(sid)
                    }
                )
                MainTab.MORE -> MoreHubScreen(
                    state = state,
                    subScreen = moreSubScreen,
                    onNavigateSub = { moreSubScreen = it },
                    onRequireAppForSection = { target ->
                        pendingSubScreen = target
                        showAppSelector = true
                    },
                    onOpenTimeline = { sid ->
                        currentTab = MainTab.ACTIVITY
                        vm.openSessionTimeline(sid)
                    },
                    onRenameApp = { id, newName -> vm.renameApp(id, newName) },
                    onDeleteApp = { id -> vm.deleteApp(id) },
                    onAddShare = { id, email -> vm.addShare(id, email) },
                    onRemoveShare = { id, email -> vm.removeShare(id, email) },
                    onSaveS3 = { id, cfg -> vm.saveS3Export(id, cfg) },
                    onSyncS3 = { id -> vm.syncS3Export(id) },
                    onCreateMonitor = { n, t, i -> vm.createMonitor(n, t, i) },
                    onDeleteMonitor = { id -> vm.deleteMonitor(id) },
                    onOpenMonitorHistory = { id -> vm.loadMonitorHistory(id) },
                    onSaveAlerts = { id, cfg -> vm.saveAppAlertsConfig(id, cfg) },
                    onTestTelegram = { id -> vm.testTelegramAlert(id) },
                    onTestWhatsgo = { id -> vm.testWhatsgoAlert(id) },
                    onSelectPeriod = { vm.setPeriod(it) },
                    onCheckUpdates = { vm.checkForUpdates(manual = true) },
                    onToggleTheme = { vm.toggleDarkMode() },
                    onLogout = { vm.logout() }
                )
            }
        }
    }

    if (showAppSelector) {
        AppSelectorBottomSheet(
            apps = state.apps,
            selectedAppId = state.selectedAppId,
            allowAllApps = pendingSubScreen == null,
            title = if (pendingSubScreen != null) "Escolha o aplicativo para abrir" else "Selecionar aplicativo",
            onSelectApp = { appId ->
                vm.selectApp(appId)
                val target = pendingSubScreen
                if (target != null && appId.isNotBlank()) {
                    currentTab = MainTab.MORE
                    moreSubScreen = target
                }
                pendingSubScreen = null
            },
            onCreateApp = { name, cat -> vm.createApp(name, cat) },
            onDismiss = {
                showAppSelector = false
                pendingSubScreen = null
            }
        )
    }
}
