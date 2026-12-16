# Modularity as the principle under every architecture pattern - talk

> **Provenance.** YouTube talk *"This may be the MOST important software architecture video"*, from PL Coding
> (`pl-coding.com`). The owner provided it as a local download. The files carry the date **2026-09-07**, which is
> the receipt date; the talk's own publication date is not in the download. Copied into this repository on
> 2026-12-16.
> [`MODULARITY_TALK.srt`](MODULARITY_TALK.srt), beside this file, is the download's **Portuguese machine (ASR)
> transcript**, byte for byte. The talk is spoken in English. The 100 MB video and its audio were not copied,
> because of their size.
>
> **Status: opinion, not a contract.** It is one practitioner's argument, not a ratified standard, and it has no
> authority over this repository's rules: where it disagrees with them, the rules win. The talk ends with an
> advertisement for a paid mentoring programme, which is not part of the argument.

## The argument

Developers learn named patterns - Clean Architecture, MVVM, MVI - and take knowing a pattern for knowing
architecture. Every one of those patterns rests on a few fundamental principles. The talk names cohesion and
coupling among them, but **modularity is the most important**, and it is the one the talk develops.

Its analogy is Lego. Three bricks build almost nothing, because there is no variety. A thousand distinct bricks
build a house, a castle or a car: the more distinct parts there are, the more ways they combine.

## The tips, as the talk states them

1. **A module exists at every scale.** A function, a class, a package and a library are all modules; they
   differ only in scale. A class groups related functions, a package groups related classes, a library groups
   related packages.
2. **Duplicated code is the signal to extract.** A JSON-parsing block repeated in three functions becomes a
   fourth function. The count goes up, and that is the point: one more brick to combine.
3. **Functions that call one another and form a unit are a class.** `readBody`, `parseJson`, `validate` and
   `mapToModel` become a response handler, a mid-level module that can be reused wherever responses are handled.
4. **There is a sweet spot.** Every line could be its own function and every function its own Gradle module;
   that would be maximally flexible and unworkable. More modularity buys flexibility and costs complexity.
5. **The sweet spot is not known up front; it emerges from discipline.** Split when a signal appears, and the
   right level is reached over time.
6. **The signals to split:** duplicated code; a function doing more than one thing, without a single
   responsibility any more; the same for a class; anything that has become unwieldy, too glued together.
7. **What modularity buys:** reuse; less duplication; maintainability (one small `parseJson` rather than a
   300-line function); testability (small units are easy to test, and a unit can be swapped for a test double);
   collaboration (one person on authentication, another on notes, neither breaking the other - as long as the
   dependencies between the modules are arranged correctly and the modules do not know each other);
   scalability; and hidden implementation detail, which is what lowers the cognitive load: a call site shows the
   intent and hides the mechanism.

## What it does not say

No threshold, no line count, no target number of modules and no procedure. It names the signals and argues for the
discipline; any number derived from it belongs to this repository's rules, not to the talk.
