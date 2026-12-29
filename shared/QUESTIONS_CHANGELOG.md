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

## 2026-v7 (2026-12-29)

Five meet-day questions on conduct and the medal ceremony, each reviewed and
approved by Paul:

- Q61: medal ceremony dress code at World Championships (1 (13), p7)
- Q62: the lifter is committed once the bar is announced ready (6.2 (a), p31)
- Q63: hair should be fixed so the referees can judge (6.3 (9), p35)
- Q64: entering and leaving the platform respectfully (6.3 (10), p35)
- Q65: misconduct is first met with an official warning (6.3 (12), p35)

## 2026-v6 (2026-12-29)

Five more athlete-focused questions, each reviewed and approved by Paul:

- Q56: the bench press "Start" command (4.2 (7), p22)
- Q57: the bar touching the belt in the bench press is a no lift (4.2.1 (6), p24)
- Q58: slight elbow or arm contact with the legs in the squat (4.1.1 (7), p21)
- Q59: the deadlift grip is the lifter's choice (4.3 (1), p25)
- Q60: wrist wraps are at most 1 m long (3.9, p18)

## 2026-v5 (2026-12-29)

Adds four categories (Paul's choice) for the quiz's topic filter, each a group
of rulebook sections, listed in the top-level `categories`. Every question gets
a `category` from its section; no question text, answer or citation changed.

- Lifting Rules: section 4 (19 questions)
- Personal Equipment: section 3 (13)
- Competition Procedure: sections 1, 5, 6, 9, 10 (13)
- Officials and Meet Equipment: sections 2, 7, 8 (10)

## 2026-v4 (2026-12-29)

Five new athlete-focused questions, each reviewed and approved by Paul:

- Q51: the bench press "Press" command (4.2 (8), p22)
- Q52: widest bench press grip, 81 cm (4.2 (5), p22)
- Q53: one minute to start an attempt once called (6.2 (d), p31)
- Q54: rocking the feet is allowed in the squat (4.1.1 (4), p21)
- Q55: the weigh-in lasts one and a half hours (5 (3), p26)

## 2026-v3 (2026-12-29)

Full check of all 50 questions against the rulebook: every page number, rule
number and answer is correct. One fix:

- Q3, 4, 8, 15, 16, 19, 23, 24, 31, 34, 37, 42, 46, 47, 48, 50: section
  renamed "Powerlifts and Rules of Performance" to "Powerlifting and Rules of
  Performance", the rulebook's name for section 4.

## 2026-v2 (2026-09-09)

Rebuilt from scratch against the 2026 IPF Technical Rulebook (effective
01.03.2026, v3). 50 questions, each with a verbatim `ruleQuote` from the cited
page. Questions 31-35 added optional `alsoSee` secondary citations.

## 2026-v1 (2026-02-24)

The original 100 questions, archived in
`archive/questions-2026-v1-archived-100.json`.
