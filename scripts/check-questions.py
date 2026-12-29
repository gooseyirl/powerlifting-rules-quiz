#!/usr/bin/env python3
"""Checks shared/questions.json is well formed and, when it changed since BASE,
that its version was bumped and the changelog has an entry for the new version.

Run from the repo root:  python3 scripts/check-questions.py [BASE_GIT_REF]
"""
import json, re, subprocess, sys

SRC = "shared/questions.json"
LOG = "shared/QUESTIONS_CHANGELOG.md"
errors = []

# The rulebook's own names for its numbered sections (see its table of contents).
SECTIONS = {
    "General Rules of Powerlifting", "Equipment and Specifications",
    "Personal Equipment", "Powerlifting and Rules of Performance", "Weighing In",
    "Order of Competition", "Referees", "Jury and Technical Committee",
    "World and International Records", "Coach Responsibilities",
}

data = json.load(open(SRC, encoding="utf-8"))
version = data.get("version", "")
if not re.fullmatch(r"\d{4}-v\d+", version):
    errors.append(f"version '{version}' is not <year>-v<N>")
if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", data.get("lastUpdated", "")):
    errors.append("lastUpdated is not YYYY-MM-DD")

# Categories group rulebook sections for the quiz's topic filter. Every section
# belongs to exactly one category, and a question's category follows its section.
cats = data.get("categories", [])
cat_of = {}
for c in cats:
    if not c.get("id") or not c.get("name"):
        errors.append(f"category {c} needs an id and a name")
    for sec in c.get("sections", []):
        if sec in cat_of:
            errors.append(f"section '{sec}' is in two categories")
        cat_of[sec] = c.get("id")
missing = SECTIONS - set(cat_of)
if missing:
    errors.append(f"sections in no category: {sorted(missing)}")

ids = [q.get("id") for q in data["questions"]]
dupes = sorted({i for i in ids if ids.count(i) > 1})
if dupes:
    errors.append(f"duplicate question ids: {dupes}")
for q in data["questions"]:
    opts = q.get("options", [])
    if len(opts) < 2 or len(set(opts)) != len(opts):
        errors.append(f"Q{q['id']}: options missing or repeated")
    if not 0 <= q.get("correctAnswerIndex", -1) < len(opts):
        errors.append(f"Q{q['id']}: correctAnswerIndex out of range")
    if q.get("difficulty") not in ("easy", "medium", "hard"):
        errors.append(f"Q{q['id']}: difficulty '{q.get('difficulty')}'")
    if q.get("ruleReference", {}).get("section") not in SECTIONS:
        errors.append(f"Q{q['id']}: section '{q.get('ruleReference', {}).get('section')}' is not a rulebook section")
    want = cat_of.get(q.get("ruleReference", {}).get("section"))
    if q.get("category") != want:
        errors.append(f"Q{q['id']}: category '{q.get('category')}' should be '{want}' for its section")
    if not q.get("ruleQuote") or not q.get("ruleReference", {}).get("pageNumber"):
        errors.append(f"Q{q['id']}: no ruleQuote or pageNumber")

if not re.search(rf"^## {re.escape(version)}\b", open(LOG, encoding="utf-8").read(), re.M):
    errors.append(f"{LOG} has no '## {version}' section")

base = sys.argv[1] if len(sys.argv) > 1 else ""
if base and not re.fullmatch(r"0+", base):
    old = subprocess.run(["git", "show", f"{base}:{SRC}"], capture_output=True, text=True)
    if old.returncode == 0:
        before = json.loads(old.stdout)
        if before != data and before.get("version") == version:
            errors.append(f"questions changed since {base[:12]} but version is still {version}: bump it")

for e in errors:
    print("FAIL", e)
print(f"{len(data['questions'])} questions, version {version}: " + ("FAILED" if errors else "ok"))
sys.exit(1 if errors else 0)
