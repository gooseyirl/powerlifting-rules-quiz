#!/usr/bin/env bash
# Rules Quiz's extra Android build checks: the bundle holds only questions.json
# as an asset, R8 keeps the questions.json model fields, and no ads, consent or
# billing SDK (or their permissions) is back in the release build.
set -euo pipefail

unzip -l android/app/build/outputs/bundle/release/*.aab | grep 'base/assets/' | tee assets.txt
grep -q 'base/assets/questions.json' assets.txt
if grep -vE 'base/assets/(questions\.json|dexopt/.*)$' assets.txt; then
  echo "::error::Unexpected files in the bundle's assets"; exit 1
fi

python3 .github/scripts/check_r8_keeps.py android/app/build/outputs/mapping/release/mapping.txt \
  'com.gooseco.technicalrulesquiz.data.model.QuizQuestion:id,question,options,correctAnswerIndex,ruleReference,category,explanation,ruleQuote,status,pinLast' \
  'com.gooseco.technicalrulesquiz.data.model.RuleReference:section,subsection,ruleNumber,pageNumber' \
  'com.gooseco.technicalrulesquiz.data.repository.QuizRepository$QuestionData:version,lastUpdated,categories,questions' \
  'com.gooseco.technicalrulesquiz.data.model.QuizCategory:id,name,sections'

MAP=android/app/build/outputs/mapping/release/mapping.txt
if grep -m 5 -E "^(com\.google\.android\.gms\.ads|com\.google\.android\.ump|com\.android\.billingclient)" "$MAP"; then
  echo "::error::An ads, consent or billing SDK is in the release build"; exit 1
fi
MANIFEST=$(find android/app/build/intermediates -path '*release*' -name AndroidManifest.xml | grep merged_manifest | head -1)
echo "Merged manifest: $MANIFEST"
if grep -E "AD_ID|ACCESS_ADSERVICES|BILLING" "$MANIFEST"; then
  echo "::error::The release manifest still asks for an ads or billing permission"; exit 1
fi
echo "No ad SDKs or ad permissions found."
