---
name: interfaces
description: "An interface is used only when more than one implementation is already used, or another implementation is highly likely to be used in the future - otherwise the type is the concrete class. Use when declaring, extracting or reviewing any interface - a repository, service, data source or any other abstraction."
---

# Interfaces

Full spec (source of truth) - [CORE_RULES.md](../../../conductor/rules/CORE_RULES.md) §5.4.

- **Avoid unneeded interfaces.**
- **An interface is justified only when** more than one implementation is already used, or another implementation
  is highly likely to be used in the future.
- **Otherwise the type is the concrete class** - an interface with a single implementation and no realistic second
  one is indirection without payoff.
- **"Used" means exercised, not shipped.** These count as a second implementation: a hand-written fake standing
  in for a boundary a plain JVM unit test cannot cross (database, file system, platform API, the clock); an implementation reached
  through a sub-interface; a narrow role interface a wider class also implements. A fake that only satisfies an
  interface no test needs does not count.
- **Exception - a layer the caller may not see**: an interface stays with one implementation when its caller must
  not import the implementation's layer - `core/data` from domain code; a repository, Room or the worker package
  from a ViewModel. A use case with one implementation, in a layer its caller may already see, is its class.
- **An existing interface is not removed as a side effect of unrelated work**: removing one is its own change,
  backed by the search that shows nothing implements it.
