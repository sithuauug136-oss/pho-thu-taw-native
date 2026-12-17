# Pho Thu Taw Native — Make UI pixel-identical to Web (verified live)

You are in /var/minis/workspace/pho-thu-taw-native (Kotlin Compose, NO WebView).
Sandbox cannot run Java/Gradle (kernel W^X) — CI assembleDebug is the only compile check.
Main agent pushes via GitHub API and reads CI logs. Fix compile errors ONLY where needed;
do not redesign beyond matching the web exactly as specified below.

## LIVE WEB FACTS (verified 2026-12-15 on https://pho-thu-taw.onrender.com/user.html, ptt0001 login)
- Home tiles (6): မောင်း/ပွဲများစွာ ပေါင်းလောင်းရန် ⚽️ | ဘော်ဒီ/ဂိုးပေါင်း/တစ်ပွဲချင်း လောင်းရန် 🏆 |
  လောင်းထားသောပွဲစဉ်များ 🕐 | ပွဲစဉ်ဟောင်းများ / ရလဒ်များ 📅 | ငွေစာရင်း 💰 | စည်းကမ်းသတ်မှတ်ချက်များ 📜
- Balance: "50,000 Ks" big + "လက်ကျန်ငွေ" small under it (web .balGrid: value on top, label below).
- Mix view: title "မောင်း" left + Refresh button right (white pill, red text "↻ Refresh"),
  league select FULL-WIDTH white rounded dropdown ("လိဂ်အားလုံး" + chevron), then section head
  "🏆 ပွဲကြီး (4 ပွဲ)" + gradient bar, then cards. 41 Mix cards live.
- Mix card (mbox, big): leagueHead grey #C7CCD1 (★ green + league name + yellow pill "ပွဲကြီး"),
  mbox bg rgb(16,24,40)=#101828 (big) / normal #9AA0A6, mtime strip bg rgb(29,41,57)=#1D2939
  text rgb(208,213,221)=#D0D5DD for big (⚠️ web big mtime text is #D0D5DD, NOT gold — match computed style),
  text "ပွဲချိန် : 16-12-2026 02:15" (DD-MM-YYYY HH:MM).
  Cells bg rgb(29,41,57)=#1D2939 (big). Examples live:
    "Alvechurch  1 -55" | "Leighton Town" (badge ONLY on giving side, plain text)
    "Real Bedford  1 +25" | "Kettering Town"
    "Stourbridge" | "Anstey Nomads  = -100" (odds 0 -> "= -100" on AWAY/giving side)
  OU row: "Over" | middle badge "3 -20" / "4 +60" / "3 -5" (amber text) | "Under".
- Single view: sbox cards, sleagueStrip INSIDE top of sbox (★ + league + ပွဲကြီး pill),
  same colors. 41 Single cards live. Same badge examples.
- Bottom bar ALWAYS visible in app views: dark gradient, left slipInfo "မောင်း: 0/2",
  center stake input placeholder "လောင်းငွေ", right red pill button "လောင်းမည်",
  below slipSummary "ပွဲများကို ရွေးပါ (အနည်းဆုံး ၂ ပွဲ)".

## Web source (read first, copy values exactly)
- /var/minis/workspace/pho-thu-taw/user.html — mixCard(), singleCard(), lineBadge(), ouBadge(), fmtPrice(),
  renderMix/renderSingle/renderBigSection(), CSS: .top/.toprow/.iconBtn/.logoBig/.brandStack,
  .marqueeBar/.marqueeTrack, .balance/.balGrid, .menuGrid/.tile, .leagueHead/.mbox/.mtime/.mgrid/.mcell/
  .mcell.sel/.oddsTxt/.mou/.mouBadge/.sbox/.sleagueStrip/.stimeStrip/.srow/.scell/.sou/.souBadge,
  .bigPill/.bigSectionHead, .bottomBar/.bottomInner/.goBtn/#slipSummary, view-home/view-mix/view-single HTML.
