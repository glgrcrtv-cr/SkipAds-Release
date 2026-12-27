package com.example.skipads.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.skipads.core.AccessibilityEventInput
import com.example.skipads.core.AccessibilityNode
import com.example.skipads.core.ActionOutcome
import com.example.skipads.core.CustomRuleJson
import com.example.skipads.core.Presets
import com.example.skipads.core.Rule
import com.example.skipads.core.RuleJson
import com.example.skipads.core.RuleJsonCodec
import com.example.skipads.core.RuleSettings
import com.example.skipads.core.ServiceLogEntry
import com.example.skipads.core.ServiceLogLevel
import com.example.skipads.core.SimulationScenario
import com.example.skipads.core.SkipAdsConstants
import com.example.skipads.core.SkipAdsServiceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SkipAdsTab {
    OVERVIEW,
    RULES,
    SIMULATOR,
    SCHEMA,
}

enum class RuleTypeFilter {
    ALL,
    CUSTOM,
    DEFAULT,
}

data class SkipAdsUiState(
    val activeTab: SkipAdsTab = SkipAdsTab.OVERVIEW,
    val serviceEnabled: Boolean = true,
    val rawJson: String = "",
    val configPath: String = "",
    val configError: String? = null,
    val rules: List<Rule> = emptyList(),
    val entries: List<RuleJson> = emptyList(),
    val lastBroadcastAt: String? = null,
    // Rule Table state
    val searchQuery: String = "",
    val typeFilter: RuleTypeFilter = RuleTypeFilter.ALL,
    // Simulator state
    val selectedScenarioId: String = Presets.SAMPLE_SCENARIOS.first().id,
    val simPackageName: String = Presets.SAMPLE_SCENARIOS.first().packageName,
    val simClassName: String = Presets.SAMPLE_SCENARIOS.first().className,
    val simWindowId: Int = Presets.SAMPLE_SCENARIOS.first().windowId,
    val simDelayMs: Int = Presets.SAMPLE_SCENARIOS.first().delayedAppearanceMs,
    val simNodes: List<AccessibilityNode> = Presets.SAMPLE_SCENARIOS.first().nodes,
    val simRenderedNodes: List<AccessibilityNode> = Presets.SAMPLE_SCENARIOS.first().nodes,
    val simAdDismissed: Boolean = false,
    val simLastOutcome: ActionOutcome? = null,
    val simLogs: List<ServiceLogEntry> = emptyList(),
    val simRunning: Boolean = false,
    // One-shot feedback
    val snackbarMessage: String? = null,
) {
    val customRuleCount: Int
        get() = rules.sumOf { it.customRules.size }

    val defaultRuleCount: Int
        get() = rules.count { it.type == "default" }

    val matchedSimRule: Rule?
        get() {
            val target = simPackageName.trim().lowercase()
            if (target.isEmpty()) return null
            return rules.firstOrNull { it.packageName.lowercase() == target }
        }
}

class SkipAdsViewModel(application: Application) : AndroidViewModel(application) {
    private val ruleSettings = RuleSettings(application)
    private val serviceEngine = SkipAdsServiceEngine(viewModelScope)
    private val clockFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private var delayJob: Job? = null
    @Volatile
    private var latestRenderedNodes: List<AccessibilityNode> = Presets.SAMPLE_SCENARIOS.first().nodes

    private val _uiState = MutableStateFlow(createInitialState(application))
    val uiState: StateFlow<SkipAdsUiState> = _uiState.asStateFlow()

    init {
        ruleSettings.onRuleUpdate = {
            serviceEngine.resetWindowCache()
            val now = synchronized(clockFormat) { clockFormat.format(Date()) }
            _uiState.update {
                it.copy(
                    rules = ruleSettings.getAllRules(),
                    entries = ruleSettings.getEntries(),
                    configPath = ruleSettings.getConfigPath(),
                    lastBroadcastAt = now,
                )
            }
        }
    }

    private fun createInitialState(context: Context): SkipAdsUiState {
        val existing = ruleSettings.getRuleData()
        val initialRaw = if (existing.isNotEmpty()) {
            existing
        } else {
            val bundled = Presets.readBundledRulesJson(context)
            ruleSettings.loadFromString(bundled, SkipAdsConstants.BUNDLED_RULES_LABEL)
            bundled
        }
        val firstScenario = Presets.SAMPLE_SCENARIOS.first()
        val initialRendered = if (firstScenario.delayedAppearanceMs > 0) {
            firstScenario.nodes.take(1)
        } else {
            firstScenario.nodes
        }
        latestRenderedNodes = initialRendered
        return SkipAdsUiState(
            serviceEnabled = ruleSettings.isServiceEnabled(),
            rawJson = initialRaw,
            configPath = ruleSettings.getConfigPath(),
            rules = ruleSettings.getAllRules(),
            entries = ruleSettings.getEntries(),
            selectedScenarioId = firstScenario.id,
            simPackageName = firstScenario.packageName,
            simClassName = firstScenario.className,
            simWindowId = firstScenario.windowId,
            simDelayMs = firstScenario.delayedAppearanceMs,
            simNodes = firstScenario.nodes,
            simRenderedNodes = initialRendered,
        )
    }

