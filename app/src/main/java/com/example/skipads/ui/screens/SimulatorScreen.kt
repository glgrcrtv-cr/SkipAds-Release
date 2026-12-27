package com.example.skipads.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skipads.R
import com.example.skipads.core.AccessibilityNode
import com.example.skipads.core.ActionOutcome
import com.example.skipads.core.MatchedActionType
import com.example.skipads.core.Presets
import com.example.skipads.core.ServiceLogEntry
import com.example.skipads.core.ServiceLogLevel
import com.example.skipads.core.SimulationScenario
import com.example.skipads.ui.SkipAdsUiState
import com.example.skipads.ui.components.SkipAdsCard
import com.example.skipads.ui.theme.Amber200
import com.example.skipads.ui.theme.Amber300
import com.example.skipads.ui.theme.Amber50
import com.example.skipads.ui.theme.Amber800
import com.example.skipads.ui.theme.JetBrainsMono
import com.example.skipads.ui.theme.Slate100
import com.example.skipads.ui.theme.Slate200
import com.example.skipads.ui.theme.Slate300
import com.example.skipads.ui.theme.Slate400
import com.example.skipads.ui.theme.Slate50
import com.example.skipads.ui.theme.Slate500
import com.example.skipads.ui.theme.Slate600
import com.example.skipads.ui.theme.Slate700
import com.example.skipads.ui.theme.Slate800
import com.example.skipads.ui.theme.Slate900
import com.example.skipads.ui.theme.Slate950
import com.example.skipads.ui.theme.Teal200
import com.example.skipads.ui.theme.Teal300
import com.example.skipads.ui.theme.Teal50
import com.example.skipads.ui.theme.Teal800
import com.example.skipads.ui.theme.Violet300
import com.example.skipads.ui.theme.Violet600
import com.example.skipads.ui.theme.Violet700
import java.util.Locale

