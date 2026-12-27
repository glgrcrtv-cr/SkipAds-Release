package com.example.skipads.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.skipads.core.Rule
import com.example.skipads.core.RuleDefaults
import com.example.skipads.ui.RuleTypeFilter
import com.example.skipads.ui.SkipAdsUiState
import com.example.skipads.ui.components.MonoCodePill
import com.example.skipads.ui.components.SkipAdsCard
import com.example.skipads.ui.components.StatusBadge
import com.example.skipads.ui.theme.Amber200
import com.example.skipads.ui.theme.Amber50
import com.example.skipads.ui.theme.Amber700
import com.example.skipads.ui.theme.JetBrainsMono
import com.example.skipads.ui.theme.Red600
import com.example.skipads.ui.theme.Slate100
import com.example.skipads.ui.theme.Slate200
import com.example.skipads.ui.theme.Slate400
import com.example.skipads.ui.theme.Slate50
import com.example.skipads.ui.theme.Slate500
import com.example.skipads.ui.theme.Slate600
import com.example.skipads.ui.theme.Slate700
import com.example.skipads.ui.theme.Slate900
import com.example.skipads.ui.theme.Teal200
import com.example.skipads.ui.theme.Teal50
import com.example.skipads.ui.theme.Teal700
import com.example.skipads.ui.theme.Violet100
import com.example.skipads.ui.theme.Violet600
import com.example.skipads.ui.theme.Violet700

