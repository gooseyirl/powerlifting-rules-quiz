# Question bank changelog

`shared/questions.json` is the one question bank. The Android app, the iPhone
app and the website quiz (gooseyirl.github.io/powerlifting-rules-quiz) all read
this file, so a change here reaches all three.

Every change to `questions.json` must:

1. Bump `version` (`<rulebook year>-v<N>`, e.g. `2026-v3`) and set `lastUpdated`.
2. Add a section below, newest first, headed `## <version> (<date>)`, listing
   each question id changed, added or removed, and why.

The `Questions check` workflow enforces both, checks every `ruleQuote` sits on
the page it cites (`scripts/verify-questions.py`), and on `main` tags the
commit `questions-<version>`, so any version can be found with
`git show questions-2026-v2:shared/questions.json`.

## 2026-v2 (2026-09-09)

Rebuilt from scratch against the 2026 IPF Technical Rulebook (effective
01.03.2026, v3). 50 questions, each with a verbatim `ruleQuote` from the cited
page. Questions 31-35 added optional `alsoSee` secondary citations.

## 2026-v1 (2026-02-24)

The original 100 questions, archived in
`archive/questions-2026-v1-archived-100.json`.
