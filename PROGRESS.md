# PROGRESS.md — SipCat build tracker

Agents: update this file as described in `AGENTS.md`. Only tick boxes, fill "In progress", and append to Decisions / Blockers / Log.

## In progress

```
Task: T16
Doing: Implemented the 2x2 AppWidgetProvider + RemoteViews widget with a rendered cat bitmap, count/goal text, and a drink button wired to DrankReceiver; count and settings changes refresh the widget.
Files touched: app/src/main/java/app/sipcat/widget/SipCatWidget.kt, app/src/main/res/layout/widget_sipcat.xml, app/src/main/res/xml/sipcat_widget_info.xml, app/src/main/res/drawable/widget_bg.xml, app/src/main/res/drawable/widget_button.xml, app/src/main/AndroidManifest.xml, app/src/main/java/app/sipcat/reminders/DrankReceiver.kt, app/src/main/java/app/sipcat/ui/home/HomeScreen.kt, app/src/main/java/app/sipcat/ui/settings/SettingsScreen.kt
Remaining: Install on a real Android phone and verify the widget renders its cat/count and its button increments the count.
Last failing command / error (if any): adb devices -l found no attached devices; on-device verification could not be run.
```

## Tasks (do in order)

Each task is sized to fit in one agent session. Commit after every step. A task is done only when its "Done when" is true AND `./gradlew assembleDebug` passes.

- [x] **T01 — Project scaffold.** `git init`, `.gitignore` (Android/Gradle/IDE), Gradle Kotlin DSL project with version catalog, app module `app.sipcat`, empty Compose `MainActivity` showing "Hello". Manifest with NO internet permission. Copy `SPEC.md`, `AGENTS.md`, `PROGRESS.md` into the repo root if not there.
  *Done when:* debug APK builds and the app launches showing the text. First commit made.

- [x] **T02 — Assets + theme.** Copy assets exactly as in SPEC section 5. Create `Color.kt`, `Type.kt` (Quicksand weights 400/500/600/700), `Theme.kt` (light + dark per SPEC section 4). Adaptive launcher icon (`mipmap-anydpi-v26`). A temporary debug screen shows all four cats and a sample text in each font weight.
  *Done when:* the four cats render correctly and text uses Quicksand in light and dark mode.

- [x] **T03 — Storage layer.** `Models.kt`, `Prefs.kt` per SPEC section 8 (settings, daily counts, goal-hit flags, pruning), `Streaks.kt` (current + best streak, last-7-days data).
  *Done when:* unit tests for streaks pass (gap, today met / not met).

- [x] **T04 — Reminder time logic.** `ReminderTimes.kt` pure function + helpers per SPEC 7.1.
  *Done when:* unit tests pass for every-X, custom times, after-sleep rollover, midnight-crossing window, DST day.

- [x] **T05 — Messages.** `MessageRepo.kt` per SPEC 6.6 (JSON load, no-repeat, `{name}`, love-note placeholder filter, every-7th counter helper). `Mood` function from SPEC 6.5 in its own pure file.
  *Done when:* unit tests for messages and mood pass.

- [x] **T06 — Notifications.** `SipCatApp` creates the channel. `Notifier.kt` builds the notification (cat bitmap large icon, `ic_stat_drop`, actions "Drank it" and "Snooze" wired to PendingIntents for receivers that may still be stubs). Temporary debug button posts a test notification.
  *Done when:* the notification appears on an emulator with the cat icon and both action buttons.

- [x] **T07 — Alarm engine.** `Scheduler`, `ReminderReceiver`, `DrankReceiver`, `SnoozeReceiver`, `BootReceiver`, manifest entries, per SPEC section 7.
  *Done when:* with a 1–2 minute test interval on an emulator, reminders keep arriving with the app closed; "Drank it" updates the stored count without opening the app; snooze re-fires later without breaking the main chain; reboot reschedules.

- [x] **T08 — Onboarding.** Four steps per SPEC 6.1, saving settings and scheduling on finish. Skipped on later launches.
  *Done when:* fresh install shows onboarding, relaunch goes straight to home (placeholder home is fine).

- [x] **T09 — Permissions & keep-alive screen.** Per SPEC 6.7 with live status checks in `onResume`.
  *Done when:* all five cards work; status ticks update after returning from system settings.

- [x] **T10 — Home screen.** Cat with mood logic, `WaterGlass` canvas, drink button + undo, next-reminder and streak cards, tap-the-cat bubble, greeting, bottom navigation. Per SPEC 6.2.
  *Done when:* tapping "I drank water" updates count, glass fill, cat mood, message, and streak; values match prefs after restart.

- [x] **T11 — Goal celebration.** Confetti and goal-reached flow per SPEC 6.3 and 6.4.
  *Done when:* reaching the goal triggers confetti once, cheer cat, message, and a love note (or regular message if all notes are placeholders).

- [x] **T12 — Week screen.** Per SPEC 6.8.
  *Done when:* bars and texts match stored data for the last 7 days (seed a few days in a debug build to check).

- [x] **T13 — Settings screen.** Per SPEC 6.9; every timing change calls `Scheduler.rescheduleAll()`.
  *Done when:* changing interval/wake/sleep/custom times changes the next-reminder card immediately; test reminder and reset-today work.

- [x] **T14 — Polish pass.** Dark theme check, spacing, text sizes, content descriptions on the cat/buttons, empty states, back-button behavior, rotation locked, no jank on low-end emulator profile.
  *Done when:* each screen looks right in light and dark, no layout overflow at 1.3x font scale.

