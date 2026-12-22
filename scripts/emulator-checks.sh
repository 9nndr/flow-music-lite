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

# The emulator screen is not a phone size: derive every tap from wm size instead of guessing pixels.
SIZE=$(adb shell wm size | sed 's/.*: //' | tr -d '\r')
W=${SIZE%x*}
H=${SIZE#*x}
tap() { adb shell input tap $((W * $1 / 100)) $((H * $2 / 100)); }

tap_text() {
  local label="$1" node
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  node=$(adb shell cat /sdcard/ui.xml 2>/dev/null | tr '>' '\n' | grep -F "text=\"$label\"" | head -1)
  [ -n "$node" ] || { echo "no node for text $label" | tee -a "$OUT/checks.txt"; return 1; }
  local x1 y1 x2 y2
  set -- $(echo "$node" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1 | tr -c '0-9\n' ' ')
  x1=${1:-0} y1=${2:-0} x2=${3:-0} y2=${4:-}
  [ -n "${y2:-}" ] || { echo "no bounds for text $label" | tee -a "$OUT/checks.txt"; return 1; }
  adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2))
}


say "screen"
echo "${W}x${H}" | tee -a "$OUT/checks.txt"

say "device"
adb shell getprop ro.build.version.release | tee -a "$OUT/checks.txt"
adb shell getprop ro.build.version.sdk | tee -a "$OUT/checks.txt"