- Badge format EXACT: fmtPrice(p)= (p>=0?"+":"")+p. lineBadge: odds==0 -> "= "+fmtPrice(price);
  odds>0 -> odds+" "+fmtPrice(price); odds<0 -> fmtPrice(price) ONLY.
  ouBadge: goalTotal+" "+fmtPrice(goalTotalPrice). Odds field IS displayed handicap (never /2).
- Time format: web fmtTime -> "DD-MM-YYYY HH:MM" (e.g. 16-12-2026 02:15). Implement fmtTime(iso) in Kotlin.

## Native structure to implement/fix (MainActivity.kt is ~1775 lines, already rewritten once)
Keep existing screens/navigation/imports that compile. Correct ONLY deviations from web:
1. TopBar: red gradient #E11D2E->#C8102E, ☰ + pho_logo 46dp circle + "Pho Thu Taw" / "စိတ်ချရွှင်ပျော် ဖိုးသူတော်".
2. MarqueeBar: exact web marquee text, red gradient, 2-line static is OK for test build.
3. BalanceCard: value ON TOP ("50,000 Ks" 18sp ExtraBold tabnum), label "လက်ကျန်ငွေ" BELOW (11.5sp #667085).
   Fetch credit from GET /api/me with Bearer token (login token); fallback 0. NEVER crash.
4. MenuGrid: 6 tiles above, 2 columns, white/88 bg, #FEE4E2 border, radius 22dp, icon 28sp,
   title 16sp ExtraBold, sub 11.5sp #667085. Taps: Mix/Single -> matches view; History/Results/Wallet/Rules -> screens.
5. Matches views (SEPARATE Mix and Single like web, NOT tabs-inside-cards):
   - Header row: title left ("မောင်း" / "ဘော်ဒီ/ဂိုးပေါင်း") + Refresh pill right (white bg, red border/text).
     Refresh refetches /api555; show toast text "ဆာဗာအပ်ဒိတ်လုပ်ပြီးပါပြီ" (simple state Text, auto-hide OK).
   - League filter: FULL-WIDTH dropdown look. SAFEST Compose: full-width white rounded Box
     (radius 14dp, border #E4E7EC) showing selected league or "လိဂ်အားလုံး" + "⌄" at right;
     tapping cycles/opens a simple list dialog or horizontal chips row below it. Implementation:
     chips row (horizontalScroll) is acceptable ONLY if the full-width box showing current selection is ALSO present.
     Options order = web buildLeagueOptions: "" (လိဂ်အားလုံး) + TOP_LEAGUES present + remaining sorted.
     TOP_LEAGUES = Premier League, La Liga, Serie A, Bundesliga, Ligue 1, Champions League, Europa League,
     USA Major League Soccer, Argentine Division 1, Liga Portugal 1, Switzerland Super League,
     German Bundesliga 2, Italy Serie A.
   - Big-first sections with heads "🏆 ပွဲကြီး (N ပွဲ)" + gradient bar, "ပွဲသေး (N ပွဲ)" + bar (web renderBigSection).
     big = match.big (Models toMatch: big = !highTax — VERIFY, fix if wrong).
   - MixMatchCard: leagueHead OUTSIDE above, then mbox: mtime strip, HDP row (2 equal cells),
     OU row (Over cell | middle badge box min 52dp | Under cell).
   - SingleMatchCard: sbox with sleagueStrip INSIDE at top, stimeStrip, srow 2 cells, sou row same as mou.
   - Cells: FULL-BLEED rectangles weight(1f) in Row, NO gaps, NO white cards, NO pill Buttons.
     Cell bg normal #7A828B / big #1D2939; selected #F79009. Text white 13.5sp SemiBold centered.
     Badge: PLAIN TEXT #FDE68A ExtraBold 13.5sp next to team name (NO green pill/box), giving side ONLY.
     OU middle badge: same cell bg, text #FDE68A ExtraBold, centered.
     Cell min height 38dp, padding 7dp x 8dp. Dividers: approximate with drawBehind thin lines
     ONLY if trivially safe (import androidx.compose.ui.draw.drawBehind; drawLine is DrawScope member — no import).
   - Time strip text EXACT: "ပွဲချိန် : " + fmtTime(startTime) (DD-MM-YYYY HH:MM). If startTime blank, use match.time.
6. BottomBar (ALWAYS visible once logged in, like web bottomBar): dark gradient #7F1D1D->#111827,
   row: slipInfo (Mix: "မောင်း: N/2", Single: "ဘော်ဒီ/ဂိုးပေါင်း") + stake input (white, radius 14dp,
   placeholder "လောင်းငွေ") + goBtn "လောင်းမည်" (red #D92D20 pill). Below: slipSummary (#FFE1E4 12sp):
   Mix empty -> "ပွဲများကို ရွေးပါ (အနည်းဆုံး ၂ ပွဲ)", Mix 1 pick -> needs-more text, Mix>=2 -> "အကောက် 15%",
   Single selected -> "<label> • အကောက် N%" (big 5% / small 3%), Single none -> pick prompt.
   Place bet: validate (Mix>=2, stake>0; Single: 1 pick, stake>0) -> confirm step optional ->
   success state text "လောင်းခြင်း အောင်မြင်ပါသည်။" + clear picks. Best-effort POST /api/push in try/catch
   ONLY if token present; NEVER crash offline.
7. LoginScreen: User Name / Password labels EXACT, button "ဝင်မည်", Remember me, pho_logo circle 76dp.
   Keep TokenStore try/catch guards (never crash on cold start). token ?: fallback (no !! crash).
8. History/Wallet/Results/Rules screens: keep functional, restyle headers to dark text on light bg. No white-card matches layout.

## Calc/API (do not change rules)
- hkToDec(p>=0)=1+p/100, p<0=1+100/|p|. Mix 15% straight. Single big 5%/small 3%. Pla 1±pla/100.
- Endpoints: GET api555, POST api/auth/login, GET api/me, POST api/push (Bearer). Base https://pho-thu-taw.onrender.com/
- ApiConfig unchanged. Models.kt/BetCalculator unchanged except toMatch big fix if needed.

## Compile safety (BOM 2024.09.00 / Material3 1.3.0 / Kotlin 2.0.0 — obey strictly)
- NO Icons.*, NO ExposedDropdownMenuBox, NO Scaffold/TopAppBar experimental, NO webview (rg empty).
- TabRow/Tab: selectedTabIndex + Tab(selected,onClick,text) only (no indicatorColor/dividerColor/onTabSelected).
- FilterChip colors: FilterChipDefaults.filterChipColors(...) (NOT .colors).
- OutlinedTextField colors: OutlinedTextFieldDefaults.colors(...) (NOT TextFieldDefaults.* in 1.3.0).
- weight ONLY as direct child of Row/Column scope (RowScope/ColumnScope receiver). Never Modifier.weight on Box outside scope; never internal weight import (androidx.compose.foundation.layout.weight does not exist — remove).
- horizontalScroll import = androidx.compose.foundation.horizontalScroll; rememberScrollState = androidx.compose.foundation.rememberScrollState.
- border import = androidx.compose.foundation.border. drawBehind import = androidx.compose.ui.draw.drawBehind;
  drawLine is DrawScope member (NO import). Offset = androidx.compose.ui.geometry.Offset. size = DrawScope.size property.
- clickable = androidx.compose.foundation.clickable. RoundedCornerShape = foundation.shape.RoundedCornerShape.
- LazyColumn item: androidx.compose.foundation.lazy.item import is WRONG — item() is LazyListScope member, NO import (remove bogus import).
- NO return@ in lambdas (use if/else). NO custom getter vals in @Composable (use if-expression). NO `??` (use ?:).
- BuildConfig: do NOT reference com.phothutaw.nativeapp.BuildConfig (generation may be off) — use if(true) logging in test build or omit condition.
- Imports must match usage exactly. After edits: rg -in webview (empty), rg "Icons\." (empty), rg "return@" (empty), rg "fun MenuTile" count==1.

## Deliverable (Burmese, short, evidence-first)
- Web values copied per component (1 line each).
- Files changed + line counts.
- rg verification outputs.
- Explicit note: CI is verifier; main agent pushes + triggers. List any leftover stubs (marquee static, single adjusted odds base fields, rules placeholder).
