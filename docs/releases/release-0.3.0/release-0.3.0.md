# Release 0.3.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.3.0 | 2026-12-12 | 2027-01-01 | `tool-evolves-as-dog-food` |

What a command does is in the README; a row here is where it lives and what proves it. The checks of the
release are [its verification](verification.md). It follows
[release 0.2.0](../archived/release-0.2.0/release-0.2.0.md).

<!-- nugget: features -->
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
| Kroki 0.39.0, which fixes five advisories against 0.38.0 | `defaults.yaml` | 2026-12-30, `archie diagrams generate` drew the two drawings, and the mark of each names the images |
| A deck gets the folders `slidev.mounts` names beside its decks | `Slidev`, `Settings`, `Lint` | 2026-12-30, `SlidevMountsTest`, `LintTest`; on Docker by a step of `cicd.yaml`, [ADR004](../../adr/adr004-what-only-docker-shows-is-proven-on-docker.md) |
| What Slidev writes in Docker belongs to the one who runs the tool, and never to root: the image is built for the owner, and the tool makes the folders a mount lands at | `Slidev`, `docs/slides/Dockerfile`, `Makefile` | 2026-12-31, `SlidevTest`; on Docker by the same step, open in [its verification](verification.md) |
| `archie lint` reads the Dockerfile the setting `slidev.dockerfile` names, and holds it to a user that is not root: a last stage that names no `USER` is a finding at its `FROM`, and a last `USER` that is root, by its name or its number, a finding at its line; a `USER` the build names, `USER ${OWNER}`, is none | `Dockerfile`, `Lint` | 2026-12-31, `LintTest`; `DryTest` plays it on the Dockerfile of this repository |
| A release is one build, promoted: `ci` runs on every push, builds the jar and the site once, and hands them to the run; `cd` alone publishes what it takes, the release with its files, the package, and the site, and a file of a release stays as it is | `cicd.yaml`, `Makefile`, [ADR003](../../adr/adr003-toolchain-security-and-dependency-management.md), The pipeline | written 2027-01-01, `make release-stage` and `make release-check` played on a laptop; its runs are open in [its verification](verification.md) |
| archie is one executable, which needs no Java, for Linux, macOS, and Windows: a leg of the job `native` builds it with GraalVM from the jar `ci` staged, on a runner of that machine, and asks it for its version there; it compiles no source, starts no Gradle, and plays no unit test. The zip with a Java, which 0.3.0 brought for Linux, is not built: no Java is taken from this repository | `cicd.yaml`, `Makefile`, `reachability-metadata.json` | written 2027-01-01; on a runner of each machine, open in [its verification](verification.md) |
| GraalVM Community Edition 25.6.5.1 builds the executables, named by its version and held to the SHA-256 of its archive for a machine | `Makefile` | written 2027-01-01; `make graalvm-fetch` on a runner of each machine, open in [its verification](verification.md) |
| A release says how to get archie and names its features: its notes open with the section How to get archie of the README, with that release where the README says the latest, so the button I want Archie of a deck lands on what to do, and go on with this table under the heading Features | `Makefile`, the nugget `get-archie` of `README.md`, the nugget `features` of this overview | 2027-01-01, staged by `make release-stage`, and held by `make release-check`; on a release, open in [its verification](verification.md) |
| How to get archie names no version, so the README of `main` is right at every release: one line takes the wrapper, `archiew`, `archiew.bat`, and `archiew.properties`, from the latest release, and one line the executable of a machine, `archie-<machine>`, saved as `archie` | `README.md`, `Makefile` | written 2027-01-01, `make release-check` holds the staged wrapper to its version and its SHA-256; the lines, open in [its verification](verification.md) |
| A file of a release is held to the build that made it: `cd` attests the jar, the wrapper, and the executables, and `gh attestation verify <file> -R Mathmagicians/solution-architecture-tools` says which run of which commit built it | `cicd.yaml` | written 2027-01-01; on a release, open in [its verification](verification.md) |
| The jar is a package of GitHub Packages, `dk.mathmagicians.tools:archie`, for a build that takes archie as a dependency; Maven Central is not used | `build.gradle`, `Makefile`, `cicd.yaml` | written 2027-01-01, staged by `make gh-packages-stage`; published by `cd`, open in [its verification](verification.md) |
| Behind a proxy of a company, as Artifactory, a machine names its mirror of GitHub once, `ARCHIEW_MIRROR=<base address>/`, and `./archiew` takes the jar of every repository from there; the committed files keep the public address, and a line `url=` of the properties still names the jar | `archiew`, `archiew.bat` | 2027-01-01, `WrapperTest`, which plays `archiew` on a folder as the mirror |
<!-- /nugget -->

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