@Composable
fun SimulatorScreen(
    state: SkipAdsUiState,
    onToggleService: () -> Unit,
    onSelectScenario: (SimulationScenario) -> Unit,
    onPackageChange: (String) -> Unit,
    onClassChange: (String) -> Unit,
    onWindowIdChange: (String) -> Unit,
    onDelayMsChange: (String) -> Unit,
    onNodeTextChange: (Int, String) -> Unit,
    onToggleNodeClickable: (Int) -> Unit,
    onDispatchEvent: () -> Unit,
    onResetCache: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SimulatorControlsCard(
            state = state,
            onToggleService = onToggleService,
            onSelectScenario = onSelectScenario,
            onPackageChange = onPackageChange,
            onClassChange = onClassChange,
            onWindowIdChange = onWindowIdChange,
            onDelayMsChange = onDelayMsChange,
            onDispatchEvent = onDispatchEvent,
            onResetCache = onResetCache,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 820.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    SimulatedPhoneWindowCard(
                        state = state,
                        modifier = Modifier.weight(5f),
                    )
                    NodesAndLogsCard(
                        state = state,
                        onNodeTextChange = onNodeTextChange,
                        onToggleNodeClickable = onToggleNodeClickable,
                        onClearLogs = onClearLogs,
                        modifier = Modifier.weight(7f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SimulatedPhoneWindowCard(
                        state = state,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    NodesAndLogsCard(
                        state = state,
                        onNodeTextChange = onNodeTextChange,
                        onToggleNodeClickable = onToggleNodeClickable,
                        onClearLogs = onClearLogs,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SimulatorControlsCard(
    state: SkipAdsUiState,
    onToggleService: () -> Unit,
    onSelectScenario: (SimulationScenario) -> Unit,
    onPackageChange: (String) -> Unit,
    onClassChange: (String) -> Unit,
    onWindowIdChange: (String) -> Unit,
    onDelayMsChange: (String) -> Unit,
    onDispatchEvent: () -> Unit,
    onResetCache: () -> Unit,
) {
    SkipAdsCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(20.dp),
    ) {
        Text(
            text = stringResource(R.string.sim_title),
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.sim_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
        )
        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!state.serviceEnabled) {
                OutlinedButton(
                    onClick = onToggleService,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Amber200),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Amber50,
                        contentColor = Amber800,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sim_authorize_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_authorize_to_test),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            OutlinedButton(
                onClick = onResetCache,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Slate200),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sim_reset_cache_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_reset_cache),
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Button(
                onClick = onDispatchEvent,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Violet700,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sim_dispatch_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_dispatch_event),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scenario chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Presets.SAMPLE_SCENARIOS.forEach { scenario ->
                val active = state.selectedScenarioId == scenario.id
                FilterChip(
                    selected = active,
                    onClick = { onSelectScenario(scenario) },
                    label = {
                        Text(
                            text = scenario.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Slate900,
                        selectedLabelColor = Color.White,
                        containerColor = Slate50,
                        labelColor = Slate700,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = active,
                        borderColor = Slate200,
                        selectedBorderColor = Slate900,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("sim_scenario_${scenario.id}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Slate100)
        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SimMonoField(
                label = stringResource(R.string.sim_label_package),
                value = state.simPackageName,
                onValueChange = onPackageChange,
                testTag = "sim_package_input",
                modifier = Modifier.fillMaxWidth(),
            )
            SimMonoField(
                label = stringResource(R.string.sim_label_class),
                value = state.simClassName,
                onValueChange = onClassChange,
                testTag = "sim_class_input",
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SimMonoField(
                    label = stringResource(R.string.sim_label_window_id),
                    value = state.simWindowId.toString(),
                    onValueChange = onWindowIdChange,
                    keyboardType = KeyboardType.Number,
                    testTag = "sim_window_id_input",
                    modifier = Modifier.weight(1f),
                )
                SimMonoField(
                    label = stringResource(R.string.sim_label_delay_ms),
                    value = state.simDelayMs.toString(),
                    onValueChange = onDelayMsChange,
                    keyboardType = KeyboardType.Number,
                    testTag = "sim_delay_input",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SimMonoField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate600,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = Slate900,
            ),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Slate50,
                unfocusedContainerColor = Slate50,
                focusedBorderColor = Violet600,
                unfocusedBorderColor = Slate200,
                cursorColor = Violet700,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        )
    }
}

@Composable
private fun SimulatedPhoneWindowCard(
    state: SkipAdsUiState,
    modifier: Modifier = Modifier,
) {
    val matchedRule = state.matchedSimRule
    SkipAdsCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sim_window_title),
                style = MaterialTheme.typography.titleSmall,
                color = Slate900,
            )
            Text(
                text = if (matchedRule != null) "Regla: ${matchedRule.type}" else stringResource(R.string.sim_no_matching_rule),
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = Slate500,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .heightIn(min = 340.dp),
                shape = RoundedCornerShape(18.dp),
                color = Slate900,
                border = BorderStroke(1.dp, Slate300),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = state.simPackageName,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = Slate300,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "win#${state.simWindowId}",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            color = Slate300,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.simAdDismissed && state.simLastOutcome != null) {
                        DismissedOutcomeView(outcome = state.simLastOutcome)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Slate800,
                            border = BorderStroke(1.dp, Slate700),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                state.simRenderedNodes.forEach { node ->
                                    val isActionTarget =
                                        node.text.contains("跳过") ||
                                            node.text.contains("更新") ||
                                            node.text.contains("广告")

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isActionTarget) Slate950 else Slate700.copy(alpha = 0.65f),
                                        border = if (isActionTarget) BorderStroke(1.dp, Slate500) else null,
                                        modifier = Modifier.then(
                                            if (isActionTarget) {
                                                Modifier.align(Alignment.End)
                                            } else {
                                                Modifier.fillMaxWidth()
                                            },
                                        ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = if (isActionTarget) 8.dp else 24.dp,
                                            ),
                                            horizontalAlignment = if (isActionTarget) Alignment.End else Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = node.text,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (isActionTarget) FontWeight.Medium else FontWeight.Normal,
                                                ),
                                                color = if (isActionTarget) Color.White else Slate200,
                                                textAlign = if (isActionTarget) TextAlign.End else TextAlign.Center,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${if (node.clickable) "pulsable" else "no pulsable"} · [${node.bounds.left},${node.bounds.top},${node.bounds.right},${node.bounds.bottom}]",
                                                fontFamily = JetBrainsMono,
                                                fontSize = 10.sp,
                                                color = Slate400,
                                                textAlign = if (isActionTarget) TextAlign.End else TextAlign.Center,
                                            )
                                        }
                                    }
                                }

                                if (state.simRunning) {
                                    Text(
                                        text = stringResource(R.string.sim_polling),
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        color = Amber300,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.simClassName,
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = Slate400,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DismissedOutcomeView(outcome: ActionOutcome) {
    val titleRes = when (outcome.action) {
        MatchedActionType.BACK -> R.string.sim_dismissed_back
        MatchedActionType.GESTURE_TAP -> R.string.sim_dismissed_gesture
        else -> R.string.sim_dismissed_click
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .padding(horizontal = 12.dp)
            .testTag("sim_dismissed_outcome"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            color = Teal300,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Coincidió con \"${outcome.keyword.orEmpty()}\" en el intento ${outcome.attempt}",
            style = MaterialTheme.typography.bodySmall,
            color = Slate300,
            textAlign = TextAlign.Center,
        )
        outcome.tapPoint?.let { tap ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = String.format(Locale.US, "Coordenadas del toque: (%.0f, %.0f)", tap.x, tap.y),
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = Slate300,
            )
        }
    }
}

@Composable
private fun NodesAndLogsCard(
    state: SkipAdsUiState,
    onNodeTextChange: (Int, String) -> Unit,
    onToggleNodeClickable: (Int) -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SkipAdsCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
    ) {
        Text(
            text = stringResource(R.string.sim_nodes_title),
            style = MaterialTheme.typography.titleSmall,
            color = Slate900,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.simNodes.forEachIndexed { idx, node ->
                NodeEditorRow(
                    node = node,
                    onTextChange = { onNodeTextChange(idx, it) },
                    onToggleClickable = { onToggleNodeClickable(idx) },
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sim_trace_title),
                style = MaterialTheme.typography.titleSmall,
                color = Slate900,
            )
            TextButton(
                onClick = onClearLogs,
                enabled = state.simLogs.isNotEmpty(),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Slate600,
                    disabledContentColor = Slate400,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sim_clear_logs_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.action_clear_log),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 280.dp),
            shape = RoundedCornerShape(10.dp),
            color = Slate950,
        ) {
            if (state.simLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sim_trace_empty),
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        color = Slate500,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.simLogs.forEach { entry ->
                        LogLine(entry = entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun NodeEditorRow(
    node: AccessibilityNode,
    onTextChange: (String) -> Unit,
    onToggleClickable: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Slate50,
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = node.id,
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = Slate600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onToggleClickable,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (node.clickable) Teal200 else Slate200),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (node.clickable) Teal50 else Color.White,
                        contentColor = if (node.clickable) Teal800 else Slate600,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sim_node_toggle_${node.id}"),
                ) {
                    Text(
                        text = if (node.clickable) "clickable: true" else "clickable: false",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                    )
                }
            }

            OutlinedTextField(
                value = node.text,
                onValueChange = onTextChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 13.sp, color = Slate900),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Violet600,
                    unfocusedBorderColor = Slate200,
                    cursorColor = Violet700,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sim_node_text_${node.id}"),
            )
        }
    }
}

@Composable
private fun LogLine(entry: ServiceLogEntry) {
    val msgColor = when (entry.level) {
        ServiceLogLevel.ACTION -> Teal300
        ServiceLogLevel.WARN -> Amber300
        ServiceLogLevel.INFO -> Violet300
        ServiceLogLevel.DEBUG -> Slate300
    }
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = Slate500)) {
                append(entry.timestamp)
                append("  ")
            }
            withStyle(SpanStyle(color = msgColor)) {
                append(entry.message)
            }
        },
        fontFamily = JetBrainsMono,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    )
}
