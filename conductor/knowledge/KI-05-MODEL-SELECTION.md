# KI-05: Choosing the Model for a Task

**Scope:** every task written down for a later turn - plan tasks, `KI-TBD.md` rows, handoff prompts. No source file.
**Last verified:** 2026-10-30 (Claude primary in every tier, Claude Fable 5.1 in T0, one version per model line in each tier)
**Reflects code:** `29b7620`

## Problem

PLANNING_RULES §24 makes every deferred task name one recommended model from a fixed pool of fourteen, and a
fallback from a different provider only when it produces code of the same quality. The rule says *what* is
recorded. This KI is the judgement behind it: which model a task needs, which models from other providers count
as the same quality for that kind of task, and how that judgement is corrected when a model surprises. Source of truth: [PLANNING_RULES.md](../rules/PLANNING_RULES.md) §24.2 (format), §24.4 (recommended and fallback), §24.5 (cheapest that still guarantees the outcome) and §24.6 (the pool).

## Root Cause / Rules

### 1. Four tiers

Every pool model sits in one tier. **The placement is this repository's working judgement as of 2026-09-13
(tier T0 and the 2026-10-02 picker models added 2026-10-02), not a vendor benchmark**, and only the evidence log (§5) moves a model. It follows each provider's own line-up -
frontier, mid, fast - and where a placement was uncertain the model went to the **lower** tier: over-trusting a
model is the failure that ships bugs, while under-trusting one only costs a stronger model than the task needed.

| Tier | What the task risks | Models |
|---|---|---|
| **T0 - extreme judgement** | The hardest problems only: a judgement still open that a T1 model alone may not solve, where a wrong answer compiles, passes every test and costs money or data | Claude Fable 5.1 · GPT-6 Astra |
| **T1 - judgement** | A decision still open, where a wrong answer compiles and passes tests: money, auth, crypto, concurrency, a schema migration, a cross-layer design, a root cause not yet found, synthesising competing plans | Claude Opus 5.5 · Grok 4.7 · GPT-6.1 Sol |
| **T2 - specified execution** | A slip inside decisions already made and written down: files named, contract quoted, invariants and acceptance checks in the task body, an exemplar to copy | Claude Sonnet 5.5 · Claude Opus 4.8 · Gemini 3.2 Pro High · Grok 4.5 · GPT-6 Luna |
| **T3 - mechanical** | A slip in an edit with no decision in it: a rename, a string or resource sweep, a documentation sync, a formatting pass | Claude Haiku 5.5 · Claude Sonnet 4.6 · Gemini 3.8 Flash High · Grok 4.3 |

**Primary and fallback.** In every tier the Claude models are the recommended (primary) models, and every other pool model of the same tier is a fallback option, named when it matches (§3).

**Placement of the 2026-10-02 additions.** Each Claude model follows its line (Opus in T1, Sonnet in T2, Haiku in T3, Fable in T0), except that a model from before the 5.x line sits one tier **below** its line - Claude Opus 4.8 in T2, Claude Sonnet 4.6 in T3 - until the evidence log (§5) moves it. GPT-6.1 Sol is T1 and GPT-6 Luna T2. **Claude Fable 5.1 and GPT-6 Astra are T0, the most capable models of the pool**; Fable is routed only when the problem is very difficult (§2 steps 4 and 5) and Astra only as its fallback. Every addition is routed with thinking on and extra high effort.

**Placement of the Grok picker additions.** One xAI picker model per Claude line, chosen by version: Grok keeps one model per tier, the latest: Grok 4.7 is T1 (the Opus line), Grok 4.5 is T2 (the Sonnet line) and Grok 4.3 is T3 (the Haiku line). The ladder is a judgement from the version number, not a vendor benchmark, and an uncertain placement goes to the lower tier. Each routing string is the picker name with no effort or thinking switch, because the picker shows none; if one appears it goes into the pool table in the same turn. Grok 4.20 Multi-Agent and Grok Build 0.1 stay out of the pool.

**Placement of the Claude 5.5 line.** The Claude line is the 5.5 line the picker offers: Claude Opus 5.5 (T1), Claude Sonnet 5.5 (T2) and Claude Haiku 5.5 (T3), with Claude Fable 5.1 in T0 (§2 steps 4 and 5). The pre-5.x models keep their tiers. Claude Haiku 5.5 is routed with thinking on and extra high effort, like every addition. A tier keeps only the latest version of each model line, so an older version of a line already in its tier is not in the pool.

The routing string of each model - its configuration included - is in PLANNING_RULES §24.6 and is not repeated
here.

### 2. The recommended model

1. **Tier the task by its hardest step.** A task with an easy phase and a hard phase is two tasks
   (PLANNING_RULES §24.3), never an average.
2. **Tighten before you tier.** When the risk is underspecification, write the missing files, contract,
   invariants and acceptance checks into the task body - that can move a task from T1 to T2 (§24.5). When the
   risk is judgement, it stays T1 whatever is written.
3. **Pick within the tier.** The model the evidence log shows succeeding on this kind of task; with no evidence,
   the first model in its tier row. Between genuine equals the cheaper one wins (§24.5), and the justification
   says so. **Claude Opus 5.5 is first in the T1 row for exactly this reason** — the
   no-evidence default never lands on Claude Fable 5.1 (T0).
4. **Claude Fable 5.1 (T0) is reserved, not routine.** Before naming it, check that the task is genuinely T1 at
   all (step 2) and that Claude Opus 5.5 — or, once re-tiered, Claude Sonnet 5.5 or Claude Haiku 5.5 —
   cannot deliver the outcome. A routing to Fable states in one line why the rest of the Claude line was
   not enough; a routing that cannot say so recommends Opus instead. Step 5 applies to it too.
