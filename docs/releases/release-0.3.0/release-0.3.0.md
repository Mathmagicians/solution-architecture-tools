# Release 0.3.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.3.0 | 2026-12-12 | 2026-12-30 | `tool-evolves-as-dog-food` |

`archie` holds its own sources to one home per fact, a page takes an anchor and a link to one, a pull and then
a push change no page, a push loses nothing of a page without a line that says so, an issue takes its
components, its parent, and its links from its header, the help of `confluence` and of `jira` says what a
command takes, and a deck starts beside the pictures of its decks. What a command does is in the README; a row
here is where it lives and what proves it. It follows
[release 0.2.0](../archived/release-0.2.0/release-0.2.0.md).

| Feature | The code | Its proof |
|---|---|---|
| A quote over an empty line is one info panel, and a pull reads it back as that quote | `atlassian/Storage`, `FromStorage` | 2026-12-22, `StorageTest`, `FromStorageTest`, `RoundTripTest` |
| An anchor and a link to it: a file places an anchor, a link names a page and its anchor, a pull reads both back, and a page no file holds is named by its title | `atlassian/Storage`, `FromStorage`, `Anchors`, `Lint` | 2026-12-30, `StorageTest`, `FromStorageTest`, `RoundTripTest`, `AnchorsTest`, `LintTest`; not played on a site |
| An anchor and a link to one that a file does not hold stay on the page through `status`, `diff`, `diff <version>`, `pull`, and `push`: an anchor on a line of its own stays whole, also where the element under it leaves the file, one in a line, a heading, or a cell stays at its place, and a link keeps the space of its page | `atlassian/Kept`, `Markdown`, `Pull`, `FromStorage` | 2026-12-30, `KeptTest`, `PlanTest`; not played on a site |
| A link to an anchor names a page by its file or by its title, and a path or an address before an anchor stays a link as typed: what holds a slash is a path. A `)`, a `#`, a `/`, and a `%` of a title are written as an address writes them, and read back | `atlassian/Storage`, `FromStorage`, `Markdown` | 2026-12-30, `StorageTest`, `FromStorageTest` |
| A whole title in a text is one link to its page, in a cell of a table too, and a name that stands in two sets of pages is a link to the page of its own set. A link whose words hold a pair of square brackets is a link | `atlassian/Storage`, `Markdown` | 2026-12-30, `StorageTest`, `ConfluenceTest` |
| A pull keeps a link and an anchor whole on a line, and no line it breaks opens with what opens a block. `archie lint` reads a link that stands over two lines | `atlassian/FromStorage`, `Markdown`, `Anchors` | 2026-12-30, `FromStorageTest`, `AnchorsTest` |
| A push loses nothing of a page without a line. A macro no pull reads stays where its file says what its element says, and one on a line of its own stays above the text written under it; where a push writes the element it stands in, `status` names it on a line `!`, the push is refused, and `push --force` writes the page. A comment stays on words that hold a tag, and one whose words the file breaks is named the same way | `atlassian/Kept`, `FromStorage`, `Plan`, `Confluence` | 2026-12-30, `KeptTest`, `PlanTest`, `ConfluenceTest`; not played on a site |
| A diff after a push is empty: a page a push leaves as it is has no line in `diff`, and a page whose file changed shows the lines that changed and no other | `atlassian/Pull`, `Plan` | 2026-12-30, `RoundTripTest`, on every page of `example/`; not played on a site since 2026-12-18 |
| A push sets what the header of an issue names: its components, its parent where no folder gives one, and its links, by the words the site shows a link with; a link the issue has is not set again, and none is removed. `archie jira show` prints them as a header names them | `atlassian/Issues` | 2026-12-30, `IssuesTest`; not played on a site |
| The help of `archie confluence` and of `archie jira` lists the forms a command takes, the ones its usage answers with, and says what the letter of a line means. Two dashes with no file after them name no page and no issue, and are answered with the usage | `atlassian/Atlassian`, `Confluence`, `Jira`, `Plan` | 2026-12-30, `ArchieTest`, `PlanTest` |
| `archie lint`: the Java sources hold one home per fact, `lint.sources` and `two-facts.txt` | `Lint`, `Sources` | 2026-12-29, `LintTest`, and `DryTest`, which plays it on this repository |
| The jar of a release carries its version, `archie-<version>.jar`, and the line that gets it has one home, the README | `build.gradle`, `Makefile` | `make jar`; the release plays the rest |
| The download brings the compiler `archie lint` reads the sources with | `build.gradle`, `Makefile` | `make download-check` |
| Kroki 0.39.0, which fixes five advisories against 0.38.0 | `defaults.yaml` | the digests of the two tags, read 2026-12-29; played 2026-12-30: `archie diagrams generate` drew the two drawings of `docs/generated/diagrams`, and the mark of each names the images of 0.39.0 |
| A deck gets the folders `slidev.mounts` names beside its decks, and a folder a mount lands in by what it holds | `Slidev`, `Settings`, `Lint` | 2026-12-30, `SlidevMountsTest`, `LintTest`; on Docker by a step of `cicd.yaml`, not played yet: [the map](discovery.md#archie-slidev-what-a-deck-gets-beside-its-decks) |

## Not played in this release

- an anchor, a link to one, and an anchor a push carries, on a site
- a macro no pull reads, the line `!` of it, and the push it stops, on a site
- a diff after a push, on a site
- the components, the parent, and the links a header of an issue names, on a site

## Moved on

What the plan of this release held and the release does not is in the catalog of release 0.4.0, each row in its
state, with its map and the test plan: the decision records mirrored with the status of the change, a push that
knows of a draft, where the version a file last held is kept, two columns with a picture, the people as a
cache, the parity with the scripts and their removal from `data-contracts-poc`, the pull of Jira,
`archie adr export`, `archie nugget` with `list` and `show`, `archie code`, and the pins of a repository. What
the review of the anchors left is in its table Parked, under `archie confluence`.
