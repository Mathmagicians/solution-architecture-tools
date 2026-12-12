# ADR001: We dig upwards

| | |
|---|---|
| Status | Decided |
| Date | 2026-12-12 |
| Approved by | @Petra.Pickaxe |

## Impact at a glance

| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 3 | 2 | 3 | 3 | 1 | 12 |
| After | 3 | 4 | 4 | 3 | 4 | 18 |
| **Score** | **=** | **+2** | **+1** | **=** | **+3** | **+6** |

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

Every fix so far made the trench deeper: a script per service, a pipeline per developer. Which way do we dig?

## Decision

We dig upwards: every service builds with `make check`, and one pipeline runs it, because one way out is one way
to keep clear. Left behind: a new platform beside the old one; a pipeline per service.

## Consequences

- A service without a Makefile gets one before its next feature, for @Greta.Gnome and @Digby.Spade.
- The scripts on the laptops are removed, a service at a time, for everyone who deployed with them.
