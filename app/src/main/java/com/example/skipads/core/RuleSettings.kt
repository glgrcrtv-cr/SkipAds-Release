package com.example.skipads.core

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

data class ParseResult(
    val ok: Boolean,
    val rules: Map<String, Rule> = emptyMap(),
    val rawJson: String = "",
    val entries: List<RuleJson> = emptyList(),
    val error: String? = null,
)

private const val INVALID_RULE_ERROR = "El archivo de reglas tiene errores y no se puede cargar"

object RuleJsonCodec {
    val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    fun parse(jsonText: String): ParseResult {
        if (jsonText.isBlank()) {
            return ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
        }
        return try {
            val root = json.parseToJsonElement(jsonText)
            if (root !is JsonArray) {
                return ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
            }

            val rules = linkedMapOf<String, Rule>()
            val entries = mutableListOf<RuleJson>()

            for (element in root) {
                if (element !is JsonObject) {
                    return ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
                }
                val pkgElement = element["package"] ?: return ParseResult(
                    ok = false,
                    rawJson = jsonText,
                    error = INVALID_RULE_ERROR,
                )
                val pkgPrimitive = runCatching { pkgElement.jsonPrimitive }.getOrNull()
                if (pkgPrimitive == null || !pkgPrimitive.isString) {
                    return ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
                }
                val entry = json.decodeFromJsonElement(RuleJson.serializer(), element)
                val pkg = entry.packageName.trim()
                if (pkg.isEmpty()) {
                    return ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
                }
                entries.add(entry)
                rules[pkg.lowercase()] = Rule(entry)
            }

            ParseResult(
                ok = true,
                rules = rules,
                rawJson = jsonText,
                entries = entries,
            )
        } catch (_: Exception) {
            ParseResult(ok = false, rawJson = jsonText, error = INVALID_RULE_ERROR)
        }
    }

    fun encodeEntries(entries: List<RuleJson>): String {
        return json.encodeToString(entries)
    }
}

class RuleSettings(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        SkipAdsConstants.SP_APP_CONFIG,
        Context.MODE_PRIVATE,
    )

    private var rules: Map<String, Rule> = emptyMap()
    private var entries: List<RuleJson> = emptyList()
    private var configData: String = ""
    private var configPath: String = ""

    var onRuleUpdate: (() -> Unit)? = null

    init {
        val saved = prefs.getString(SkipAdsConstants.KEY_CONFIG_DATA, "") ?: ""
        val savedPath = prefs.getString(SkipAdsConstants.KEY_CONFIG_PATH, "") ?: ""
        configData = saved
        configPath = savedPath
        if (saved.isNotEmpty()) {
            val res = RuleJsonCodec.parse(saved)
            if (res.ok) {
                rules = res.rules
                entries = res.entries
            }
        }
    }

    fun isServiceEnabled(): Boolean {
        return prefs.getBoolean(SkipAdsConstants.KEY_A11Y_ENABLED, true)
    }

    fun setServiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(SkipAdsConstants.KEY_A11Y_ENABLED, enabled).apply()
    }

    fun loadFromString(jsonText: String, sourceLabel: String): Boolean {
        val res = RuleJsonCodec.parse(jsonText)
        if (!res.ok) return false
        rules = res.rules
        entries = res.entries
        configData = jsonText
        configPath = sourceLabel
        prefs.edit()
            .putString(SkipAdsConstants.KEY_CONFIG_DATA, jsonText)
            .putString(SkipAdsConstants.KEY_CONFIG_PATH, sourceLabel)
            .apply()
        onRuleUpdate?.invoke()
        return true
    }

    fun clear() {
        rules = emptyMap()
        entries = emptyList()
        configData = ""
        configPath = ""
        prefs.edit()
            .remove(SkipAdsConstants.KEY_CONFIG_DATA)
            .remove(SkipAdsConstants.KEY_CONFIG_PATH)
            .apply()
        onRuleUpdate?.invoke()
    }

    fun getRuleData(): String = configData

    fun getConfigPath(): String = configPath

    fun getRule(packageName: String): Rule? {
        if (packageName.isBlank() || rules.isEmpty()) return null
        return rules[packageName.trim().lowercase()]
    }

    fun getAllRules(): List<Rule> = rules.values.toList()

    fun getEntries(): List<RuleJson> = entries
}
