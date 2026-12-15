# AGENTS.md — rules for any AI agent working on SipCat

This repo is built by several AI agents in turns. Any agent can run out of usage limit at any moment, and the NEXT agent has no memory of what happened. **Git history + `PROGRESS.md` are the only memory.** Follow this file exactly.

## 1. If you are just starting or RESUMING (do this first, every time)

1. Read this file, then `SPEC.md` (the what), then `PROGRESS.md` (the state).
2. Run `git status` and `git log --oneline -15`.
3. **If `git status` shows uncommitted changes**, a previous agent was cut off mid-task:
   - Run `git diff --stat` and read the changed files.
   - Check the "In progress" block in `PROGRESS.md` for what that agent was doing.
   - Run `./gradlew assembleDebug`. If it builds, finish the task and commit. If it is badly broken, `git stash` the changes (do not delete them), redo the task cleanly, and note it in the log.
4. Continue with the first unchecked task in `PROGRESS.md`. Do not skip ahead. Do not redo checked tasks.

## 2. The work loop (for every task)

1. Set the task's status to **In progress** in `PROGRESS.md` (fill the "In progress" block: task id, what you are about to do, files you will touch). Commit this tiny change: `git commit -am "T05: start"`.
2. Do the work in **small steps**. After each meaningful step (a file or a feature slice), make sure `./gradlew assembleDebug` passes and **commit** with a clear message. Commit at least every ~10 minutes of work. Never leave a broken build committed.
3. When the task's "Done when" is met: tick the checkbox, clear the "In progress" block, add a log line (date, task, 1–2 sentences, any decision or gotcha), and commit: `git commit -am "T05: done"`.
4. Run unit tests (`./gradlew testDebugUnitTest`) when the task touches pure logic.

**Why:** if you are cut off after any commit, the next agent loses at most a few minutes of work.

## 3. Writing the handoff note (do this whenever you sense you may stop soon)

If you are told you are near a limit, or a task is large: stop starting new things, get to a compiling state, commit, and update the "In progress" block with:
- what is done in the current task,
- exactly what remains (file names, function names),
- any failing command and its error.

## 4. Project rules (short version of SPEC.md section 2)

- Kotlin + Jetpack Compose + Material 3. Single module `app`.
- **No `INTERNET` permission. No backend. No analytics.**
- No foreground services, no WorkManager. Alarms via `AlarmManager` only.
- Allowed libraries: AndroidX core, Activity-Compose, Compose BOM (ui, foundation, material3, tooling-preview), Lifecycle ViewModel/Runtime-Compose. **Do not add any other dependency** without writing the reason in `PROGRESS.md` Decisions first.
- Data in `SharedPreferences`. JSON via `org.json`.
- Use only the supplied assets in `assets/` (cat vector drawables, Quicksand font, JSON messages). Do not download or generate other media.
- Keep it light: small APK, no infinite animations, no heavy libraries.
- Keep files small and focused (see the structure in SPEC.md section 3.1).

## 5. Commands

```bash
./gradlew assembleDebug          # must pass before every commit
./gradlew testDebugUnitTest      # unit tests (pure logic)
./gradlew assembleRelease        # final size check (R8 on)
```

If a command fails because of environment (missing SDK, JDK version, etc.), record the exact error in `PROGRESS.md` under "Blockers" and fix the environment before continuing; do not work around it by deleting code.

## 6. Hard "never" list

- Never delete or rewrite `AGENTS.md`, `SPEC.md`, or the structure of `PROGRESS.md` (only tick boxes, fill the In-progress block, and append to the log/decisions).
- Never commit a broken build.
- Never put real personal notes or secrets in the repo (the love notes file keeps `REPLACE ME` placeholders until the owner edits it).
- Never change a requirement silently: if SPEC.md is impossible or wrong, record the deviation in Decisions.

## Environment (Windows)
- Windows + PowerShell. Use .\gradlew.bat, not ./gradlew.
- ANDROID_HOME=C:\Android, JAVA_HOME is Temurin 17. Never run Gradle on Java 22 or 25.
- Low RAM and storage machine: keep the memory settings in gradle.properties (Xmx1536m, daemon off). No emulator; test on a real phone with adb.