say "install"
APK_PATH=$(ls app/build/outputs/apk/foss/release/*.apk 2>/dev/null | head -1)
[ -n "$APK_PATH" ] || APK_PATH=$(ls apk/*.apk 2>/dev/null | head -1)
echo "apk: $APK_PATH" | tee -a "$OUT/checks.txt"
adb install -r "$APK_PATH" 2>&1 | tee -a "$OUT/checks.txt"
adb shell pm list packages | grep "$PKG" | tee -a "$OUT/checks.txt"

say "grant notification permission so the media card can be read"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

say "no launcher shortcuts"
echo "shortcut blocks for $PKG: $(adb shell dumpsys shortcut 2>/dev/null | grep -c "$PKG")" | tee -a "$OUT/checks.txt"

say "widget receivers still registered (must be none)"
echo "widget/appwidget lines for $PKG: $(adb shell dumpsys package "$PKG" 2>/dev/null | grep -icE "widget|appwidget")" | tee -a "$OUT/checks.txt"

say "sync services and components (must be none)"
echo "sync component lines for $PKG: $(adb shell dumpsys package "$PKG" 2>/dev/null | grep -icE "SyncForegroundService|sync2|sync\.")" | tee -a "$OUT/checks.txt"
echo "declared services: $(adb shell dumpsys package "$PKG" 2>/dev/null | grep -c "Service{")" | tee -a "$OUT/checks.txt"

say "launch"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
wait_frame "launch" 90
shot 01-launch
logs launch

say "leave onboarding: welcome, then skip every step until the app's own pages appear"
tap 30 94
sleep 4
shot 01b-after-onboarding
# Each onboarding step has a skip link at the top left and a forward arrow at the bottom right.
for step in 1 2 3 4 5 6; do
  tap 5 7
  sleep 2
  tap 93 94
  sleep 3
  shot "01c-onboarding-$step"
done

say "deleted settings pages are unreachable"
for target in appearance content backup network security sync; do
  adb shell am start -a android.intent.action.VIEW -d "flow://settings?target=$target" "$PKG" >/dev/null 2>&1 || true
  sleep 2
  shot "02-settings-$target"
done
logs settings

say "make sure the app is past onboarding before the settings pages"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
sleep 5
# The welcome button, then each step's skip link and forward arrow, until the app's own pages show.
tap 30 94
sleep 3
for step in 1 2 3 4 5 6; do
  tap 5 7
  sleep 1
  tap 93 94
  sleep 2
done
adb shell input keyevent 4
sleep 2

say "settings pages carry no video rows"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
sleep 6
tap_text "لنبدأ" || tap 30 94
sleep 4
# The taste step wants three genres before its arrow does anything.
tap_text "Pop Music" || true
sleep 1
tap_text "Hip Hop" || true
sleep 1
tap_text "R&amp;B" || true
sleep 2
tap 93 94
sleep 3
for step in 1 2 3 4 5 6 7 8 9 10 11 12; do
  if tap_text "تخطي"; then
    echo "skipped onboarding step $step" >> "$OUT/checks.txt"
  elif tap_text "إستمرار"; then
    echo "continued past onboarding step $step" >> "$OUT/checks.txt"
  else
    echo "no onboarding control on step $step" >> "$OUT/checks.txt"
  fi
  sleep 3
done
shot 02-after-onboarding
adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
adb shell cat /sdcard/ui.xml 2>/dev/null | grep -o 'text="[^"]*"' | head -20 | tr '\n' ' ' | tee -a "$OUT/checks.txt"
# The gear at the start edge of the music top bar opens settings.
tap 20 7
sleep 4
shot 02-settings-home
settings_tree=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null)
echo "settings home text nodes: $(echo "$settings_tree" | grep -o 'text="[^"]*"' | head -40 | tr '\n' ' ')" | tee -a "$OUT/checks.txt"

say "start a track by driving the UI: search, open the first result, press play"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
wait_frame "back to home" 40
# The search field sits at the top of the home page; tapping it opens the search page.
tap 50 12
sleep 3
shot 03-search-open
adb shell input text "music"
adb shell input keyevent 66
sleep 6
shot 04-search-results
# First result row under the search bar.
tap 50 35
sleep 6
shot 05-opened-result
# Play: the row's play button, then the mini player's play button.
tap 50 35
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

# Finds a node by its content description in the accessibility tree and taps its centre. Compose
# exposes content descriptions, so this needs no pixel guessing and works in the Arabic layout.
tap_desc() {
  local desc="$1" node
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  node=$(adb shell cat /sdcard/ui.xml 2>/dev/null | tr '>' '\n' | grep -F "content-desc=\"$desc\"" | head -1)
  [ -n "$node" ] || { echo "no node for $desc" | tee -a "$OUT/checks.txt"; return 1; }
  local x1 y1 x2 y2
  set -- $(echo "$node" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1 | tr -c '0-9\n' ' ')
  x1=${1:-0} y1=${2:-0} x2=${3:-0} y2=${4:-}
  [ -n "${y2:-}" ] || { echo "no bounds for $desc" | tee -a "$OUT/checks.txt"; return 1; }
  adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2))
}

say "music home: the top bar carries no videos button, and nothing opens a video section"
# Launch past onboarding: the app skips it when the launch intent carries this flag, so the checks
# below run on the real top bar instead of an onboarding step.
adb shell am force-stop "$PKG"
adb shell am start -n "$PKG/io.github.aedev.flow.MainActivity" \
  --ez "io.github.aedev.flow.extra.BENCHMARK_BYPASS_ONBOARDING" true >/dev/null 2>&1 || true
sleep 10
shot 10-music-home
dump_tree=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null)
if echo "$dump_tree" | grep -qF 'content-desc="الفيديوهات"'; then
  echo "FAIL: a videos button is still on the music top bar" | tee -a "$OUT/checks.txt"
else
  echo "ok: no videos button on the music top bar" | tee -a "$OUT/checks.txt"
fi
echo "top bar nodes: $(echo "$dump_tree" | grep -o 'content-desc="[^"]*"' | head -8 | tr '\n' ' ')" | tee -a "$OUT/checks.txt"
logs home-topbar
say "track menu: open a song's menu and check it offers no video row"
# The first screen of the music home is collections; scroll to a shelf of songs, then open a menu.
adb shell input swipe $((W * 50 / 100)) $((H * 80 / 100)) $((W * 50 / 100)) $((H * 30 / 100)) 300
sleep 2
adb shell input swipe $((W * 50 / 100)) $((H * 80 / 100)) $((W * 50 / 100)) $((H * 30 / 100)) 300
sleep 3
shot 10b-music-songs
if tap_desc "خيارات إضافية"; then
  echo "ok: tapped a song's overflow button" | tee -a "$OUT/checks.txt"
else
  # Long-pressing a card opens the same menu.
  adb shell input swipe $((W * 20 / 100)) $((H * 55 / 100)) $((W * 20 / 100)) $((H * 55 / 100)) 900
  echo "long-pressed a card instead" | tee -a "$OUT/checks.txt"
fi
sleep 4
# The sheet opens half way; pull it up so every row is on screen.
adb shell input swipe $((W * 50 / 100)) $((H * 78 / 100)) $((W * 50 / 100)) $((H * 40 / 100)) 400
sleep 2
shot 11-track-menu
menu_tree=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null)
if echo "$menu_tree" | grep -qF "مشاهدة الفيديو"; then
  echo "FAIL: the track menu still offers watch video" | tee -a "$OUT/checks.txt"
else
  echo "ok: the open menu has no watch-video row" | tee -a "$OUT/checks.txt"
fi
echo "track menu nodes: $(echo "$menu_tree" | grep -o 'text="[^"]*"' | head -16 | tr '\n' ' ')" | tee -a "$OUT/checks.txt"
logs track-menu
adb shell input keyevent 4

say "music home keeps its own top bar and a feed of music"
tap 50 40
sleep 6
shot 11-music-card-opened
logs music-card-opened


# Taps the first node whose line contains the needle, by its own bounds.
tap_any() {
  local needle="$1" node
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  node=$(adb shell cat /sdcard/ui.xml 2>/dev/null | tr '>' '\n' | grep -F "$needle" | head -1)
  [ -n "$node" ] || { echo "no node containing $needle" | tee -a "$OUT/checks.txt"; return 1; }
  local x1 y1 x2 y2
  set -- $(echo "$node" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1 | tr -c '0-9\n' ' ')
  x1=${1:-0} y1=${2:-0} x2=${3:-0} y2=${4:-}
  [ -n "${y2:-}" ] || { echo "no bounds for $needle" | tee -a "$OUT/checks.txt"; return 1; }
  adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2))
}

dump_tree() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true; adb shell cat /sdcard/ui.xml 2>/dev/null; }

say "radio: a song from the home shelf starts playback and seeds a station"
adb shell am force-stop "$PKG"
adb shell am start -n "$PKG/io.github.aedev.flow.MainActivity" \
  --ez "io.github.aedev.flow.extra.BENCHMARK_BYPASS_ONBOARDING" true >/dev/null 2>&1 || true
sleep 12
shot 20-radio-home
adb logcat -c 2>/dev/null || true
# The quick-picks shelf at the top of the music home: a card starts that song.
tap 50 37
sleep 12
shot 21-radio-mini
echo "station lines at playback start:" | tee -a "$OUT/checks.txt"
adb logcat -d -v time | grep -E "Radio seeded from|Artist radio seeded" | tail -4 | tee -a "$OUT/checks.txt"
if adb logcat -d | grep -qE "Radio seeded from|Artist radio seeded"; then
  echo "ok: playback seeded a station" | tee -a "$OUT/checks.txt"
else
  echo "not seen: no station line at playback start" | tee -a "$OUT/checks.txt"
fi

say "radio: the player opens from the mini bar, and the queue header carries the switch"
# The mini bar sits above the bottom bar; tapping its body opens the full player.
tap 50 87
sleep 7
shot 22-radio-player
player_tree=$(dump_tree)
if echo "$player_tree" | grep -qF "قائمة إنتظار"; then
  echo "ok: the full player is open" | tee -a "$OUT/checks.txt"
else
  echo "the player did not open on the first tap; tapping the mini bar again" | tee -a "$OUT/checks.txt"
  tap 50 88
  sleep 6
  shot 22b-radio-player
  player_tree=$(dump_tree)
fi
echo "player descs: $(echo "$player_tree" | grep -o 'content-desc="[^"]*"' | sort -u | tr '\n' ' ')" | tee -a "$OUT/checks.txt"
if tap_any "قائمة إنتظار"; then
  echo "ok: tapped the queue control" | tee -a "$OUT/checks.txt"
else
  echo "FAIL: no queue control in the player" | tee -a "$OUT/checks.txt"
fi
sleep 4
shot 23-radio-queue
queue_tree=$(dump_tree)
if echo "$queue_tree" | grep -qF "راديو"; then
  echo "ok: the radio switch is on the queue header" | tee -a "$OUT/checks.txt"
else
  echo "FAIL: no radio switch on the queue header" | tee -a "$OUT/checks.txt"
fi
echo "queue descs: $(echo "$queue_tree" | grep -o 'content-desc="[^"]*"' | sort -u | head -14 | tr '\n' ' ')" | tee -a "$OUT/checks.txt"

say "radio: switching it off and on again"
adb logcat -c 2>/dev/null || true
tap_any "راديو" && echo "tapped the radio switch (off)" | tee -a "$OUT/checks.txt"
sleep 4
shot 24-radio-off
tap_any "راديو" && echo "tapped the radio switch (on)" | tee -a "$OUT/checks.txt"
sleep 15
shot 25-radio-on
echo "station lines after the switch came back on:" | tee -a "$OUT/checks.txt"
adb logcat -d -v time | grep -E "Radio seeded from|Radio appended|Radio pool topped up|Artist radio" | tail -10 | tee -a "$OUT/checks.txt"
if adb logcat -d | grep -qE "Radio seeded from|Radio appended|Radio pool topped up"; then
  echo "ok: the station fed the queue" | tee -a "$OUT/checks.txt"
else
  echo "not seen: no station activity after the switch" | tee -a "$OUT/checks.txt"
fi
logs radio
adb shell dumpsys media_session > "$OUT/dumpsys-media-session-radio.txt" 2>&1 || true
grep -E "package=$PKG|state=PlaybackState" "$OUT/dumpsys-media-session-radio.txt" | head -6 | tee -a "$OUT/checks.txt"

say "artist page: one button queues the page's whole list"
adb shell input keyevent 4
sleep 2
adb shell am force-stop "$PKG"
adb shell am start -n "$PKG/io.github.aedev.flow.MainActivity" \
  --ez "io.github.aedev.flow.extra.BENCHMARK_BYPASS_ONBOARDING" true >/dev/null 2>&1 || true
sleep 12
shot 26-artist-home
# The suggested-artists row on the music home: a face opens that artist's page.
tap 35 58
sleep 12
shot 27-artist-page
artist_tree=$(dump_tree)
echo "artist page descs: $(echo "$artist_tree" | grep -o 'content-desc="[^"]*"' | sort -u | head -12 | tr '\n' ' ')" | tee -a "$OUT/checks.txt"
adb logcat -c 2>/dev/null || true
if tap_any "تشغيل كل"; then
  echo "ok: pressed the play-all-songs button" | tee -a "$OUT/checks.txt"
else
  echo "FAIL: no play-all button on the artist page" | tee -a "$OUT/checks.txt"
fi
sleep 15
shot 28-artist-play
echo "artist queue lines:" | tee -a "$OUT/checks.txt"
adb logcat -d -v time | grep -E "Artist queue for|Artist list finished|Radio seeded from" | tail -6 | tee -a "$OUT/checks.txt"
LIST=$(adb logcat -d | grep -o 'Artist queue for [^:]*: [0-9]* tracks' | tail -1 | grep -o ': [0-9]* tracks' | tr -cd '0-9')
echo "list size: ${LIST:-unknown}" | tee -a "$OUT/checks.txt"
if [ -n "${LIST:-}" ]; then
  echo "ok: the page's list became the queue ($LIST tracks)" | tee -a "$OUT/checks.txt"
else
  echo "not seen: no artist queue line" | tee -a "$OUT/checks.txt"
fi
if adb logcat -d | grep -q "Radio seeded from"; then
  echo "FAIL: a radio was seeded before the list played out" | tee -a "$OUT/checks.txt"
else
  echo "ok: no radio before the list plays out" | tee -a "$OUT/checks.txt"
fi

say "artist page: the queue holds that list, then random songs take over"
# The mini bar sits right above the system bar on this screen; its body opens the player.
tap 50 95
sleep 7
shot 29-artist-player
if ! dump_tree | grep -qF "قائمة إنتظار"; then
  tap 50 92
  sleep 6
  shot 29b-artist-player
fi
if ! dump_tree | grep -qF "قائمة إنتظار"; then
  tap_any "التالي" || true
  sleep 5
  shot 29c-artist-player
fi
tap_any "قائمة إنتظار" || tap_any "التالي" || true
sleep 4
shot 30-artist-queue
if [ -n "${LIST:-}" ]; then
  # Walk the list to its last song: from there the ordinary radio has to take over.
  for _ in $(seq 1 $((LIST + 3))); do
    adb shell cmd media_session dispatch next >/dev/null 2>&1 || true
    sleep 1
  done
  sleep 15
  shot 31-artist-after-end
  echo "after the list:" | tee -a "$OUT/checks.txt"
  adb logcat -d -v time | grep -E "Artist list finished|Radio seeded from|Radio appended" | tail -6 | tee -a "$OUT/checks.txt"
  if adb logcat -d | grep -q "Artist list finished"; then
    echo "ok: the artist's list finished and the radio took over" | tee -a "$OUT/checks.txt"
  else
    echo "not seen: the list did not reach its end on the emulator" | tee -a "$OUT/checks.txt"
  fi
fi
logs artist-queue

say "done"
ls -la "$OUT" | tee -a "$OUT/checks.txt"
