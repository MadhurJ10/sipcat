# SipCat 🐱💧 — Android Water Reminder App (Build Specification)

> Working title: **SipCat**. Package: `app.sipcat`. The owner may rename it; keep the name in ONE place (`strings.xml` → `app_name`) and the package in Gradle.

## 0. Read this first (instructions for the AI agent)

1. Read `AGENTS.md` (working rules + how to resume) and `PROGRESS.md` (task list + log) BEFORE doing anything.
2. Build the app by completing tasks in `PROGRESS.md` **in order**, one at a time.
3. This file is the single source of truth for WHAT to build. If something is unclear, choose the simplest option that satisfies the constraints in section 2, and record the decision in `PROGRESS.md` under "Decisions".
4. All art, fonts and message data already exist in `assets/` (see section 5). **Do not generate or download other images or fonts.**

## 1. What we are building

A cute, tiny, **fully offline** Android app that reminds one specific person to drink water. It is a personal gift, so it must feel warm and playful, not clinical.

Core loop:
1. She sets her wake/sleep time, daily goal, and how often to be reminded.
2. The app sends a cute notification at the right times.
3. She taps **"Drank it 💧"** (on the notification or in the app).
4. A cat mascot reacts, a cheerful message appears, progress fills up, streaks grow.

## 2. Hard constraints (non-negotiable)

The target phone is a **Vivo phone with 4 GB RAM that is already laggy**. The app must be very light.

| Constraint | Rule |
|---|---|
| Backend | **None.** No server, no accounts, no analytics, no Firebase, no ads. |
| Network | **Do NOT declare the `INTERNET` permission.** The app never touches the network. |
| Background work | **No foreground service, no WorkManager periodic jobs, no persistent background process.** Use `AlarmManager` exact alarms only; the system wakes the app only when a reminder fires. |
| Dependencies | Only AndroidX core, Activity-Compose, Compose BOM (ui, foundation, material3, ui-tooling-preview), Lifecycle ViewModel/Runtime-Compose. **No** Lottie, Coil/Glide, Room, Hilt/Dagger/Koin, Retrofit, Navigation-Compose, Accompanist, Gson/Moshi. |
| Storage | `SharedPreferences` only (tiny data). JSON parsed with built-in `org.json`. |
| Size | Release APK target **under 5 MB**. |
| Memory / speed | Idle RAM target under ~80 MB, cold start under ~1 s on a low-end device. No infinite animations; animations are short and one-shot. |
| Images | Only the supplied vector drawables. No raster images at all (the launcher icon is vector/adaptive). |
| Language/UI | Kotlin, Jetpack Compose, Material 3, single `MainActivity`. |

## 3. Tech setup

- Language: **Kotlin**, UI: **Jetpack Compose + Material 3**, build: **Gradle Kotlin DSL** with a version catalog (`libs.versions.toml`).
- Use the **latest stable** Android Gradle Plugin, Kotlin, and Compose BOM at build time (verify they are compatible with each other).
- `minSdk = 26`, `targetSdk` and `compileSdk` = latest stable API level.
- Release build: `isMinifyEnabled = true`, `isShrinkResources = true`, language filter English only (`androidResources { localeFilters += "en" }`).
- Release signing: this app is sideloaded, not published. Sign the release build with the **debug keystore** so `assembleRelease` produces an installable APK.
- Light + dark theme, following the system setting.
- Orientation: portrait only.

### 3.1 Project structure

```
app/src/main/
  AndroidManifest.xml
  assets/
    messages.json            (from assets/data/)
    love_notes.json          (from assets/data/)
  java/app/sipcat/
    MainActivity.kt
    SipCatApp.kt             (Application: creates notification channel)
    data/
      Prefs.kt               (SharedPreferences wrapper: settings + daily counts)
      Models.kt              (Settings, ReminderMode, Mood)
      Streaks.kt             (pure streak + weekly helpers)
    messages/
      MessageRepo.kt         (loads JSON, picks messages, no-repeat, {name} replace)
    reminders/
      ReminderTimes.kt       (PURE function: next reminder time)
      Scheduler.kt           (AlarmManager wrapper)
      ReminderReceiver.kt
      DrankReceiver.kt
      SnoozeReceiver.kt
      BootReceiver.kt
      Notifier.kt            (channel + notification builder)
    ui/
      theme/ (Color.kt, Type.kt, Theme.kt)
      onboarding/OnboardingScreen.kt
      home/HomeScreen.kt, WaterGlass.kt, Confetti.kt
      week/WeekScreen.kt
      settings/SettingsScreen.kt
      permissions/PermissionsScreen.kt
      components/ (CatImage.kt, BottomBar.kt)
    widget/ (optional, task T16)
  res/
    drawable/   (from assets/drawable/)
    font/       (from assets/font/)
    mipmap-anydpi-v26/ic_launcher.xml, ic_launcher_round.xml
    values/ strings.xml, colors.xml
app/src/test/java/app/sipcat/ ...  (unit tests for pure logic only)
```

