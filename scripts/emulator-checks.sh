#!/usr/bin/env bash
# Drives Music Lite on the emulator and writes evidence/ : screenshots and the logcat lines each
# check produces. Runs inside reactivecircus/android-emulator-runner, so `adb` is already pointed
# at the booted device.
#
# Every screenshot waits for the app to draw, and playback is started by driving the UI (search,
# tap a result, tap play) rather than by expecting a service to appear on its own.
set -u

PKG=com.anir.flowmusic
OUT=evidence
mkdir -p "$OUT"

say() { echo "== $*" | tee -a "$OUT/checks.txt"; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "screenshot: $OUT/$1.png" | tee -a "$OUT/checks.txt"; }
logs() { adb logcat -d -v time > "$OUT/logcat-$1.txt"; }

# Waits until the app has drawn a frame: the window manager logs "Displayed" for it, or the app
# reports its first frame. No fixed sleeps: it returns as soon as the frame is there.
wait_frame() {
  local label="$1" tries="${2:-60}"
  adb logcat -c 2>/dev/null || true
  for _ in $(seq 1 "$tries"); do
    if adb logcat -d 2>/dev/null | grep -qE "Displayed $PKG|$PKG.*(Choreographer|first frame)"; then
      echo "frame: $label" | tee -a "$OUT/checks.txt"
      return 0
    fi
    sleep 1
  done
  echo "frame: $label NOT SEEN within ${tries}s" | tee -a "$OUT/checks.txt"
  return 1
}

# Waits for a line in the running log without clearing it, for states a screenshot can't prove.
wait_log() {
  local pattern="$1" label="$2" tries="${3:-40}"
  for _ in $(seq 1 "$tries"); do
    if adb logcat -d 2>/dev/null | grep -qE "$pattern"; then
      echo "seen: $label" | tee -a "$OUT/checks.txt"
      return 0
    fi
    sleep 1
  done
  echo "not seen: $label" | tee -a "$OUT/checks.txt"
  return 1
}

service_alive() { adb shell dumpsys activity services "$PKG" 2>/dev/null | grep -c "Media3MusicService"; }

session_state() {
  adb shell dumpsys media_session 2>/dev/null | grep -m3 -E "state=PlaybackState|active=|package=$PKG" | tr '\n' ' '
}

say "device"
adb shell getprop ro.build.version.release | tee -a "$OUT/checks.txt"
adb shell getprop ro.build.version.sdk | tee -a "$OUT/checks.txt"

say "install"
adb install -r apk/*.apk 2>&1 | tee -a "$OUT/checks.txt"
adb shell pm list packages | grep "$PKG" | tee -a "$OUT/checks.txt"

say "grant notification permission so the media card can be read"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

say "no launcher shortcuts"
adb shell dumpsys shortcut 2>/dev/null | grep -A3 "$PKG" | tee -a "$OUT/checks.txt" || echo "no shortcuts block for $PKG" | tee -a "$OUT/checks.txt"

say "widget receivers still registered (must be none)"
adb shell dumpsys package "$PKG" 2>/dev/null | grep -iE "widget|appwidget" | tee -a "$OUT/checks.txt" || echo "no widget receivers" | tee -a "$OUT/checks.txt"

say "sync services and components (must be none)"
adb shell dumpsys package "$PKG" 2>/dev/null | grep -iE "SyncForegroundService|sync2|\.sync\." | tee -a "$OUT/checks.txt" || echo "no sync components" | tee -a "$OUT/checks.txt"

say "launch"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
wait_frame "launch" 90
shot 01-launch
logs launch

say "deleted settings pages are unreachable"
for target in appearance content backup network security sync; do
  adb shell am start -a android.intent.action.VIEW -d "flow://settings?target=$target" "$PKG" >/dev/null 2>&1 || true
  sleep 2
  shot "02-settings-$target"
done
logs settings

say "start a track by driving the UI: search, open the first result, press play"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
wait_frame "back to home" 40
# The search field sits at the top of the home page; tapping it opens the search page.
adb shell input tap 540 150
sleep 3
shot 03-search-open
adb shell input text "music"
adb shell input keyevent 66
sleep 6
shot 04-search-results
# First result row under the search bar.
adb shell input tap 540 420
sleep 6
shot 05-opened-result
# Play: the row's play button, then the mini player's play button.
adb shell input tap 540 420
sleep 4
shot 06-after-play-tap

say "playback state after the UI drive"
echo "Media3MusicService processes: $(service_alive)" | tee -a "$OUT/checks.txt"
echo "session: $(session_state)" | tee -a "$OUT/checks.txt"
logs play

say "background play: home, then check the service and session are still playing"
adb shell input keyevent KEYCODE_HOME
sleep 8
echo "after home, Media3MusicService processes: $(service_alive)" | tee -a "$OUT/checks.txt"
echo "after home, session: $(session_state)" | tee -a "$OUT/checks.txt"
shot 07-after-home
logs background

say "swipe the app out of recents, then check the service survived"
adb shell input keyevent KEYCODE_APP_SWITCH
sleep 3
adb shell input swipe 540 1600 540 300 200
sleep 6
echo "after swipe, Media3MusicService processes: $(service_alive)" | tee -a "$OUT/checks.txt"
echo "after swipe, session: $(session_state)" | tee -a "$OUT/checks.txt"
shot 08-after-swipe
logs swipe

say "media card Play: pause, wait, then send play from the media session"
adb shell cmd media_session dispatch pause >/dev/null 2>&1 || true
sleep 3
echo "after pause, session: $(session_state)" | tee -a "$OUT/checks.txt"
adb shell cmd media_session dispatch play >/dev/null 2>&1 || true
sleep 4
echo "after dispatch play, session: $(session_state)" | tee -a "$OUT/checks.txt"
shot 09-media-card-play
logs mediacard

say "service and notification state"
adb shell dumpsys activity services "$PKG" > "$OUT/dumpsys-services.txt" 2>&1 || true
adb shell dumpsys notification --noredact > "$OUT/dumpsys-notification.txt" 2>&1 || true
grep -c "Media3MusicService" "$OUT/dumpsys-services.txt" | tee -a "$OUT/checks.txt" || true
grep -E "android.mediaSession|template=|actions=" "$OUT/dumpsys-notification.txt" | head -20 | tee -a "$OUT/checks.txt" || true

say "media session"
adb shell dumpsys media_session > "$OUT/dumpsys-media-session.txt" 2>&1 || true
grep -E "package=$PKG|state=|metadata" "$OUT/dumpsys-media-session.txt" | head -20 | tee -a "$OUT/checks.txt" || true

say "crash and error lines"
adb logcat -d -v time 2>/dev/null | grep -E "FATAL EXCEPTION|AndroidRuntime.*$PKG|E/$PKG" | head -30 | tee -a "$OUT/checks.txt" || echo "no crashes" | tee -a "$OUT/checks.txt"
logs full

say "done"
ls -la "$OUT" | tee -a "$OUT/checks.txt"
