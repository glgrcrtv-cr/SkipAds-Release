package com.example.skipads.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CustomRuleJson(
    val keyword: String? = null,
    @SerialName("class")
    val className: String? = null,
    val action: String? = null,
)

@Serializable
data class RuleJson(
    @SerialName("package")
    val packageName: String,
    val rule: String? = null,
    @SerialName("custom_rules")
    val customRules: List<CustomRuleJson>? = null,
)

object RuleDefaults {
    const val TYPE_DEFAULT = "default"
    const val TYPE_CUSTOM = "custom"
    const val ACTION_CLICK = "click"
    const val ACTION_BACK = "back"
    const val DEFAULT_KEYWORD = "跳过"
    const val DEFAULT_CLASS = ""
    const val DEFAULT_ACTION = "click"
}

data class CustomRule(
    val keyword: String,
    val className: String,
    val action: String,
    val id: String,
) {
    companion object {
        fun create(
            keyword: String?,
            className: String?,
            action: String?,
        ): CustomRule {
            val k = if (!keyword.isNullOrEmpty()) keyword else RuleDefaults.DEFAULT_KEYWORD
            val c = if (!className.isNullOrEmpty()) className else RuleDefaults.DEFAULT_CLASS
            val a = if (!action.isNullOrEmpty()) action else RuleDefaults.DEFAULT_ACTION
            return CustomRule(
                keyword = k,
                className = c,
                action = a,
                id = Md5.hex("$k|$c|$a"),
            )
        }
    }
}

class Rule(json: RuleJson) {
    val packageName: String = json.packageName.trim()
    val type: String = (
        if (!json.rule.isNullOrEmpty()) json.rule else RuleDefaults.TYPE_DEFAULT
    ).lowercase()
    val customRules: Map<String, CustomRule>
    val classes: List<String>

    init {
        val map = linkedMapOf<String, CustomRule>()
        val classList = mutableListOf<String>()

        if (type == RuleDefaults.TYPE_CUSTOM && json.customRules != null) {
            for (item in json.customRules) {
                val key = (
                    if (!item.keyword.isNullOrEmpty()) item.keyword else RuleDefaults.DEFAULT_KEYWORD
                ).lowercase()
                val cls = (
                    if (!item.className.isNullOrEmpty()) item.className else RuleDefaults.DEFAULT_CLASS
                ).lowercase()
                val action = (
                    if (!item.action.isNullOrEmpty()) item.action else RuleDefaults.ACTION_CLICK
                ).lowercase()

                val customRule = CustomRule.create(key, cls, action)
                map[customRule.id] = customRule
                if (!classList.contains(cls)) {
                    classList.add(cls)
                }
            }
        }

        customRules = map
        classes = classList
    }

    override fun toString(): String {
        val sb = StringBuilder("type: $type")
        if (type == RuleDefaults.TYPE_DEFAULT) {
            sb.append(", keyword: ${RuleDefaults.DEFAULT_KEYWORD}")
        }
        if (customRules.isNotEmpty()) {
            sb.append(", custom rule:")
            for (cr in customRules.values) {
                sb.append(" [keyword: ${cr.keyword}, className: ${cr.className}, action: ${cr.action}]")
            }
        }
        return sb.toString()
    }
}