## 4. Visual design

**Vibe:** soft, pastel, rounded, cozy. Everything has big rounded corners (24 dp cards, fully rounded buttons).

Palette (light):

| Role | Hex |
|---|---|
| Background | `#FFF7F2` (cream) |
| Surface / cards | `#FFFFFF` |
| Primary (buttons) | `#FF8FAB` (cute pink) |
| On primary | `#FFFFFF` |
| Secondary (water) | `#7CC8F5` (sky blue) |
| Accent | `#FFD6A5` (peach) |
| Text | `#5A3E36` (cocoa) |
| Muted text | `#9C8279` |

Palette (dark): background `#1F1A24`, surface `#2A2330`, primary `#FF9DB8`, water `#5BB4E5`, text `#F5E9E4`, muted `#B9A7A0`.

Typography: **Quicksand** (variable font in `res/font/quicksand_variable.ttf`). Load it with `FontFamily(Font(R.font.quicksand_variable, weight = ..., variationSettings = FontVariation.Settings(FontVariation.weight(...))))` for weights 400/500/600/700. Use it for ALL text.

Emoji are allowed in message text (system emoji font). Do not add emoji-image assets.

## 5. Assets (already provided in `assets/`)

Copy them as follows (task T02). Do not edit the cat artwork unless a build error requires it.

| Source | Destination |
|---|---|
| `assets/drawable/*.xml` | `app/src/main/res/drawable/` |
| `assets/font/quicksand_variable.ttf` | `app/src/main/res/font/quicksand_variable.ttf` |
| `assets/font/quicksand_OFL.txt` | keep in repo root as `LICENSES/quicksand_OFL.txt` |
| `assets/data/messages.json`, `love_notes.json` | `app/src/main/assets/` |
| `assets/previews/*.png` | NOT for the app. Reference only, to see what the cats should look like. |

Drawables supplied:
- `cat_happy`, `cat_sleepy`, `cat_cheer`, `cat_thirsty` : cat mascot moods (vector, 200×200 viewport).
- `ic_drop` : small colored water drop.
- `ic_stat_drop` : white monochrome drop for the notification status bar icon.
- `ic_launcher_foreground` + `ic_launcher_background` : adaptive icon parts. Create `mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` as `<adaptive-icon>` using them.

## 6. Features

### 6.1 Onboarding (first launch only, 4 short steps, one screen each)

1. **Welcome** — cat (happy), text "Hi! I'm your water buddy 🐱", field for her **name** (used in messages as `{name}`; optional, default "friend").
2. **Day** — wake-up time and sleep time (time pickers; defaults 08:00 and 23:00).
3. **Goal** — daily goal in glasses (stepper, 4–16, default 8). One glass = one tap, no millilitres anywhere.
4. **Reminders** — choose mode:
   - **Every X** (options: 30, 45, 60, 90, 120 minutes; default 90): reminders from wake time, every X minutes, until sleep time.
   - **Custom times**: she picks any number of specific times (add/remove chips).
5. Then go to the **Permissions screen** (6.7), then Home.

Settings are saved to `SharedPreferences`; the scheduler is started when onboarding completes.

### 6.2 Home screen

Top to bottom:
- Greeting line (time-of-day message from `morning` pool in morning, otherwise a short "Hi {name} 💗").
- **Cat** (large, ~160 dp). Mood changes per 6.5. Tapping the cat: a small bounce (one-shot scale animation) and shows a random `tap_cat` message in a speech-bubble card under it. 10% of taps show a love note instead (6.6).
- **Water glass** drawn with Compose `Canvas` (rounded glass outline, blue fill rising to `count/goal`, smooth one-shot animation with `animateFloatAsState`). A static (non-animated) little wave line on the water surface is fine. Under it: `3 / 8 glasses`.
- Big pink pill button: **"I drank water 💧"**. On tap: count + 1, cat shows `cheer` for ~2 s then returns to its mood, a message from the `drank` pool appears, light haptic feedback. Also an "undo" small text button for 5 seconds after tapping (mistaps happen).
- Small cards: **Next reminder** (e.g. "Next sip at 3:30 PM") and **Streak** ("🔥 4 day streak").
- Bottom navigation: Home · Week · Settings (a simple `when(selectedTab)`, no navigation library).

### 6.3 Reaching the daily goal

When count reaches goal for the first time that day: cat → `cheer`, confetti burst (6.4), message from `goal_reached`, and one love note shown in a card. Further drinks after the goal are still counted (shown as e.g. `9 / 8`), no extra confetti.

### 6.4 Confetti

One-shot Canvas effect, ~40 particles (pink, blue, yellow, small hearts), runs ~1.5 s, then removed from composition. No libraries.

