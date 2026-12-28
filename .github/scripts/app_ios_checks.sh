#!/usr/bin/env bash
# Rules Quiz's extra iOS check: no ads SDK in the Release app and no tracking
# permission prompt in its Info.plist.
set -euo pipefail
APP=ios/build/release/Build/Products/Release-iphoneos/PowerliftingQuiz.app
[ -d "$APP" ] || { echo "::error::No Release app at $APP"; exit 1; }
if find "$APP" | grep -iE "GoogleMobileAds|UserMessagingPlatform"; then
  echo "::error::An ads SDK is bundled in the app"; exit 1
fi
if /usr/libexec/PlistBuddy -c "Print :NSUserTrackingUsageDescription" "$APP/Info.plist" 2>/dev/null; then
  echo "::error::Info.plist still asks for tracking permission"; exit 1
fi
echo "No ad SDKs or tracking prompt found."
