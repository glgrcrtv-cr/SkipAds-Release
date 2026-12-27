package com.example.skipads

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.skipads.ui.SkipAdsTab
import com.example.skipads.ui.SkipAdsViewModel
import com.example.skipads.ui.screens.OverviewScreen
import com.example.skipads.ui.screens.RuleTableScreen
import com.example.skipads.ui.screens.SchemaReferenceScreen
import com.example.skipads.ui.screens.SimulatorScreen
import com.example.skipads.ui.theme.SkipAdsTheme
import com.example.skipads.ui.theme.Slate200
import com.example.skipads.ui.theme.Slate50
import com.example.skipads.ui.theme.Slate500
import com.example.skipads.ui.theme.Slate900
import com.example.skipads.ui.theme.Violet100
import com.example.skipads.ui.theme.Violet700

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.White.toArgb(),
                Color.White.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.White.toArgb(),
                Color.White.toArgb(),
            ),
        )
        setContent {
            SkipAdsTheme {
                SkipAdsApp()
            }
        }
    }
}

private data class NavItem(
    val tab: SkipAdsTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val SkipAdsNavItems = listOf(
    NavItem(SkipAdsTab.OVERVIEW, R.string.nav_overview, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavItem(SkipAdsTab.RULES, R.string.nav_rules, Icons.Filled.Rule, Icons.Outlined.Rule),
    NavItem(SkipAdsTab.SIMULATOR, R.string.nav_simulator, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
    NavItem(SkipAdsTab.SCHEMA, R.string.nav_schema, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkipAdsApp(viewModel: SkipAdsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val fileName = resolveDisplayName(context, uri)
            viewModel.importFromUri(uri, fileName)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportToUri(uri)
        }
    }

    val triggerImport = {
        openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }
    val triggerExport = {
        exportJsonLauncher.launch("app_rules.json")
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    BackHandler(enabled = state.activeTab != SkipAdsTab.OVERVIEW) {
        viewModel.selectTab(SkipAdsTab.OVERVIEW)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Slate50,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                androidx.compose.foundation.layout.Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Slate900,
                            )
                        },
                        actions = {
                            Button(
                                onClick = triggerImport,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Violet700,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("topbar_select_config_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (useRail) R.string.action_select_config
                                        else R.string.action_import_short,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                            titleContentColor = Slate900,
                        ),
                        windowInsets = WindowInsets.statusBars,
                    )
                    HorizontalDivider(color = Slate200)
                }
            },
            bottomBar = {
                if (!useRail) {
                    androidx.compose.foundation.layout.Column {
                        HorizontalDivider(color = Slate200)
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            SkipAdsNavItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Violet700,
                                        selectedTextColor = Slate900,
                                        indicatorColor = Violet100,
                                        unselectedIconColor = Slate500,
                                        unselectedTextColor = Slate500,
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(
                        if (useRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        else Modifier,
                    ),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.padding(top = 12.dp))
                        SkipAdsNavItems.forEach { item ->
                            val selected = state.activeTab == item.tab
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Violet700,
                                    selectedTextColor = Slate900,
                                    indicatorColor = Violet100,
                                    unselectedIconColor = Slate500,
                                    unselectedTextColor = Slate500,
                                ),
                                modifier = Modifier.testTag("nav_rail_${item.tab.name.lowercase()}"),
                            )
                        }
                    }
                    VerticalDivider(color = Slate200)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1120.dp)

                    when (state.activeTab) {
                        SkipAdsTab.OVERVIEW -> OverviewScreen(
                            state = state,
                            onToggleService = viewModel::toggleService,
                            onRawJsonChange = viewModel::updateRawJson,
                            onApplyRawJson = viewModel::applyRawJson,
                            onTriggerFilePicker = triggerImport,
                            onLoadBundledRules = viewModel::loadBundledRules,
                            onExportJson = triggerExport,
                            onClearRules = viewModel::clearRules,
                            modifier = contentModifier,
                        )

                        SkipAdsTab.RULES -> RuleTableScreen(
                            state = state,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onTypeFilterChange = viewModel::updateTypeFilter,
                            onSaveRule = viewModel::saveRuleEntry,
                            onDeletePackage = viewModel::deletePackage,
                            onLoadBundledRules = viewModel::loadBundledRules,
                            modifier = contentModifier,
                        )

                        SkipAdsTab.SIMULATOR -> SimulatorScreen(
                            state = state,
                            onToggleService = viewModel::toggleService,
                            onSelectScenario = viewModel::applyScenario,
                            onPackageChange = viewModel::updateSimPackage,
                            onClassChange = viewModel::updateSimClass,
                            onWindowIdChange = viewModel::updateSimWindowId,
                            onDelayMsChange = viewModel::updateSimDelayMs,
                            onNodeTextChange = viewModel::updateSimNodeText,
                            onToggleNodeClickable = viewModel::toggleSimNodeClickable,
                            onDispatchEvent = viewModel::dispatchWindowEvent,
                            onResetCache = viewModel::resetWindowCache,
                            onClearLogs = viewModel::clearSimLogs,
                            modifier = contentModifier,
                        )

                        SkipAdsTab.SCHEMA -> SchemaReferenceScreen(
                            onCopiedExample = {
                                viewModel.showMessage(context.getString(R.string.schema_copied))
                            },
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    val queried = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
    }.getOrNull()
    return queried?.takeIf { it.isNotBlank() } ?: (uri.lastPathSegment ?: "app_rules.json")
}
