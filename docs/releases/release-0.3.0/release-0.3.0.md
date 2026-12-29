# Release 0.3.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.3.0 | 2026-12-12 | 2026-12-29 | `tool-evolves-as-dog-food` |

The tool runs in the pipeline of a GitOps repository: a change to the architecture decision records is mirrored to
Confluence with the status of the change, Draft, in review for a pull request, Decided for a push to `main`.

It follows [release 0.2.0](../archived/release-0.2.0/release-0.2.0.md). A row here is what is open, and
[the test plan](test-plan.md) says how it is proven.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| The decision records are mirrored from a pipeline, with the status of the change | | Discovery | | | | [map](discovery.md#the-decision-records-are-mirrored-from-a-pipeline-with-the-status-of-the-change) |
| archie confluence, a push knows of a draft | | Discovery | | | | [map](discovery.md#archie-confluence-a-push-knows-of-a-draft) |
| archie confluence, a pull keeps what the file holds | | Discovery | | | | [map](discovery.md#archie-confluence-a-pull-keeps-what-the-file-holds) |
| archie confluence, a quote over an empty line is one info panel, and a pull reads it back as that quote | | Spec green | | | 2026-12-22, `StorageTest`, `FromStorageTest`, `RoundTripTest` | |
| archie confluence, an anchor and a link to it | | Discovery | | | | [map](discovery.md#archie-confluence-an-anchor-and-a-link-to-it) |
| archie confluence, a diff after a push is empty | | Discovery | | | | [map](discovery.md#archie-confluence-a-diff-after-a-push-is-empty) |
| archie confluence and jira, the help says what a command takes | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-help-says-what-a-command-takes) |
| archie confluence, two columns, the picture beside its text | | Discovery | | | | [map](discovery.md#archie-confluence-two-columns-the-picture-beside-its-text) |
| archie confluence and jira, the people are a cache the tool keeps | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-people-are-a-cache-the-tool-keeps) |
| archie confluence and jira, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie jira, the push and pull workflow | | Discovery | | | | [map](discovery.md#archie-jira-the-push-and-pull-workflow) |
| archie, what 0.1.1 left | | Discovery | | | | [map](discovery.md#archie) |
| archie adr export | | Discovery | | | | [map](discovery.md#archie-adr-export) |
| archie nugget, list and show | | Discovery | | | | [map](discovery.md#archie-nugget-list-and-show) |
| archie code, the repositories and their activity | | Discovery | | | | [map](discovery.md#archie-code-the-repositories-and-their-activity) |
| archie lint, the Java sources hold one home per fact | | Spec green | | | 2026-12-29, `LintTest`, `DryTest` | the README, archie lint |
| archie slides, the image the tool brings | | Parked | | | | [map](discovery.md#archie-slides) |

## Parked

What waits beside the rows, each for the release themathmagician names for it.

| Area | What waits | The fact |
|---|---|---|
| the toolchain | Gradle 9.9.4 and Jackson 3.2.4, each with a fresh `gradle/verification-metadata.xml` | advisories are published against 9.7.1 and 3.2.0, three of them critical, read 2026-12-14; which our build reaches is not checked |
| | each GitHub Action named by a full commit SHA | GitHub's hardening guide |
| | `adr-check` and `adr-decide` read `BASE_REF` from the environment | `adr-approve` reads the approver and the branch that way |
| | Gradle's verification by signature; the release published in one step | |
| | the pipeline builds from an empty Gradle home, so a jar `gradle/verification-metadata.xml` does not hold is red in the pull request that brings it | `gradle/actions/setup-gradle` restores the jars Gradle downloaded, its page read 2026-12-29; no build has run from an empty Gradle home |
| archie confluence | a push refuses a page that names a drawing behind its source, and `push --force` sends it | decided 2026-12-14 |
| | a page left out of the sync by a line of its header or a setting | `confluence-sync: children` leaves the page of a folder, and takes its children |
| | a title of several parts in a cell of a table, its ` \| ` written as `\|`, is one link | found on a site: each part that names a page is a link of its own |
| | a title that stands in two sets of pages | a name in a text links to the page of its own set; no test holds two |
| | a changed item of a list is written alone | a part a push keeps or writes is an element of the page, `Kept.java` |
| | played on the test site: a comment on words and under a page, a fence that mirrors a file in a fold, an SVG with a width in a cell, a code block in a cell of a layout | proven on a stand-in, or not at all |
| archie jira | a mention of a person in a comment | whether the token may search people is not checked |
| archie adr | a record that is a page of Confluence too, its status a label in capitals, `{status:<text>:<colour>}` | `review` and `decide` compare a status letter for letter, and do not move such a record |
| | `archie adr review` of a decided record says how it is opened again | |
| archie nugget | a heading of Markdown, `# nugget: the-decision`, reads as a marker | a marker is read by its comment, in any file |
| archie diagrams | a source that cannot be drawn leaves the others drawn, and the command ends red | |
| | a style that turns the drawing itself for a dark page; the options of Kroki as settings | the style the tool brings paints paper under a drawing |
| | `archie diagrams list`; a mirror for the registry of Kroki's images | `adr`, `jira`, and `slidev` have a `list`; `MCR` is a mirror for the decks only |
| archie slidev | the first slide of `archies-journey` is whole in its PDF | `zoom: 0.85`, `docs/slides/archies-journey.md:9` |
| | a make target that exports the decks; folders a setting names mounted beside the decks | `docs/generated/slides` is committed, and no target writes it |
| the download | a checksum per zip on the release, SHA-256 | asked for by a repository that takes the tool, 2026-12-12 |
| Archie's voice | the help of every command but `adr` and `diagrams`, and the line of a section that is off | the lines of `archie adr` have it |