@Composable
fun RuleTableScreen(
    state: SkipAdsUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (RuleTypeFilter) -> Unit,
    onSaveRule: (pkg: String, type: String, keyword: String, cls: String, action: String) -> String?,
    onDeletePackage: (String) -> Unit,
    onLoadBundledRules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredRules = remember(state.rules, state.searchQuery, state.typeFilter) {
        val q = state.searchQuery.trim().lowercase()
        state.rules.filter { rule ->
            val matchesType = when (state.typeFilter) {
                RuleTypeFilter.ALL -> true
                RuleTypeFilter.CUSTOM -> rule.type == RuleDefaults.TYPE_CUSTOM
                RuleTypeFilter.DEFAULT -> rule.type == RuleDefaults.TYPE_DEFAULT
            }
            if (!matchesType) return@filter false
            if (q.isEmpty()) return@filter true
            if (rule.packageName.lowercase().contains(q)) return@filter true
            rule.customRules.values.any { cr ->
                cr.keyword.lowercase().contains(q) ||
                    cr.className.lowercase().contains(q) ||
                    cr.action.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AddRuleFormCard(onSaveRule = onSaveRule)
        }

        item {
            ParsedRulesHeaderCard(
                totalCount = state.rules.size,
                filteredCount = filteredRules.size,
                searchQuery = state.searchQuery,
                typeFilter = state.typeFilter,
                onSearchQueryChange = onSearchQueryChange,
                onTypeFilterChange = onTypeFilterChange,
            )
        }

        if (state.rules.isEmpty()) {
            item {
                EmptyRulesCard(onLoadBundledRules = onLoadBundledRules)
            }
        } else if (filteredRules.isEmpty()) {
            item {
                SkipAdsCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ninguna regla coincide con \"${state.searchQuery}\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                    )
                }
            }
        } else {
            items(
                items = filteredRules,
                key = { it.packageName.lowercase() },
            ) { rule ->
                RulePackageCard(
                    rule = rule,
                    onDeletePackage = { onDeletePackage(rule.packageName) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AddRuleFormCard(
    onSaveRule: (pkg: String, type: String, keyword: String, cls: String, action: String) -> String?,
) {
    var pkg by rememberSaveable { mutableStateOf("") }
    var ruleType by rememberSaveable { mutableStateOf("custom") }
    var keyword by rememberSaveable { mutableStateOf("") }
    var className by rememberSaveable { mutableStateOf("") }
    var action by rememberSaveable { mutableStateOf("click") }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    val isDefault = ruleType == "default"

    SkipAdsCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(20.dp),
    ) {
        Text(
            text = stringResource(R.string.rules_add_title),
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.rules_add_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
        )
        Spacer(modifier = Modifier.height(16.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 640.dp
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        LabeledField(
                            label = stringResource(R.string.rules_label_package),
                            value = pkg,
                            onValueChange = { pkg = it },
                            placeholder = stringResource(R.string.rules_hint_package),
                            mono = true,
                            testTag = "rules_package_input",
                            modifier = Modifier.weight(2f),
                        )
                        SegmentedSelector(
                            label = stringResource(R.string.rules_label_type),
                            options = listOf("custom", "default"),
                            selected = ruleType,
                            onSelect = { ruleType = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        LabeledField(
                            label = stringResource(R.string.rules_label_keyword),
                            value = keyword,
                            onValueChange = { keyword = it },
                            placeholder = stringResource(R.string.rules_hint_keyword),
                            enabled = !isDefault,
                            testTag = "rules_keyword_input",
                            modifier = Modifier.weight(1f),
                        )
                        LabeledField(
                            label = stringResource(R.string.rules_label_class),
                            value = className,
                            onValueChange = { className = it },
                            placeholder = stringResource(R.string.rules_hint_class),
                            enabled = !isDefault,
                            mono = true,
                            testTag = "rules_class_input",
                            modifier = Modifier.weight(1.4f),
                        )
                        SegmentedSelector(
                            label = stringResource(R.string.rules_label_action),
                            options = listOf("click", "back"),
                            selected = action,
                            enabled = !isDefault,
                            onSelect = { action = it },
                            modifier = Modifier.weight(0.9f),
                        )
                    }
                } else {
                    LabeledField(
                        label = stringResource(R.string.rules_label_package),
                        value = pkg,
                        onValueChange = { pkg = it },
                        placeholder = stringResource(R.string.rules_hint_package),
                        mono = true,
                        testTag = "rules_package_input",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SegmentedSelector(
                        label = stringResource(R.string.rules_label_type),
                        options = listOf("custom", "default"),
                        selected = ruleType,
                        onSelect = { ruleType = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LabeledField(
                            label = stringResource(R.string.rules_label_keyword),
                            value = keyword,
                            onValueChange = { keyword = it },
                            placeholder = stringResource(R.string.rules_hint_keyword),
                            enabled = !isDefault,
                            testTag = "rules_keyword_input",
                            modifier = Modifier.weight(1f),
                        )
                        SegmentedSelector(
                            label = stringResource(R.string.rules_label_action),
                            options = listOf("click", "back"),
                            selected = action,
                            enabled = !isDefault,
                            onSelect = { action = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LabeledField(
                        label = stringResource(R.string.rules_label_class),
                        value = className,
                        onValueChange = { className = it },
                        placeholder = stringResource(R.string.rules_hint_class),
                        enabled = !isDefault,
                        mono = true,
                        testTag = "rules_class_input",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Button(
                    onClick = {
                        val err = onSaveRule(pkg, ruleType, keyword, className, action)
                        formError = err
                        if (err == null) {
                            keyword = ""
                            className = ""
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Violet700,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("rules_save_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_save_rule),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                if (formError != null) {
                    Text(
                        text = formError.orEmpty(),
                        color = Red600,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    mono: Boolean = false,
    testTag: String? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Slate700,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Slate400,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            textStyle = TextStyle(
                fontFamily = if (mono) JetBrainsMono else MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = 13.sp,
                color = if (enabled) Slate900 else Slate400,
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Slate50,
                focusedBorderColor = Violet600,
                unfocusedBorderColor = Slate200,
                disabledBorderColor = Slate200,
                cursorColor = Violet700,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        )
    }
}

@Composable
private fun SegmentedSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Slate700,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            options.forEachIndexed { index, option ->
                val active = selected == option
                SegmentedButton(
                    selected = active,
                    enabled = enabled,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = Violet100,
                        activeContentColor = Violet700,
                        activeBorderColor = Violet600,
                        inactiveContainerColor = Color.White,
                        inactiveContentColor = Slate600,
                        inactiveBorderColor = Slate200,
                        disabledInactiveContainerColor = Slate50,
                        disabledActiveContainerColor = Slate100,
                        disabledInactiveContentColor = Slate400,
                        disabledActiveContentColor = Slate500,
                    ),
                    icon = {},
                ) {
                    Text(
                        text = option,
                        fontFamily = JetBrainsMono,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ParsedRulesHeaderCard(
    totalCount: Int,
    filteredCount: Int,
    searchQuery: String,
    typeFilter: RuleTypeFilter,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (RuleTypeFilter) -> Unit,
) {
    SkipAdsCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.rules_parsed_title),
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
            )
            Text(
                text = "$filteredCount de $totalCount apps",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = Slate500,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = Slate500,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.rules_search_hint),
                    fontSize = 13.sp,
                    color = Slate400,
                )
            },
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
                .testTag("rules_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val filters = listOf(
                RuleTypeFilter.ALL to stringResource(R.string.rules_filter_all),
                RuleTypeFilter.CUSTOM to stringResource(R.string.rules_filter_custom),
                RuleTypeFilter.DEFAULT to stringResource(R.string.rules_filter_default),
            )
            filters.forEach { (filter, label) ->
                val selected = typeFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onTypeFilterChange(filter) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Slate900,
                        selectedLabelColor = Color.White,
                        containerColor = Slate100,
                        labelColor = Slate600,
                    ),
                    border = null,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("rules_filter_${filter.name.lowercase()}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RulePackageCard(
    rule: Rule,
    onDeletePackage: () -> Unit,
) {
    val customList = remember(rule) { rule.customRules.values.toList() }

    SkipAdsCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rule_card_${rule.packageName}"),
        contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rule.packageName,
                    fontFamily = JetBrainsMono,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(
                        text = rule.type,
                        backgroundColor = if (rule.type == RuleDefaults.TYPE_CUSTOM) Slate100 else Teal50,
                        contentColor = if (rule.type == RuleDefaults.TYPE_CUSTOM) Slate700 else Teal700,
                        borderColor = if (rule.type == RuleDefaults.TYPE_CUSTOM) Slate200 else Teal200,
                    )
                    if (rule.type == RuleDefaults.TYPE_CUSTOM) {
                        Text(
                            text = "${customList.size} ${if (customList.size == 1) "entrada" else "entradas"}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = Slate500,
                        )
                    }
                }
            }

            IconButton(
                onClick = onDeletePackage,
                modifier = Modifier.testTag("delete_rule_${rule.packageName}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_remove_package, rule.packageName),
                    tint = Slate400,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(
            color = Slate100,
            modifier = Modifier.padding(end = 10.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (rule.type == RuleDefaults.TYPE_DEFAULT) {
            FlowRow(
                modifier = Modifier.padding(end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = RuleDefaults.DEFAULT_KEYWORD,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Slate900,
                )
                Text(text = "·", color = Slate400)
                Text(
                    text = "cualquier clase",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                )
                Text(text = "·", color = Slate400)
                MonoCodePill(
                    text = "click",
                    backgroundColor = Teal50,
                    contentColor = Teal700,
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                customList.forEach { cr ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Slate50,
                        border = BorderStroke(1.dp, Slate100),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = cr.keyword,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = Slate900,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MonoCodePill(
                                        text = cr.action,
                                        backgroundColor = if (cr.action == RuleDefaults.ACTION_BACK) Amber50 else Teal50,
                                        contentColor = if (cr.action == RuleDefaults.ACTION_BACK) Amber700 else Teal700,
                                    )
                                    Text(
                                        text = cr.id.take(8),
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        color = Slate400,
                                    )
                                }
                            }
                            Text(
                                text = cr.className.ifEmpty { "cualquier clase" },
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp,
                                color = Slate600,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRulesCard(
    onLoadBundledRules: () -> Unit,
) {
    SkipAdsCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = stringResource(R.string.rules_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
            )
            Text(
                text = stringResource(R.string.rules_empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onLoadBundledRules,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Violet700,
                    contentColor = Color.White,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.action_load_sample),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
