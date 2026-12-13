#!/usr/bin/env bash
# Drives Music Lite on the emulator and writes evidence/ : screenshots and the logcat
# lines each check produces. Runs inside reactivecircus/android-emulator-runner, so
# `adb` is already pointed at the booted device.
set -u

PKG=com.anir.flowmusic
OUT=evidence
mkdir -p "$OUT"

say() { echo "== $*" | tee -a "$OUT/checks.txt"; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "screenshot: $OUT/$1.png" | tee -a "$OUT/checks.txt"; }
logs() { adb logcat -d -v time > "$OUT/logcat-$1.txt"; }

say "device"
adb shell getprop ro.build.version.release | tee -a "$OUT/checks.txt"

say "install"
adb install -r apk/*.apk 2>&1 | tee -a "$OUT/checks.txt"
adb shell pm list packages | grep "$PKG" | tee -a "$OUT/checks.txt"

say "grant notification permission so the media card can be read"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

say "launch"
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
sleep 12
shot 01-launch
logs launch

say "no launcher shortcuts"
adb shell dumpsys shortcut 2>/dev/null | grep -A3 "$PKG" | tee -a "$OUT/checks.txt" || echo "no shortcuts block for $PKG" | tee -a "$OUT/checks.txt"

say "settings pages that were deleted"
for target in appearance; do
  adb shell am start -a android.intent.action.VIEW -d "flow://settings?target=$target" "$PKG" >/dev/null 2>&1 || true
  sleep 3
  shot "02-settings-$target"
done
logs settings

say "service and notification state"
adb shell dumpsys activity services "$PKG" > "$OUT/dumpsys-services.txt" 2>&1 || true
adb shell dumpsys notification --noredact > "$OUT/dumpsys-notification.txt" 2>&1 || true
grep -c "Media3MusicService" "$OUT/dumpsys-services.txt" | tee -a "$OUT/checks.txt" || true

say "media session"
adb shell dumpsys media_session > "$OUT/dumpsys-media-session.txt" 2>&1 || true

say "done"
ls -la "$OUT" | tee -a "$OUT/checks.txt"
