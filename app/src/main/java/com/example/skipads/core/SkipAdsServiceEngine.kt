package com.example.skipads.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class NodeBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

data class AccessibilityNode(
    val id: String,
    val text: String,
    val clickable: Boolean,
    val bounds: NodeBounds,
)

data class AccessibilityEventInput(
    val packageName: String,
    val className: String,
    val windowId: Int,
    val eventType: String,
    val nodes: List<AccessibilityNode>,
)

enum class ServiceLogLevel {
    DEBUG,
    INFO,
    WARN,
    ACTION,
}

data class ServiceLogEntry(
    val id: String,
    val timestamp: String,
    val level: ServiceLogLevel,
    val message: String,
)

enum class MatchedActionType {
    CLICK,
    GESTURE_TAP,
    BACK,
}

data class TapPoint(
    val x: Double,
    val y: Double,
)

data class ActionOutcome(
    val matched: Boolean,
    val action: MatchedActionType? = null,
    val keyword: String? = null,
    val nodeId: String? = null,
    val nodeText: String? = null,
    val tapPoint: TapPoint? = null,
    val attempt: Int,
)

class SkipAdsServiceEngine(
    private val scope: CoroutineScope,
) {
    private val triggeredApps = mutableMapOf<String, Int>()
    private val appSkipAdsTimes = mutableMapOf<String, Int>()
    private val activeJobs = mutableSetOf<Job>()
    private val timeFormatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun resetWindowCache() {
        triggeredApps.clear()
        appSkipAdsTimes.clear()
        clearTimers()
    }

    fun clearTimers() {
        activeJobs.forEach { it.cancel() }
        activeJobs.clear()
    }

    fun onAccessibilityEvent(
        event: AccessibilityEventInput,
        settings: RuleSettings,
        serviceEnabled: Boolean,
        onLog: (ServiceLogEntry) -> Unit,
        onOutcome: (ActionOutcome) -> Unit,
        getLatestNodes: () -> List<AccessibilityNode>,
    ) {
        if (!serviceEnabled) {
            onLog(createLog(ServiceLogLevel.WARN, "Accessibility service is not authorized. Event ignored."))
            return
        }

        if (event.packageName.isBlank() || event.className.isBlank()) {
            return
        }

        val packageName = event.packageName.trim().lowercase()
        val className = event.className.trim().lowercase()
        val key = "$packageName/$className"

        onLog(
            createLog(
                ServiceLogLevel.DEBUG,
                "[onAccessibilityEvent] app: $key, event: ${event.eventType}, windowId: ${event.windowId}",
            ),
        )

        val prevWindowId = triggeredApps[key] ?: -1
        if (prevWindowId == event.windowId) {
            onLog(createLog(ServiceLogLevel.DEBUG, "[onAccessibilityEvent] same window id, ignore"))
            return
        }

        val rule = settings.getRule(packageName)
        if (rule == null) {
            onLog(createLog(ServiceLogLevel.DEBUG, "[onAccessibilityEvent] not found rule"))
            return
        }

        val ruleClasses = rule.classes
        if (
            ruleClasses.isNotEmpty() &&
            !ruleClasses.contains(RuleDefaults.DEFAULT_CLASS) &&
            !ruleClasses.contains(className)
        ) {
            onLog(createLog(ServiceLogLevel.DEBUG, "[onAccessibilityEvent] no matching class, ignore"))
            return
        }

        onLog(createLog(ServiceLogLevel.INFO, "[onAccessibilityEvent] rule: $rule"))
        triggeredApps[key] = event.windowId

        val initialOutcome = skipAds(event.nodes, packageName, className, rule, 1, onLog)
        if (initialOutcome.matched) {
            appSkipAdsTimes.remove(packageName)
            onOutcome(initialOutcome)
        } else {
            appSkipAdsTimes[packageName] = 1
            onLog(
                createLog(
                    ServiceLogLevel.DEBUG,
                    "[skipAdsLater] no target found yet, scheduling retry every ${DELAY_MILLIS}ms (max $MAX_TRY_TIMES)",
                ),
            )
            skipAdsLater(packageName, className, rule, onLog, onOutcome, getLatestNodes)
        }
    }

    private fun skipAdsLater(
        packageName: String,
        className: String,
        rule: Rule,
        onLog: (ServiceLogEntry) -> Unit,
        onOutcome: (ActionOutcome) -> Unit,
        getLatestNodes: () -> List<AccessibilityNode>,
    ) {
        lateinit var job: Job
        job = scope.launch {
            delay(DELAY_MILLIS)
            activeJobs.remove(job)
            val currentTimes = appSkipAdsTimes[packageName] ?: 1
            val attempt = currentTimes + 1
            val nodes = getLatestNodes()

            val outcome = skipAds(nodes, packageName, className, rule, attempt, onLog)
            if (outcome.matched) {
                appSkipAdsTimes.remove(packageName)
                onOutcome(outcome)
                return@launch
            }

            appSkipAdsTimes[packageName] = attempt
            if (attempt < MAX_TRY_TIMES) {
                skipAdsLater(packageName, className, rule, onLog, onOutcome, getLatestNodes)
            } else {
                appSkipAdsTimes.remove(packageName)
                onLog(
                    createLog(
                        ServiceLogLevel.WARN,
                        "[skipAdsLater] reached MAX_TRY_TIMES ($MAX_TRY_TIMES) for $packageName, stopping",
                    ),
                )
                onOutcome(ActionOutcome(matched = false, attempt = attempt))
            }
        }
        activeJobs.add(job)
    }

    private fun skipAds(
        nodes: List<AccessibilityNode>,
        packageName: String,
        className: String,
        rule: Rule,
        attempt: Int,
        onLog: (ServiceLogEntry) -> Unit,
    ): ActionOutcome {
        if (rule.type == RuleDefaults.TYPE_DEFAULT) {
            return performAction(
                nodes = nodes,
                packageName = packageName,
                keyword = RuleDefaults.DEFAULT_KEYWORD,
                action = RuleDefaults.ACTION_CLICK,
                attempt = attempt,
                onLog = onLog,
            )
        }

        if (rule.type == RuleDefaults.TYPE_CUSTOM) {
            var lastOutcome = ActionOutcome(matched = false, attempt = attempt)
            for (customRule in rule.customRules.values) {
                val clzName = customRule.className
                if (clzName.isEmpty() || className.equals(clzName, ignoreCase = true)) {
                    lastOutcome = performAction(
                        nodes = nodes,
                        packageName = packageName,
                        keyword = customRule.keyword,
                        action = customRule.action,
                        attempt = attempt,
                        onLog = onLog,
                    )
                }
            }
            return lastOutcome
        }

        onLog(createLog(ServiceLogLevel.WARN, "[skipAds] unknown rule type: ${rule.type}"))
        return ActionOutcome(matched = true, attempt = attempt)
    }

    private fun performAction(
        nodes: List<AccessibilityNode>,
        packageName: String,
        keyword: String,
        action: String,
        attempt: Int,
        onLog: (ServiceLogEntry) -> Unit,
    ): ActionOutcome {
        if (keyword.isEmpty()) {
            return ActionOutcome(matched = false, attempt = attempt)
        }

        for (info in nodes) {
            if (info.text.isEmpty() || !info.text.contains(keyword, ignoreCase = true)) {
                continue
            }

            onLog(
                createLog(
                    ServiceLogLevel.ACTION,
                    "[performAction] $packageName, action: $action, keyword: \"$keyword\"",
                ),
            )

            if (action == RuleDefaults.ACTION_CLICK) {
                if (info.clickable) {
                    return ActionOutcome(
                        matched = true,
                        action = MatchedActionType.CLICK,
                        keyword = keyword,
                        nodeId = info.id,
                        nodeText = info.text,
                        attempt = attempt,
                    )
                }
                val x = (info.bounds.left + info.bounds.right) / 2.0
                val y = (info.bounds.top + info.bounds.bottom) / 2.0
                onLog(
                    createLog(
                        ServiceLogLevel.ACTION,
                        "[performAction] node not clickable, dispatching gesture tap at (${String.format(Locale.US, "%.1f", x)}, ${String.format(Locale.US, "%.1f", y)})",
                    ),
                )
                return ActionOutcome(
                    matched = true,
                    action = MatchedActionType.GESTURE_TAP,
                    keyword = keyword,
                    nodeId = info.id,
                    nodeText = info.text,
                    tapPoint = TapPoint(x, y),
                    attempt = attempt,
                )
            }

            if (action == RuleDefaults.ACTION_BACK) {
                onLog(createLog(ServiceLogLevel.ACTION, "[performAction] executing GLOBAL_ACTION_BACK"))
                return ActionOutcome(
                    matched = true,
                    action = MatchedActionType.BACK,
                    keyword = keyword,
                    nodeId = info.id,
                    nodeText = info.text,
                    attempt = attempt,
                )
            }

            onLog(createLog(ServiceLogLevel.WARN, "[performAction] unknown action: $action"))
            return ActionOutcome(matched = true, attempt = attempt)
        }

        return ActionOutcome(matched = false, attempt = attempt)
    }

    fun createLog(level: ServiceLogLevel, message: String): ServiceLogEntry {
        val timestamp = synchronized(timeFormatter) {
            timeFormatter.format(Date())
        }
        return ServiceLogEntry(
            id = UUID.randomUUID().toString(),
            timestamp = timestamp,
            level = level,
            message = message,
        )
    }

    companion object {
        const val DELAY_MILLIS = 200L
        const val MAX_TRY_TIMES = 15
    }
}
