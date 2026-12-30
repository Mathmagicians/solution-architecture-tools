# Release 0.3.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.3.0 | 2026-12-12 | 2026-12-30 | `tool-evolves-as-dog-food` |

What a command does is in the README; a row here is where it lives and what proves it. The checks of the
release are [its verification](verification.md). It follows
[release 0.2.0](../archived/release-0.2.0/release-0.2.0.md).

| Feature | The code | Its proof |
|---|---|---|
| A quote over an empty line is one info panel | `atlassian/Storage`, `FromStorage` | 2026-12-22, `StorageTest`, `FromStorageTest`, `RoundTripTest` |
| An anchor and a link to one: placed, linked by a file or a title, pulled, and linted | `atlassian/Storage`, `FromStorage`, `Markdown`, `Anchors`, `Lint` | 2026-12-30, `StorageTest`, `FromStorageTest`, `RoundTripTest`, `AnchorsTest`, `LintTest` |
| An anchor, a link to one or to a page, and a comment a file does not hold stay on the page | `atlassian/Kept`, `Pull` | 2026-12-30, `KeptTest`, `PlanTest` |
| A whole title, a name of two sets of pages, and words with square brackets are a link each | `atlassian/Storage`, `Markdown` | 2026-12-30, `StorageTest`, `ConfluenceTest` |
| A pull breaks no line within a link or an anchor, nor before what opens a block | `atlassian/FromStorage`, `Markdown` | 2026-12-30, `FromStorageTest` |
| A paragraph a colleague opens with the mark of a block comes back as that paragraph: a backslash before the mark | `atlassian/FromStorage`, `Markdown`, `Storage` | 2026-12-30, `RoundTripTest` |
| A table whose rows change in its file keeps its layout and the widths of its columns | `atlassian/Kept` | 2026-12-30, `KeptTest` |
| A push loses nothing of a page without a line, a macro and an element no pull reads: the letter `!`, the refusal, and `push --force` | `atlassian/Kept`, `FromStorage`, `Plan`, `Confluence` | 2026-12-30, `KeptTest`, `PlanTest`, `ConfluenceTest` |
| A diff after a push is empty | `atlassian/Pull`, `Plan` | 2026-12-30, `RoundTripTest`, on every page of `example/` |
| The header of an issue names its components, its parent, and its links, and `archie jira show` prints them | `atlassian/Issues` | 2026-12-30, `IssuesTest` |
| The help of `confluence` and of `jira` lists every form, and two dashes with no file are answered with the usage | `atlassian/Atlassian`, `Confluence`, `Jira`, `Plan` | 2026-12-30, `ArchieTest`, `PlanTest` |
| `archie lint` holds the Java sources to one home per fact | `Lint`, `Sources` | 2026-12-29, `LintTest`, and `DryTest`, which plays it on this repository |
| The jar of a release carries its version, `archie-<version>.jar` | `build.gradle`, `Makefile` | `make jar` |
| The download brings the compiler `archie lint` reads the sources with | `build.gradle`, `Makefile` | `make download-check` |
| Kroki 0.39.0, which fixes five advisories against 0.38.0 | `defaults.yaml` | 2026-12-30, `archie diagrams generate` drew the two drawings, and the mark of each names the images |
| A deck gets the folders `slidev.mounts` names beside its decks | `Slidev`, `Settings`, `Lint` | 2026-12-30, `SlidevMountsTest`, `LintTest`; on Docker by a step of `cicd.yaml`, [ADR004](../../adr/adr004-what-only-docker-shows-is-proven-on-docker.md) |

## Decided in this release

| Record | Decides |
|---|---|
| [ADR000](../../adr/adr000-the-constitution-of-archie.md) | the constitution of archie: the four rules every command and every feature holds, and DRY, the principle of architecture it adopts |
| [ADR004](../../adr/adr004-what-only-docker-shows-is-proven-on-docker.md) | what only Docker shows is proven on Docker, by a step of the pipeline |

## Not played in this release

No test plays on a site, so these wait for one:

- an anchor, a link to one, and an anchor a push carries
- a macro no pull reads, the line `!` of it, and the push it stops
- a diff after a push, played last on 2026-12-18
- the components, the parent, and the links a header of an issue names

## Moved on

The catalog of release 0.4.0 holds what the plan of this release held and the release does not, each row in its
state, with its map. What the review of the anchors left is in its table
Parked, under `archie confluence`.
