#!/usr/bin/env bash
# Every build that reaches the user must be signed with the one certificate his phone already
# trusts. A different key makes Android refuse the update and forces an uninstall, which costs him
# every downloaded song, every playlist and every setting on the device. So the fingerprint is
# pinned here and the build fails loudly when it does not match.
#
#   scripts/verify-signing.sh app/build/outputs/apk/foss/release/app-foss-release.apk
set -euo pipefail

APK="${1:?usage: verify-signing.sh <apk>}"
EXPECTED="7266059806524F82F39136F517D9381DB10C03FD3DCCE69F5CD803E2DC047CCC"

SIGNER=$(ls "${ANDROID_HOME:-$ANDROID_SDK_ROOT}"/build-tools/*/apksigner 2>/dev/null | tail -1 || true)
[ -n "$SIGNER" ] || { echo "verify-signing: apksigner not found"; exit 1; }

ACTUAL=$("$SIGNER" verify --print-certs "$APK" | grep -m1 "SHA-256 digest" | sed 's/.*: //' | tr -d ':' | tr 'a-f' 'A-F')

if [ "$ACTUAL" != "$EXPECTED" ]; then
  echo "verify-signing: MISMATCH"
  echo "  expected $EXPECTED"
  echo "  actual   $ACTUAL"
  echo "This APK would force the user to uninstall. Not shipping it."
  exit 1
fi

echo "verify-signing: ok $ACTUAL"
