package com.example.skipads.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skipads.R
import com.example.skipads.ui.SkipAdsUiState
import com.example.skipads.ui.components.SkipAdsCard
import com.example.skipads.ui.components.StatusBadge
import com.example.skipads.ui.theme.JetBrainsMono
import com.example.skipads.ui.theme.Red200
import com.example.skipads.ui.theme.Red50
import com.example.skipads.ui.theme.Red700
import com.example.skipads.ui.theme.Red800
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
import com.example.skipads.ui.theme.Teal200
import com.example.skipads.ui.theme.Teal50
import com.example.skipads.ui.theme.Teal700
import com.example.skipads.ui.theme.Teal800
import com.example.skipads.ui.theme.Violet600
import com.example.skipads.ui.theme.Violet700

@Composable
fun OverviewScreen(
    state: SkipAdsUiState,
    onToggleService: () -> Unit,
    onRawJsonChange: (String) -> Unit,
    onApplyRawJson: () -> Unit,
    onTriggerFilePicker: () -> Unit,
    onLoadBundledRules: () -> Unit,
    onExportJson: () -> Unit,
    onClearRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 760.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    HeroControlCard(
                        serviceEnabled = state.serviceEnabled,
                        onTriggerFilePicker = onTriggerFilePicker,
                        onToggleService = onToggleService,
                        onLoadBundledRules = onLoadBundledRules,
                        modifier = Modifier.weight(7f),
                    )
                    ServiceStateCard(
                        state = state,
                        modifier = Modifier.weight(5f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    HeroControlCard(
                        serviceEnabled = state.serviceEnabled,
                        onTriggerFilePicker = onTriggerFilePicker,
                        onToggleService = onToggleService,
                        onLoadBundledRules = onLoadBundledRules,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ServiceStateCard(
                        state = state,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        AnimatedVisibility(visible = state.configError != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("overview_error_banner"),
                shape = RoundedCornerShape(12.dp),
                color = Red50,
                border = BorderStroke(1.dp, Red200),
            ) {
                Text(
                    text = state.configError.orEmpty(),
                    color = Red800,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }

        JsonConfigEditorCard(
            rawJson = state.rawJson,
            onRawJsonChange = onRawJsonChange,
            onApplyRawJson = onApplyRawJson,
            onExportJson = onExportJson,
            onClearRules = onClearRules,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroControlCard(
    serviceEnabled: Boolean,
    onTriggerFilePicker: () -> Unit,
    onToggleService: () -> Unit,
    onLoadBundledRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SkipAdsCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
    ) {
        Text(
            text = stringResource(R.string.overview_eyebrow),
            style = MaterialTheme.typography.labelMedium,
            color = Slate500,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.overview_title),
            style = MaterialTheme.typography.headlineSmall,
            color = Slate900,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.overview_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Slate100)
        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onTriggerFilePicker,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Violet700,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("overview_select_config_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FileUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_select_config),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            OutlinedButton(
                onClick = onToggleService,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (serviceEnabled) Teal200 else Slate300),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (serviceEnabled) Teal50 else Color.White,
                    contentColor = if (serviceEnabled) Teal800 else Slate800,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("overview_toggle_service_button"),
            ) {
                Icon(
                    imageVector = if (serviceEnabled) Icons.Rounded.VerifiedUser else Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = if (serviceEnabled) Teal700 else Slate500,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (serviceEnabled) R.string.overview_service_authorized
                        else R.string.overview_service_auth,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Button(
                onClick = onLoadBundledRules,
                shape = RoundedCornerShape(10.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Slate100,
                    contentColor = Slate700,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("overview_load_sample_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_load_sample),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ServiceStateCard(
    state: SkipAdsUiState,
    modifier: Modifier = Modifier,
) {
    SkipAdsCard(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.overview_service_state),
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.overview_service_state_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            StatusBadge(
                text = stringResource(
                    if (state.serviceEnabled) R.string.status_enabled else R.string.status_disabled,
                ),
                backgroundColor = if (state.serviceEnabled) Teal50 else Slate100,
                contentColor = if (state.serviceEnabled) Teal800 else Slate600,
                borderColor = if (state.serviceEnabled) Teal200 else Slate200,
                modifier = Modifier.testTag("overview_service_badge"),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Slate100)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MetricItem(
                label = stringResource(R.string.metric_managed_packages),
                value = state.rules.size.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricItem(
                label = stringResource(R.string.metric_custom_rules),
                value = state.customRuleCount.toString(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MetricItem(
                label = stringResource(R.string.metric_default_rules),
                value = state.defaultRuleCount.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricItem(
                label = stringResource(R.string.metric_retry_window),
                value = stringResource(R.string.metric_retry_value),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Slate100)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val fileLabel = state.configPath.ifBlank { stringResource(R.string.overview_rule_file_none) }
            Text(
                text = "Archivo: $fileLabel",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (state.lastBroadcastAt != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Actualizado ${state.lastBroadcastAt}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = Slate400,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = Slate900,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JsonConfigEditorCard(
    rawJson: String,
    onRawJsonChange: (String) -> Unit,
    onApplyRawJson: () -> Unit,
    onExportJson: () -> Unit,
    onClearRules: () -> Unit,
) {
    SkipAdsCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = stringResource(R.string.overview_editor_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.overview_editor_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onApplyRawJson,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Slate900,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("overview_apply_json_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_apply_json),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                OutlinedButton(
                    onClick = onExportJson,
                    enabled = rawJson.isNotBlank(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Slate200),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Slate700,
                        disabledContentColor = Slate400,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("overview_export_json_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_export_json),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                TextButton(
                    onClick = onClearRules,
                    enabled = rawJson.isNotBlank(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Red700,
                        disabledContentColor = Slate400,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("overview_clear_json_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_clear),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }

        HorizontalDivider(color = Slate200)

        OutlinedTextField(
            value = rawJson,
            onValueChange = onRawJsonChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.overview_editor_placeholder),
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = Slate400,
                )
            },
            textStyle = TextStyle(
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = Slate800,
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Slate50,
                unfocusedContainerColor = Slate50,
                focusedBorderColor = Violet600,
                unfocusedBorderColor = Slate200,
                cursorColor = Violet700,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = 240.dp, max = 380.dp)
                .testTag("overview_json_editor"),
        )
    }
}
