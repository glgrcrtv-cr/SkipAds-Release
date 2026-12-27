# SkipAds

Native Android (Kotlin + Jetpack Compose) rewrite of the SkipAds ad-skipping rule manager and accessibility matching engine simulator.

## Features

- **Overview**: Import JSON rule files using Android's document picker (`OpenDocument`), load the bundled `app_rules.json` preset from assets, edit and validate raw JSON inline, export configurations (`CreateDocument`), and toggle Accessibility Service authorization with `SharedPreferences` persistence.
- **Rule Table**: Search and filter managed packages (`All`, `custom`, `default`), inspect deterministic MD5 rule IDs (`md5(keyword|class|action)`), add or append rules, and remove package entries.
- **Simulator**: Test the ported coroutine-based `SkipAdsServiceEngine` (`windowId` deduplication, `200ms × 15` retry polling, `click`, bounding-box gesture tap coordinates, and `GLOBAL_ACTION_BACK`) against four preset app scenarios with editable accessibility nodes and a live color-coded trace console.
- **Rule Schema**: Reference tables for `package`, `rule`, `custom_rules`, `keyword`, `class`, and `action`, plus a copyable JSON example.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Coroutines & StateFlow (`ViewModel`)
- Kotlinx Serialization (JSON codec)
- Adaptive `NavigationBar` / `NavigationRail` layout with bundled Plus Jakarta Sans and JetBrains Mono fonts
- Zero extra permissions (uses Storage Access Framework document pickers)
