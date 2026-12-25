#!/usr/bin/env bash
set -euo pipefail

aapt2=$(find "$ANDROID_HOME/build-tools" -name aapt2 | sort -V | tail -n 1)
apks=androidApp/build/outputs/apk
manifest=androidApp/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml
permissions='android[.]permission[.](INTERNET|REQUEST_INSTALL_PACKAGES)'

if [[ ! -f "$manifest" ]] || grep -Eq "$permissions" "$manifest"; then
  echo "::error::Offline manifest is missing or contains updater permissions"
  exit 1
fi
# The updater looks up this exact asset, independent of the device ABI.
test -s "$apks/github/androidApp-universal-github.apk"

echo '### Android APK sizes' >> "$GITHUB_STEP_SUMMARY"
for apk in "$apks"/{release,github}/*.apk; do
  declared=$("$aapt2" dump permissions "$apk")
  if [[ "$apk" == "$apks/github/"* ]]; then
    grep -Fq android.permission.INTERNET <<< "$declared"
    grep -Fq android.permission.REQUEST_INSTALL_PACKAGES <<< "$declared"
  elif grep -Eq "$permissions" <<< "$declared"; then
    echo "::error::Updater permissions detected in offline APK $apk"
    exit 1
  fi
  bytes=$(stat -c%s "$apk")
  echo "- $(basename "$apk") ($bytes bytes)" >> "$GITHUB_STEP_SUMMARY"
  if (( bytes >= 5242880 )); then
    echo "::error::$apk exceeds 5 MB ($bytes bytes)"
    exit 1
  fi
done