### 6.5 Cat mood logic (pure function, unit-tested)

`fun moodFor(now, wake, sleep, count, goal, justDrankUntil): Mood`

Priority order:
1. `justDrankUntil` is in the future → `CHEER`.
2. `count >= goal` → `CHEER`.
3. `now` is before wake time or after sleep time → `SLEEPY`.
4. Expected count = `goal * (elapsedActiveMinutes / totalActiveMinutes)`. If `count <= expected - 2` → `THIRSTY`.
5. Otherwise → `HAPPY`.

`Mood` maps to drawables `cat_cheer / cat_sleepy / cat_thirsty / cat_happy`.

### 6.6 Messages and love notes

- Pools are in `messages.json`; categories: `reminder, morning, night, drank, goal_reached, behind, snooze, tap_cat`.
- `MessageRepo.pick(category)` returns a random message, **never the same as the last one from that category**, with `{name}` replaced. Load JSON once, lazily.
- Notification body: use `morning` pool for the first reminder of the day, `night` for the last one, `behind` when mood would be THIRSTY, otherwise `reminder`.
- **Love notes** (`love_notes.json`): personal notes written by the app's owner. Show one: (a) when the goal is reached, (b) on 10% of cat taps, (c) in every 7th reminder notification body. Keep a persisted counter for (c).
- **Safety rule:** ignore any love note whose text starts with `REPLACE ME` (placeholders must never reach the user). If all notes are placeholders, silently show regular messages instead.

### 6.7 Permissions and "keep reminders alive" screen

Shown after onboarding and reachable from Settings. Friendly step-by-step cards, each with a status check and a button:

1. **Notifications** — runtime `POST_NOTIFICATIONS` (Android 13+). Skip the card on older versions.
2. **Exact alarms** — on Android 12+ check `AlarmManager.canScheduleExactAlarms()`; if false, open `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM` for the package.
3. **Battery** — "Allow SipCat to run without battery restrictions." Use `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` for the package.
4. **Vivo / aggressive phones** — a help card (not an automated check) explaining: *"Some phones stop reminders from ringing. Please: (a) open Settings → Battery → Background power consumption (or High background power consumption) and allow SipCat; (b) turn on Auto-start / Autostart for SipCat; (c) in the recent apps screen, lock SipCat so it isn't cleared."* Include a button **"Open app settings"** (`ACTION_APPLICATION_DETAILS_SETTINGS`). Menu names differ by Funtouch/OriginOS version, so phrase generally.
5. A **"Send test reminder"** button that posts a notification immediately.

Re-check statuses in `onResume` so ticks update when she returns from system settings.

### 6.8 Week screen

- Seven cute bars (Mon–Sun or last 7 days) drawn with Canvas/Boxes, each filled to `count/goal`, capped visually at 100%; a tiny paw/heart marker on days the goal was hit.
- Text: "This week: 5 of 7 days 🎉" and current streak and best streak.
- Cat mood `happy` at the top with one summary message (from `drank` pool).

### 6.9 Settings screen

- Name, wake time, sleep time, daily goal, reminder mode (every-X or custom times), snooze length (5/10/15 min, default 10).
- Toggles: **Stop reminders once goal is reached today** (default on), **Vibrate** (default on).
- Buttons: Permissions & battery help, Send test reminder, "Reset today's count" (with confirm dialog).
- Any change that affects timing immediately reschedules (call `Scheduler.rescheduleAll()`).

## 7. Reminder engine (most important part — build it carefully)

### 7.1 Pure time logic

`ReminderTimes.kt` — pure Kotlin, no Android classes, fully unit-tested:

`fun nextReminder(after: ZonedDateTime, settings: Settings): ZonedDateTime`

- Every-X mode: slots are `wake + k*X` while slot `<= sleep`. Return the first slot strictly after `after` today, else tomorrow's first slot (`wake`).
- Custom mode: the sorted list of her times; first one after `after`, else tomorrow's first.
- Handle sleep time earlier than wake time (e.g. a night owl: wake 12:00, sleep 02:00 → active window crosses midnight).
- Handle DST/timezone via `ZonedDateTime` and the device's default zone.
- Provide `isFirstOfDay(slot)` and `isLastOfDay(slot)` helpers for message choice.

### 7.2 Scheduling

- `Scheduler.scheduleNext()` computes `nextReminder(now, settings)` and sets **one** alarm: `AlarmManager.setExactAndAllowWhileIdle(RTC_WAKEUP, millis, pendingIntent)`.
  - If exact alarms are not permitted (API 31+, `canScheduleExactAlarms() == false`), fall back to `setAndAllowWhileIdle` (inexact) so something still fires.
  - `PendingIntent`: `FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT`, fixed request code for the main chain; a different request code for snooze alarms.