5. **Claude Fable 5.1 (T0) is reserved for very difficult problems (GPT-6 Astra only as its fallback).** Before naming it, check that the task is a T1 judgement (step 2) and that no T1 model - Claude Opus 5.5 or another T1 candidate - can deliver the outcome. The routing states that in one line, or it recommends a T1 model instead. Every T0 recommendation carries a fallback (§3).

### 3. The fallback

- **Another provider** (§24.4) - never negotiable.
- **The same tier or higher.** A higher tier always matches. The same tier matches unless the evidence log records
  that model failing this kind of task.
- **Never a lower tier.** If fallback notes would make a lower-tier model good enough, the risk was
  underspecification - re-tier the task itself (§2 step 2) and route it again.
- **No candidate left: `Fallback: none - <why>`.** T1 has exactly one candidate from another provider for each
  recommended model, so a single disqualifying row in the log leaves a T1 task without a fallback.
- **T0 always has a fallback.** A Claude Fable 5.1 recommendation never writes `Fallback: none`: its fallback is GPT-6 Astra, the other T0 model, and a T1 model from another provider when Astra is unavailable - the one deliberate exception to "Never a lower tier". GPT-6 Astra is reserved: it is named only as that fallback.

| Recommended | Fallback candidates - same tier first, then higher |
|---|---|
| Claude Fable 5.1 | GPT-6 Astra · then Grok 4.7 · GPT-6.1 Sol (T1 only if Astra is unavailable; never `none`) |
| Claude Opus 5.5 | Grok 4.7 · GPT-6.1 Sol |
| Claude Sonnet 5.5 | Gemini 3.2 Pro High · Grok 4.5 · GPT-6 Luna · then Grok 4.7 · GPT-6.1 Sol |
| Claude Opus 4.8 | Gemini 3.2 Pro High · Grok 4.5 · GPT-6 Luna · then Grok 4.7 · GPT-6.1 Sol |
| Claude Haiku 5.5 | Gemini 3.8 Flash High · Grok 4.3 · then Gemini 3.2 Pro High · Grok 4.5 · GPT-6 Luna · Grok 4.7 · GPT-6.1 Sol |
| Claude Sonnet 4.6 | Gemini 3.8 Flash High · Grok 4.3 · then Gemini 3.2 Pro High · Grok 4.5 · GPT-6 Luna · Grok 4.7 · GPT-6.1 Sol |

### 4. Fallback notes

Written only when the fallback needs something the recommended model would not, in the task body next to the
`Fallback:` line, and in the same edit that records the fallback. They carry:

- **What to read first** - the rule section, KI or exemplar file the recommended model would find on its own.
- **An invariant the evidence log shows this model missing** - stated as the rule, with its section.
- **A narrower scope** - the only files it may edit, or the exact output expected.
- **A check before reporting done** - the command or test that proves the result.

Never generic advice ("be careful", "think step by step"), and never a repeat of the task body.

### 5. Evidence log

A row is added when a routed model fails a task, or clearly succeeds where its placement was in doubt. **Two
failures of the same kind** move that model down a tier for that kind of task, or disqualify it as a fallback for
it - the tier table and the candidates table change in the same turn, and the row says so. A success moves a
model up only once it has repeated on the same kind of task.

| Date | Task (plan and task ID, in prose) | Model | Outcome | What it shows |
|---|---|---|---|---|
| - | No entry yet. | - | - | - |

## Fix / Implementation

**An open migration decision (T1).** A Room schema change whose data mapping is not yet decided
([CORE_RULES.md](../rules/CORE_RULES.md) §13).

- `Recommended: Claude Opus 5.5 · Think ON · Effort Extra High` - a wrong mapping loses the user's library and
  still passes a fresh-install test.
- `Fallback: Grok 4.7` - a T1 model from another provider.
- `Fallback notes:` read CORE_RULES §13 before editing - a version bump, a real `Migration`, an exported schema and
  a passing migration test in the same turn; never `fallbackToDestructiveMigration()`.

**A screen change with its decisions made (T2).** The files are named and the structure copies a named
exemplar screen.

- `Recommended: Claude Sonnet 5.5 · Think ON · Effort Extra High` - every decision is written; the risk is a slip.
- `Fallback: Grok 4.5` - same tier, another provider.
- `Fallback notes:` copy the exemplar's structure; user-visible text goes through the `strings` skill.

**A string sweep (T3).** One new key in every locale folder (the `strings` skill).

- `Recommended: Claude Haiku 5.5 · Think ON · Effort Extra High` - no decision in the edit.
- `Fallback: Gemini 3.8 Flash High` - same tier, another provider. No notes needed.

## Validation

- [ ] Every routing names a pool model with its PLANNING_RULES §24.6 routing string, character for character.
- [ ] The recommended model's tier matches the task's hardest step.
- [ ] The fallback's provider differs from the recommended model's.
- [ ] The fallback is the same tier or higher and not disqualified by the evidence log - or the task says
      `Fallback: none - <why>`.
- [ ] Fallback notes, when present, are concrete: something to read, an invariant, a scope or a check.
- [ ] Each routing carries its own one-line justification, in the routing table and at the head of the task body.
- [ ] A T0 routing says in one line why no T1 model is enough, and it carries a fallback (GPT-6 Astra, or a T1 model from another provider) - never `none`.
