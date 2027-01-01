# References Index — Comiqueta

> Static, slow-changing reference material: external API specs, catalogues, hardware specs, dependency maps. **Lazy-load** — read only when the current task requires it.

---

## Available References

- **[ComicInfo.xsd](ComicInfo.xsd)**: the published schema of `ComicInfo.xml` (version 2.0, MIT, from the Anansi
  Project), with its source inside the file. Read it before parsing another field of that file or changing what a value
  of one means.
- **[MODULARITY_TALK.md](MODULARITY_TALK.md)**: a talk arguing that modularity is the principle under every
  architecture pattern, with its split signals, its provenance and its status (opinion, not a contract). The
  verbatim Portuguese machine transcript is [MODULARITY_TALK.srt](MODULARITY_TALK.srt). Read it before a modularity
  audit or a proposal that cites the talk ([MODULARITY_TALK_REVIEW](../analysis/MODULARITY_TALK_REVIEW.md)).
- **[UMP_REFERENCE.md](UMP_REFERENCE.md)**: Google's reference for the ad consent SDK (User Messaging Platform 4.0.0),
  quoted where the app relies on it: what `canRequestAds()`, the consent statuses and the privacy options form
  actually promise, and what a debug geography needs. Read it before changing how consent gates ads or Settings'
  privacy entry.

---

## How to add an entry

1. Place the file in `conductor/references/` (relative paths inside it resolve from this directory).
2. Add a bullet here: **bolded link** + one sentence of "what's in it / when to read".
3. Update any rule that points at the old path.
4. KI Sync (`CORE_RULES §6`) is not required for reference moves *unless* a KI links the file directly.

## What belongs here vs. elsewhere

| Material | Lives in |
|---|---|
| Perpetual catalogues, hardware specs, external API specs | `references/` |
| One-off investigations, audits, root-cause write-ups | `analysis/` |
| Step-by-step implementation plans | `plannings/` |
| Reusable prompt templates | `templates/` |
| Procedural runbooks (`/clean`, `/remove-filter`) | `workflows/` |
| Per-feature contracts an AI must read before editing | `knowledge/` (KIs) |
| Global, project-wide rules | `rules/` |