- **Chain pattern:** `ReminderReceiver.onReceive` → (maybe) post notification → call `scheduleNext()`. Only one main alarm exists at a time.
- If "stop reminders once goal reached" is on and today's goal is met, `ReminderReceiver` skips posting and schedules the first reminder of tomorrow.
- `BootReceiver` listens for `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED` and calls `scheduleNext()` (only if onboarding is complete).
- Receivers must be fast (no heavy work, no coroutines needed since prefs are synchronous). They run when the app process is cold.

### 7.3 Notification

- Channel id `reminders`, name "Water reminders", `IMPORTANCE_HIGH`, vibration on (respecting the setting), default sound. Create in `SipCatApp.onCreate`.
- Content: title = cat-flavored short title (e.g. "Sip time! 💧"), body = message per 6.6.
- Small icon: `ic_stat_drop`. **Large icon: the cat bitmap** rendered from the matching mood vector drawable at ~96×96 px (`Drawable.toBitmap`).
- `setAutoCancel(true)`, `setTimeoutAfter(30 min)`, tapping opens `MainActivity`.
- **Actions:**
  - **"Drank it 💧"** → `DrankReceiver`: count + 1, cancel the notification, show a short `Toast` with a `drank` pool message.
  - **"Snooze 10 min"** (duration from settings) → `SnoozeReceiver`: cancel notification, set a one-off exact alarm at `now + snooze` using the snooze request code. A snooze alarm posts the same kind of notification but does **not** call `scheduleNext()` (the main chain is unaffected).
- Tapping the "Drank" action must work without opening the app.

## 8. Data model (SharedPreferences, file `sipcat_prefs`)

| Key | Type | Notes |
|---|---|---|
| `onboarded` | Boolean | |
| `name` | String | default "friend" |
| `wake_min`, `sleep_min` | Int | minutes since midnight |
| `goal` | Int | glasses, 4–16 |
| `mode` | String | `EVERY` or `CUSTOM` |
| `every_min` | Int | 30/45/60/90/120 |
| `custom_times` | String | comma-separated minutes since midnight |
| `snooze_min` | Int | default 10 |
| `stop_at_goal` | Boolean | default true |
| `vibrate` | Boolean | default true |
| `count_YYYY-MM-DD` | Int | glasses on that date (local date) |
| `goal_hit_YYYY-MM-DD` | Boolean | for streaks even if goal later changes |
| `last_msg_<category>` | Int | index of last shown message |
| `reminder_counter` | Int | for the every-7th love note |

Streak = consecutive days (ending today if today is met, otherwise ending yesterday) with `goal_hit_...` true. Prune entries older than 120 days on app start.

## 9. Manifest essentials

Permissions: `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. **No `INTERNET`.**
Receivers: `ReminderReceiver`, `DrankReceiver`, `SnoozeReceiver` (not exported), `BootReceiver` (exported = true only because of system broadcasts; intent filters for the four actions in 7.2).
Activity: `MainActivity`, portrait, `singleTop`.
Set `android:allowBackup="false"`.

## 10. Unit tests (pure logic only, keep it small)

- `ReminderTimesTest`: every-X, custom times, after-sleep rollover, midnight-crossing window, DST day.
- `StreaksTest`: streak with gap, today met vs not met.
- `MoodTest`: each priority rule.
- `MessageRepoTest`: never repeats consecutively, `{name}` replaced, placeholder love notes filtered.

No instrumented/UI tests required.

## 11. Optional: home-screen widget (task T16, only after everything else works)

Classic `AppWidgetProvider` + `RemoteViews` (NOT Glance, to avoid extra dependencies). 2×2: cat mood image, `3/8` text, one button **"💧 I drank"** that fires `DrankReceiver` and refreshes the widget. Update the widget when count changes. Verify that the vector drawable renders in `RemoteViews`; if not on the target API, skip the widget and note it in `PROGRESS.md`.

## 12. Definition of done (whole project)

- [ ] `./gradlew assembleRelease` succeeds; APK under ~5 MB.
- [ ] No `INTERNET` permission in the merged manifest (`./gradlew :app:processReleaseManifest` and inspect).
- [ ] Reminders fire on time with the app closed and the screen off, including after a phone restart (test on an emulator with `adb shell cmd alarm` / by setting a 2-minute interval).
- [ ] "Drank it" from the notification updates the count without opening the app.
- [ ] Cat mood changes correctly; goal celebration works; streak and week screens match the stored data.
- [ ] Light and dark themes both look right. All text uses Quicksand.
- [ ] No placeholder (`REPLACE ME`) love note can ever be displayed.
- [ ] All unit tests pass. `README.md` explains how to sideload the APK.

## 13. Out of scope (do NOT build)

Accounts, cloud sync, sharing, ads, analytics, AI/LLM features, weather, water amounts in ml, iOS, Wear OS, localization, in-app purchases.
