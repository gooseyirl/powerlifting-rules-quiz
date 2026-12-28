#!/usr/bin/env bash
# Powerlifting Quiz's review demo hook (run by record_ios_review_demo.sh
# after install): a short quiz of the first 2 questions, in order
# (QuizRepository, Debug only), so the video stays under 35 seconds.
set -euo pipefail
xcrun simctl spawn "$UDID" defaults write "$IOS_BUNDLE_ID" QuizDemoCount -int 2
