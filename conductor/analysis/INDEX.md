# Analysis Index — Comiqueta

> One-off investigations: root-cause write-ups, cross-project comparisons, audit findings, flow verifications. **Lazy-load** — read only when the current task references one by name.

An analysis document is a **snapshot of an investigation**, not a spec. It may go stale the moment the code changes; that is expected and acceptable. The moment a finding becomes a durable rule or contract, promote it:

| Finding type | Promote to |
|---|---|
| A durable contract or business rule | the relevant KI in `knowledge/` |
| A project-wide rule | `rules/CORE_RULES.md` |
| Work to be executed | a plan in `plannings/` |

The analysis file then stays as provenance — it is never the source of truth.

---

## Available Analyses

| File | When to read |
|---|---|
| [MODULARITY_AUDIT.md](MODULARITY_AUDIT.md) | Where splitting or merging a module would buy something measurable (2026-12-09, `8c45a7f`). Keep the seven modules and do not split `:core`. C1: one comic archive reader in place of three copies that drifted (CB7 and CBT never indexed; the cover is not always the viewer's page 1). C2: make `ARCHITECTURE.md`'s boundaries true and guard them with detekt. C3: package roots for `feature-home` and `feature-settings`. C4: the zoomable page out of `ViewerScreenContent`. All four done, 2026-12-09 and 2026-12-10 |
| [MODULARITY_TALK_REVIEW.md](MODULARITY_TALK_REVIEW.md) | Which tips of the modularity talk ([reference](../references/MODULARITY_TALK.md)) still apply (2026-12-16, `791390d`). Most are already applied by `MODULARITY_AUDIT.md`. Four proposals, all approved 2026-12-16: P1, detekt's complexity rules over `:core` and the features (`:app` only at the time); P2, a guard on the module graph; P3, the four `core.data` packages feature code reaches outside ARCHITECTURE.md line 18, then a wider import guard (one of them is a defect: "Set as cover" writes its files on the main thread); P4, cite the talk from the audit. All four are applied (2026-12-16; P1 to P3 were KI-TBD #14 to #17) |
| [harness-score-gradle-detection.md](harness-score-gradle-detection.md) | T7 draft: Gradle detection gaps to file upstream against harness-score v1.6.5. Not filed. |

---

## How to add an entry

1. Name the file for the question it answers, in `SCREAMING_SNAKE_CASE.md` (e.g. `SYNC_FLOW_AUDIT.md`).
2. Open with the date, the question, and the verdict — an AI reading it should get the conclusion in the first five lines.
3. Add a bullet here: **bolded link** + one sentence + the date it was written.
4. If the analysis produced a durable rule, promote it per the table above and say so in the bullet.
