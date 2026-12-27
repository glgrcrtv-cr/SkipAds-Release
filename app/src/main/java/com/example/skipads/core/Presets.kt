package com.example.skipads.core

import android.content.Context

data class SimulationScenario(
    val id: String,
    val label: String,
    val packageName: String,
    val className: String,
    val windowId: Int,
    val eventType: String,
    val delayedAppearanceMs: Int,
    val screenTitle: String,
    val screenSubtitle: String,
    val nodes: List<AccessibilityNode>,
)

object Presets {
    fun readBundledRulesJson(context: Context): String {
        return context.assets.open(SkipAdsConstants.BUNDLED_RULES_ASSET).bufferedReader().use {
            it.readText()
        }
    }

    val SAMPLE_SCENARIOS: List<SimulationScenario> = listOf(
        SimulationScenario(
            id = "netease-splash",
            label = "Anuncio inicio NetEase CloudMusic",
            packageName = "com.netease.cloudmusic",
            className = "com.netease.cloudmusic.activity.LoadingAdActivity",
            windowId = 101,
            eventType = "TYPE_WINDOW_STATE_CHANGED",
            delayedAppearanceMs = 0,
            screenTitle = "NetEase CloudMusic",
            screenSubtitle = "Promoción de inicio (5s)",
            nodes = listOf(
                AccessibilityNode(
                    id = "tv_ad_banner",
                    text = "Banner publicitario de marca",
                    clickable = false,
                    bounds = NodeBounds(left = 24, top = 120, right = 336, bottom = 480),
                ),
                AccessibilityNode(
                    id = "btn_skip_ad",
                    text = "跳过 4s",
                    clickable = true,
                    bounds = NodeBounds(left = 256, top = 36, right = 340, bottom = 72),
                ),
            ),
        ),
        SimulationScenario(
            id = "smzdm-update-dialog",
            label = "Diálogo de actualización SMZDM",
            packageName = "com.smzdm.client.android",
            className = "android.app.Dialog",
            windowId = 204,
            eventType = "TYPE_WINDOW_STATE_CHANGED",
            delayedAppearanceMs = 0,
            screenTitle = "什么值得买",
            screenSubtitle = "Aviso de actualización 10.8.2",
            nodes = listOf(
                AccessibilityNode(
                    id = "dialog_title",
                    text = "发现新版客户端，立即体验全新界面",
                    clickable = false,
                    bounds = NodeBounds(left = 48, top = 200, right = 312, bottom = 260),
                ),
                AccessibilityNode(
                    id = "btn_update_now",
                    text = "马上更新",
                    clickable = true,
                    bounds = NodeBounds(left = 72, top = 320, right = 288, bottom = 368),
                ),
            ),
        ),
        SimulationScenario(
            id = "meituan-delayed-splash",
            label = "Anuncio con retraso Meituan (reintentos)",
            packageName = "com.sankuai.meituan.takeoutnew",
            className = "com.sankuai.meituan.takeoutnew.ui.page.boot.SplashAdActivity",
            windowId = 309,
            eventType = "TYPE_WINDOW_STATE_CHANGED",
            delayedAppearanceMs = 800,
            screenTitle = "美团外卖",
            screenSubtitle = "El botón aparece tras 800ms",
            nodes = listOf(
                AccessibilityNode(
                    id = "ad_container",
                    text = "Cupón de comida de fin de semana",
                    clickable = false,
                    bounds = NodeBounds(left = 24, top = 140, right = 336, bottom = 460),
                ),
                AccessibilityNode(
                    id = "skip_label",
                    text = "跳过广告",
                    clickable = false,
                    bounds = NodeBounds(left = 248, top = 38, right = 340, bottom = 70),
                ),
            ),
        ),
        SimulationScenario(
            id = "bili-splash",
            label = "Anuncio inicio Bilibili",
            packageName = "tv.danmaku.bili",
            className = "tv.danmaku.bili.MainActivityV2",
            windowId = 412,
            eventType = "TYPE_WINDOW_STATE_CHANGED",
            delayedAppearanceMs = 0,
            screenTitle = "哔哩哔哩",
            screenSubtitle = "Anuncio de pantalla de inicio",
            nodes = listOf(
                AccessibilityNode(
                    id = "bili_skip",
                    text = "跳过 3",
                    clickable = true,
                    bounds = NodeBounds(left = 256, top = 36, right = 340, bottom = 72),
                ),
            ),
        ),
    )

    const val SCHEMA_EXAMPLE_JSON: String = """[
  { "package": "com.test.app1", "rule": "default" },
  {
    "package": "com.test.app2",
    "rule": "custom",
    "custom_rules": [
      { "keyword": "以后再说", "class": "com.test.app2.MainActivity", "action": "click" },
      { "keyword": "马上更新", "action": "back" }
    ]
  }
]"""
}