- [x] **T15 — Release hardening.** R8 + resource shrinking, English-only locale filter, remove debug screens/buttons (keep "Send test reminder" in Settings), verify merged manifest has no `INTERNET`, run lint and fix real warnings.
  *Done when:* `assembleRelease` succeeds, APK under ~5 MB (record the size in the log), all unit tests pass.

- [ ] **T16 — (Optional) Widget.** Per SPEC section 11. Skip and note in Decisions if `RemoteViews` cannot render the vector cat.
  *Done when:* widget shows count and the button increments it; or the skip is documented.

- [ ] **T17 — Final QA + README.** Walk through the SPEC section 12 checklist, fix gaps, write `README.md` (what the app is, how to build, how to sideload the APK, where to edit messages and love notes).
  *Done when:* every item in SPEC section 12 is ticked (write the result of each check in the log).

## Decisions

_(append: date — decision — reason)_

## Blockers

_(append: date — problem — exact error — what was tried)_

## Log

_(append one line per finished task or notable event: date — task — what happened)_
- 2026-12-15 — T01 — Created Gradle 8.11.1 / AGP 8.7.3 / Kotlin 2.0.21 / Compose BOM 2024.12.01 scaffold (`app.sipcat`, `compileSdk 35`, `minSdk 26`), low-RAM `gradle.properties`, minimal `MainActivity`, and verified `assembleDebug` passes.
- 2026-12-15 — T02 — Copied drawables/font/JSON assets/license, added adaptive launcher icons, implemented `Color.kt`, `Type.kt` (Quicksand 400-700), `Theme.kt`, and temporary cat/font preview in `MainActivity`; `assembleDebug` passes.
- 2026-12-15 — T03 — Implemented `Models.kt`, `Prefs.kt` (`sipcat_prefs`, 120-day pruning), and pure `Streaks.kt` (`currentStreak`, `bestStreak`, `last7Days`); `StreaksTest` and `assembleDebug` pass.
- 2026-12-15 — T04 — Implemented `ReminderTimes.kt` (`nextReminder`, `nextDayFirstReminder`, `isFirstOfDay`, `isLastOfDay` with midnight-crossing & DST support); `ReminderTimesTest` and `assembleDebug` pass.
- 2026-12-15 — T05 — Implemented `MoodLogic.kt` and `MessageRepo.kt` (`MessagePicker` with non-repeating picks, `{name}` replacement, `REPLACE ME` filtering, every-7th love note); `MoodTest`, `MessageRepoTest`, and `assembleDebug` pass.
- 2026-12-15 — T06 — Implemented `SipCatApp` (notification channel + 120-day pruning), `Notifier` (cat bitmap large icon, `ic_stat_drop`, Drank/Snooze actions), stub receivers, manifest permissions, and test notification button; `assembleDebug` passes.
- 2026-12-15 — T07 — Implemented `Scheduler` (`setExactAndAllowWhileIdle` + fallback, main/snooze chains), `ReminderReceiver`, `DrankReceiver`, `SnoozeReceiver`, `BootReceiver`, and manifest entries; `assembleDebug` passes.
- 2026-12-15 — T08 — Implemented 4-step `OnboardingScreen`, `CatImage`, `SipCatTimePickerDialog`, and `MainActivity` onboarding-to-home routing; `assembleDebug` passes.
- 2026-12-15 — T09 — Implemented `PermissionsScreen` (Notifications, Exact alarms, Battery, Vivo keep-alive help, Test reminder) with `ON_RESUME` status refresh; `assembleDebug` passes.
- 2026-12-15 — T10 — Implemented `WaterGlass` Canvas, `SipCatBottomBar`, `HomeScreen` (mood cat + tap bounce/bubble, drink + 5s undo, next-reminder/streak cards), and `MainActivity` tab scaffold; `assembleDebug` passes.
- 2026-12-15 — T11 — Implemented `ConfettiBurst` (40 particles/hearts, 1.5s one-shot Canvas) and first-time daily goal-reached celebration + love note card in `HomeScreen` & `Prefs`; `assembleDebug` passes.
- 2026-12-15 — T12 — Implemented `WeekScreen` (happy cat + summary message, 7-day bars with goal-hit markers, current/best streak cards) and wired into `MainActivity`; `assembleDebug` passes.
- 2026-12-15 — T13 — Implemented `SettingsScreen` (name, wake/sleep, goal, every-X/custom times, snooze, stop-at-goal/vibrate toggles, permissions link, test reminder, reset today dialog) with immediate `Scheduler.rescheduleAll()`; `assembleDebug` passes.
- 2026-12-15 — T14 — Added `BackHandler` navigation for Permissions & tabs, status bar light/dark theming, `IntrinsicSize.Max` equal-height cards for 1.3x font scale, Week empty state, and cat tap semantics; `assembleDebug` passes.
- 2026-12-15 — T15 — Verified `testDebugUnitTest`, `lintDebug`, `processReleaseManifest` (no `INTERNET` permission), and `assembleRelease` (R8 + resource shrinking + English-only); release APK size is 1.12 MB (1,178,315 bytes).
- 2026-12-15 — T16 — Added and pushed the classic 2x2 RemoteViews widget; `assembleDebug` and `lintDebug` pass, with cat vectors rendered to bitmaps for host compatibility. Runtime interaction verification remains pending because no Android device is attached.