    fun selectTab(tab: SkipAdsTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleService() {
        val next = !_uiState.value.serviceEnabled
        ruleSettings.setServiceEnabled(next)
        _uiState.update { it.copy(serviceEnabled = next) }
    }

    fun updateRawJson(next: String) {
        _uiState.update { it.copy(rawJson = next) }
    }

    fun applyRawJson() {
        val state = _uiState.value
        val source = state.configPath.ifBlank { "Editor en línea" }
        val ok = ruleSettings.loadFromString(state.rawJson, source)
        _uiState.update {
            if (ok) {
                it.copy(
                    configError = null,
                    snackbarMessage = "Configuración cargada y aviso RULE_UPDATE enviado",
                )
            } else {
                it.copy(configError = "El archivo de reglas tiene errores y no se puede cargar")
            }
        }
    }

    fun loadBundledRules() {
        val bundled = Presets.readBundledRulesJson(getApplication())
        ruleSettings.loadFromString(bundled, SkipAdsConstants.BUNDLED_RULES_LABEL)
        _uiState.update {
            it.copy(
                rawJson = bundled,
                configError = null,
                snackbarMessage = "Ejemplo app_rules.json cargado",
            )
        }
    }

    fun clearRules() {
        ruleSettings.clear()
        _uiState.update {
            it.copy(
                rawJson = "",
                configError = null,
                snackbarMessage = "Se eliminaron todas las reglas",
            )
        }
    }

    fun importFromUri(uri: Uri, displayName: String) {
        viewModelScope.launch {
            val contentResult = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader().readText()
                    } ?: error("Empty stream")
                }
            }
            contentResult.onSuccess { content ->
                val ok = ruleSettings.loadFromString(content, displayName)
                _uiState.update {
                    if (ok) {
                        it.copy(
                            rawJson = content,
                            configError = null,
                            snackbarMessage = "Importado $displayName",
                        )
                    } else {
                        it.copy(
                            configPath = displayName,
                            configError = "El archivo de reglas tiene errores y no se puede cargar",
                        )
                    }
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        configPath = displayName,
                        configError = "No se pudo leer el archivo seleccionado",
                    )
                }
            }
        }
    }

    fun exportToUri(uri: Uri) {
        val content = _uiState.value.rawJson
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(content.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open output stream")
                }
            }
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(snackbarMessage = "Archivo app_rules.json exportado")
                } else {
                    it.copy(snackbarMessage = "No se pudo exportar el archivo de reglas")
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateTypeFilter(filter: RuleTypeFilter) {
        _uiState.update { it.copy(typeFilter = filter) }
    }

    fun saveRuleEntry(
        packageName: String,
        ruleType: String,
        keyword: String,
        className: String,
        action: String,
    ): String? {
        val pkg = packageName.trim()
        if (pkg.isEmpty()) {
            return "El nombre del paquete es obligatorio."
        }

        val currentEntries = _uiState.value.entries.toMutableList()
        val existingIdx = currentEntries.indexOfFirst {
            it.packageName.trim().equals(pkg, ignoreCase = true)
        }

        if (ruleType == "default") {
            val entry = RuleJson(packageName = pkg, rule = "default")
            if (existingIdx >= 0) {
                currentEntries[existingIdx] = entry
            } else {
                currentEntries.add(entry)
            }
        } else {
            val trimmedKeyword = keyword.trim().ifEmpty { null }
            val trimmedClass = className.trim().ifEmpty { null }
            val normalizedAction = if (action != "click" || (trimmedKeyword == null && trimmedClass == null)) {
                action
            } else {
                null
            }
            val customObj = CustomRuleJson(
                keyword = trimmedKeyword,
                className = trimmedClass,
                action = normalizedAction,
            )

            if (existingIdx >= 0 && currentEntries[existingIdx].rule.equals("custom", ignoreCase = true)) {
                val existing = currentEntries[existingIdx]
                currentEntries[existingIdx] = existing.copy(
                    customRules = (existing.customRules ?: emptyList()) + customObj,
                )
            } else {
                currentEntries.add(
                    RuleJson(
                        packageName = pkg,
                        rule = "custom",
                        customRules = listOf(customObj),
                    ),
                )
            }
        }

        persistEntries(currentEntries, "Editor de tabla de reglas")
        return null
    }

    fun deletePackage(packageName: String) {
        val nextEntries = _uiState.value.entries.filterNot {
            it.packageName.trim().equals(packageName.trim(), ignoreCase = true)
        }
        persistEntries(nextEntries, "Editor de tabla de reglas")
    }

    private fun persistEntries(entries: List<RuleJson>, sourceLabel: String) {
        val formatted = RuleJsonCodec.encodeEntries(entries)
        val ok = ruleSettings.loadFromString(formatted, sourceLabel)
        if (ok) {
            _uiState.update {
                it.copy(
                    rawJson = formatted,
                    configError = null,
                    snackbarMessage = "Tabla de reglas actualizada",
                )
            }
        }
    }

    // Simulator operations
    fun applyScenario(scenario: SimulationScenario) {
        cancelSimulationTimers()
        val initialNodes = if (scenario.delayedAppearanceMs > 0) {
            scenario.nodes.take(1)
        } else {
            scenario.nodes
        }
        latestRenderedNodes = initialNodes
        _uiState.update {
            it.copy(
                selectedScenarioId = scenario.id,
                simPackageName = scenario.packageName,
                simClassName = scenario.className,
                simWindowId = scenario.windowId,
                simDelayMs = scenario.delayedAppearanceMs,
                simNodes = scenario.nodes,
                simRenderedNodes = initialNodes,
                simAdDismissed = false,
                simLastOutcome = null,
                simRunning = false,
            )
        }
    }

    fun updateSimPackage(value: String) {
        _uiState.update { it.copy(simPackageName = value) }
    }

    fun updateSimClass(value: String) {
        _uiState.update { it.copy(simClassName = value) }
    }

    fun updateSimWindowId(value: String) {
        val parsed = value.toIntOrNull() ?: 0
        _uiState.update { it.copy(simWindowId = parsed) }
    }

    fun updateSimDelayMs(value: String) {
        val parsed = (value.toIntOrNull() ?: 0).coerceIn(0, 4000)
        _uiState.update { it.copy(simDelayMs = parsed) }
    }

    fun updateSimNodeText(index: Int, nextText: String) {
        val updated = _uiState.value.simNodes.mapIndexed { idx, node ->
            if (idx == index) node.copy(text = nextText) else node
        }
        latestRenderedNodes = updated
        _uiState.update {
            it.copy(simNodes = updated, simRenderedNodes = updated)
        }
    }

    fun toggleSimNodeClickable(index: Int) {
        val updated = _uiState.value.simNodes.mapIndexed { idx, node ->
            if (idx == index) node.copy(clickable = !node.clickable) else node
        }
        latestRenderedNodes = updated
        _uiState.update {
            it.copy(simNodes = updated, simRenderedNodes = updated)
        }
    }

    fun dispatchWindowEvent() {
        cancelSimulationTimers()
        val state = _uiState.value
        val fullNodes = state.simNodes
        val initialNodes = if (state.simDelayMs > 0) fullNodes.take(1) else fullNodes
        latestRenderedNodes = initialNodes

        _uiState.update {
            it.copy(
                simRenderedNodes = initialNodes,
                simAdDismissed = false,
                simLastOutcome = null,
                simRunning = state.simDelayMs > 0,
            )
        }

        if (state.simDelayMs > 0) {
            delayJob = viewModelScope.launch {
                delay(state.simDelayMs.toLong())
                latestRenderedNodes = fullNodes
                _uiState.update { it.copy(simRenderedNodes = fullNodes) }
            }
        }

        serviceEngine.onAccessibilityEvent(
            event = AccessibilityEventInput(
                packageName = state.simPackageName,
                className = state.simClassName,
                windowId = state.simWindowId,
                eventType = "TYPE_WINDOW_STATE_CHANGED",
                nodes = initialNodes,
            ),
            settings = ruleSettings,
            serviceEnabled = state.serviceEnabled,
            onLog = { entry ->
                _uiState.update {
                    it.copy(simLogs = (listOf(entry) + it.simLogs).take(80))
                }
            },
            onOutcome = { outcome ->
                _uiState.update {
                    it.copy(
                        simRunning = false,
                        simLastOutcome = outcome,
                        simAdDismissed = outcome.matched,
                    )
                }
            },
            getLatestNodes = { latestRenderedNodes },
        )
    }

    fun resetWindowCache() {
        cancelSimulationTimers()
        val resetEntry = serviceEngine.createLog(
            ServiceLogLevel.INFO,
            "[SkipAdsService] Cleared triggered windowId cache",
        )
        _uiState.update {
            it.copy(
                simAdDismissed = false,
                simLastOutcome = null,
                simRunning = false,
                simLogs = (listOf(resetEntry) + it.simLogs).take(80),
            )
        }
        serviceEngine.resetWindowCache()
    }

    fun clearSimLogs() {
        _uiState.update { it.copy(simLogs = emptyList()) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun cancelSimulationTimers() {
        delayJob?.cancel()
        delayJob = null
        serviceEngine.clearTimers()
    }

    override fun onCleared() {
        cancelSimulationTimers()
        super.onCleared()
    }
}
