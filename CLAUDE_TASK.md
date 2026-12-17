# Pho Thu Taw Native — Fix remaining CI compile errors

You are in /var/minis/workspace/pho-thu-taw-native (Android Kotlin Compose app).
Sandbox CANNOT run Java/Gradle (kernel W^X blocks JIT) — do NOT try local builds.
GitHub Actions (assembleDebug) is the only compile check; main agent pushes + reads logs.
Your job: make :app:compileDebugKotlin pass by fixing source errors ONLY.

## Sources of truth (read first, do not guess)
- Web UI reference (read-only): /var/minis/workspace/pho-thu-taw/user.html
  mixCard/singleCard/lineBadge/ouBadge/fmtPrice + CSS .leagueHead/.mbox/.mtime/.mgrid/.mcell/.mou/.mouBadge/.sbox/.sleagueStrip/.stimeStrip/.srow/.scell/.sou/.bigPill/.bigSectionHead/.top/.marqueeBar/.balance/.menuGrid/.tile/.bottomBar/.goBtn
- Current native code: app/src/main/java/com/phothutaw/nativeapp/MainActivity.kt (~1775 lines),
  data/model/Models.kt, data/api/PhoThuTawApi.kt, data/store/TokenStore.kt,
  PhoThuTawApplication.kt, app/build.gradle.kts, build.gradle.kts
- Last CI run that failed: 49534157170 (45 errors). Main agent already partially fixed:
  MenuTile inserted, FilterChipDefaults.filterChipColors, drawLine import added,
  border/drawBehind imports, isSelected capture. VERIFY current file state before editing
  (file may already contain some fixes — do not duplicate).

## Known error classes to hunt (from run 49534157170 + subsequent runs)
1. Bad imports: androidx.compose.foundation.lazy.item (does not exist — remove),
   androidx.compose.foundation.layout.weight (internal — remove; weight comes from RowScope/ColumnScope),
   androidx.compose.foundation.layout.horizontalScroll (correct: androidx.compose.foundation.horizontalScroll),
   missing androidx.compose.foundation.border, androidx.compose.ui.draw.drawBehind.
   drawLine inside drawBehind lambda: call drawLine(...) directly (DrawScope receiver), Offset from
   androidx.compose.ui.geometry.Offset, size is DrawScope.size property (not size() function).
2. FilterChipDefaults.colors -> filterChipColors (Material3 1.3.0).
3. MenuTile unresolved — ensure exactly one definition, signature matches all call sites.
4. 'match' unresolved in isSelected lambda inside LazyColumn items — inspect nesting; capture matchId val before lambda if needed.
5. 'return' prohibited in lambdas (return@onPlaceBet etc.) — replace with if/else, no return@ anywhere (rg verify).
6. weight used outside Row/Column scope (e.g. Modifier.weight inside Card/Box) — restructure: weight only as direct child of Row/Column.
7. Any remaining: unresolved references, type mismatches, missing ExperimentalMaterial3Api opt-in
   (prefer avoiding experimental APIs; if FilterChip/ExposedDropdown truly needs opt-in in 1.3.0,
   add @OptIn(ExperimentalMaterial3Api::class) on that composable only).

## Hard constraints (do not undo main agent fixes)
- app/build.gradle.kts already has: org.jetbrains.kotlin.plugin.serialization + org.jetbrains.kotlin.plugin.compose
  plugins, buildFeatures { buildConfig = true; compose = true }, ndk abiFilters arm64-v8a, NO splits block,
  signingConfigs getByName("debug") default, release via env vars. Root build.gradle.kts declares
  compose plugin apply false. DO NOT revert any of this.
- ApiConfig.BASE_URL = https://pho-thu-taw.onrender.com/ — keep.
- NO WebView anywhere (rg -in webview empty). NO Icons.* (material-icons not in deps).
  NO hardcoded secrets. NO `??` operator. NO custom getter vals in composables.
- Visual fidelity is already done (mbox/sbox colors+sizes copied from web) — do NOT redesign;
  only fix compile + keep visuals. Do not delete screens (Login/History/Wallet/Results/Rules).
- BetCalculator rules unchanged: hkToDec(p>=0)=1+p/100, p<0=1+100/|p|; Mix 15%; Single big 5%/small 3%; Pla 1±pla/100.
  Match.odds IS displayed handicap directly (never /2). Badge only on giving side.

## Verification you CAN do locally (no Java)
- rg scans: webview empty, Icons. empty, return@ empty, ?? empty (as operator), MenuTile def count == 1.
- Read every edited region back (file_read) to confirm braces balanced.
- List changed files + line counts.

## Deliverable
Burmese summary (short): errors fixed grouped by file with line refs, verification rg outputs,
and explicit note that CI is the verifier (main agent pushes via GitHub API and triggers build).
If anything remains unfixed, list exact remaining errors — do not claim success without CI.
