# Release 0.2.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.2.0 | 2026-12-12 | 2026-12-18 | not started |

The tool runs in the pipeline of a GitOps repository: a change to the architecture decision records is mirrored to
Confluence with the status of the change, Draft, in review for a pull request, Decided for a push to `main`.

It follows [release 0.1.2](../archived/release-0.1.2/release-0.1.2.md), which holds what is built, a line each.
A row here is what is open: the rows 0.1.2 left, in their state, and what the first runs on a site found.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| The decision records are mirrored from a pipeline, with the status of the change | | Discovery | | | | [map](discovery.md#the-decision-records-are-mirrored-from-a-pipeline-with-the-status-of-the-change) |
| archie confluence, the round trip and the history of a page | | Discovery | | | | [map](discovery.md#archie-confluence-the-round-trip-and-the-history-of-a-page) |
| archie confluence, a pull keeps what the file holds | | Discovery | | | | [map](discovery.md#archie-confluence-a-pull-keeps-what-the-file-holds) |
| archie confluence, a diff after a push is empty | | Discovery | | | | [map](discovery.md#archie-confluence-a-diff-after-a-push-is-empty) |
| archie confluence and jira, the help says what a command takes | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-help-says-what-a-command-takes) |
| archie confluence, two columns, the picture beside its text | | Discovery | | | | [map](discovery.md#archie-confluence-two-columns-the-picture-beside-its-text) |
| archie confluence, more than one set of pages | | Discovery | | | | [map](discovery.md#archie-confluence-more-than-one-set-of-pages) |
| archie confluence and jira, the people are a cache the tool keeps | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-people-are-a-cache-the-tool-keeps) |
| archie confluence and jira, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie confluence and jira, the push and pull workflow | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-push-and-pull-workflow) |
| archie lint | | Discovery | | | | [map](discovery.md#rule-the-settings-are-linted-and-a-command-comes-back-red-when-one-fails) |
| archie adr export | | Discovery | | | | [map](discovery.md#archie-adr-export) |
| archie nugget, on a page of Confluence | | Discovery | | | | [map](discovery.md#archie-nugget-on-a-page-of-confluence) |
| archie, what 0.1.1 left | | Discovery | | | | [map](discovery.md#archie) |
| archie diagrams | | Discovery | | | | [map](discovery.md#archie-diagrams) |
| archie slides, the image the tool brings | | Parked | | | | [map](discovery.md#archie-slides) |

How each rule is proven is [the test plan](test-plan.md).

## The work package

A task is done in the repository its row names, in this order.

| Feature | Where | Task |
|---|---|---|
| archie confluence, the round trip and the history of a page | `solution-architecture-tools` | what `get-draft` answers for a page with a draft and for one without, read on a site, then the push that knows of a draft |
| archie confluence and jira, the people are a cache the tool keeps | `solution-architecture-tools` | the cache is git ignored where a section of the site is on by a line of the person |
| archie confluence and jira, what the scripts do today | `data-contracts-poc` | the dry run: `status` on its pages and its issues, beside its scripts |
| | `solution-architecture-tools` | what the Confluence script does beside the sync, a command each: `show`, `markdown`, `attachments`, `moved` |
| archie confluence and jira, the push and pull workflow | `solution-architecture-tools` | `jira diff` and `jira pull`, and a push of Jira refused until a change is pulled |
| | `data-contracts-poc` | the targets follow the commands, `confluence-status`, `confluence-pull`, `confluence-push`, and the README's five steps become pull, edit, push |
| archie lint | `solution-architecture-tools` | a command that reads the settings lints them first |
| | | two findings for a set of pages: the folder of a set is not there, and a set has no `root-page` |
| archie diagrams | `solution-architecture-tools` | a source that cannot be drawn leaves the others drawn |
| archie adr export | `solution-architecture-tools` | `archie adr export`, after the first question of its map |
| archie nugget, on a page of Confluence | `solution-architecture-tools` | a line that embeds a nugget in a page, after the first question of its map |
| archie, what 0.1.1 left | `solution-architecture-tools` | `archie brief` played with `claude`, and `archie check` with a site, with Docker, and with `claude` |
| | | the tool on GitHub Packages under its version |
| | | a checksum per zip on the release, SHA-256, for an install to verify before it unpacks; asked for by `data-contracts-poc`, 2026-12-12 |
| | | `archie slidev` mounts the folders a setting names beside the decks, read only, as `compose.slides.yaml` of `data-contracts-poc` mounts the pictures of another folder into its decks; asked for 2026-12-12 |
| | | the README: each scope with the command that needs it |
| data-contracts-poc takes archie as a dependency | `data-contracts-poc` | `archie.yaml` at the root, with the values the scripts hold today, its settings naming the folders under `docs/atlassian` |
| | | `archiew` and `archiew.properties`, with the version and the SHA-256 of a release that carries the jar |
| | | the targets of `docs/atlassian/Makefile` call the tool |
| | | the proof: each page rendered by the tool as by the script, then the two scripts removed |
| | | `docs/atlassian/README.md` and the README's layout say it |
| archie slides, the image the tool brings | `solution-architecture-tools` | parked: an image of Slidev published with a release, pulled where no Dockerfile is named |

## Parked from 0.1.2

What 0.1.2 left open beside its rows, each with the fact it rests on. Each waits for the release themathmagician
names for it.

| Area | What waits | The fact |
|---|---|---|
| the toolchain | Gradle 9.9.4, with its SHA-256 in the `Makefile` and a fresh `gradle/verification-metadata.xml` | ten advisories of 2026 are published against 9.7.1, two of them critical, and 9.9.4 is the open-source release that fixes them; read 2026-12-14. Which of them our build can reach is not checked |
| | Jackson 3.2.4, with a fresh `gradle/verification-metadata.xml` | eight advisories are published against 3.2.0, one of them critical, GHSA-m8xf-2cr7-77ph, and 3.2.4 fixes them; read 2026-12-14. Whether our code can reach them is not checked |
| | each GitHub Action named by a full commit SHA | GitHub's hardening guide: "Pin actions to a full-length commit SHA" |
| | `adr-check` and `adr-decide` read `BASE_REF` from the environment | the recipes of `adr-decide` and `adr-approve` read the approver and the branch that way |
| | Gradle's verification by signature | |
| the release | the release published in one step | |
| archie confluence | `archie confluence push` refuses a page that names a drawing behind its source, and `push --force` sends it | decided 2026-12-14; not built |
| archie diagrams | a style for a dark page that turns the drawing itself, light lines on dark paper | the style the tool brings paints paper under a drawing; it is not seen in a browser, on GitHub, or in Confluence |
| | the options of Kroki as settings, a theme per language | an option reaches Mermaid: the header `Kroki-Diagram-Options-Theme: dark` changed the colours of a drawing, run 2026-12-14 |
| | one SHA-256 for `Diagrams`, `Wrapper`, `Plan`, and `Issues` | each has its own |
| | `archie diagrams list`, the diagrams of the folder, a line each | `archie adr list`, `archie jira list`, and `archie slidev list` are there; `status` names only a drawing behind its source |
| archie adr | a record that is a page of Confluence too: its status is written as the label of a page, `{status:<text>:<colour>}`, and in capitals | `archie adr list` prints such a status as it stands, and `review` and `decide` compare a status with the settings `adr.draft`, `adr.in-review`, and `adr.decided` letter for letter, so they do not move such a record; found on a repository that takes the tool, 2026-12-14 |
| Archie's voice | the line of a section that is off, each with its own wink | the lines of `archie adr` have it |
| | the help of `init`, `check`, `confluence`, `jira`, `slidev`, `brief`, `nugget`, `wrapper`, and `lint`, and the lines of `archie adr` that are still plain | the help of `archie adr` and of `archie diagrams` is hers |
| | `archie adr review` of a record that is decided says how it is opened again, `archie adr update` | |
| archie confluence, what a push keeps | a comment on words that carry bold, a link, or code stays on them where their line changes | a comment is carried over where its words hold no tag, `Kept.java:22`; `KeptTest` |
| | a comment on words of a page and a comment under a page, played on the test site | proven on a stand-in of a page, `KeptTest`; a comment under a page is no part of the body a push writes, and is not played |
| | a changed item of a list is written alone, and the element under the line `Updated` stays as Confluence holds it | a part a push keeps or writes is an element of the page, so a list is written whole, and the line `Updated` goes with the element under it, `Kept.java` |
| | a fence that mirrors a file, inside a fold | not played |
| archie confluence | a page left out of the sync by a line of its header or a setting | a bare `archie confluence pull` and `push` take every page of the folder; `confluence-sync: children` leaves the page of a folder as it is, and takes its children. Found on a repository that takes the tool, 2026-12-16 |
| | a title of several parts in a cell of a table, its ` \| ` written as `\|`, is one link to that page | found there: each part that names a page is a link of its own. Not checked in the code |
| | what a site shows for an SVG with a width in a cell of a table, and for a code block in a cell of a layout | not checked: the storage format names `<p>` and `<table>` as what a cell of a layout takes |
| archie jira | a mention of a person in a comment | themathmagician, 2026-12-16: nice to have, it waits. Not checked: whether the token may search people, and whether a mention sent as text tells the person |
| archie nugget | a heading of Markdown, `# nugget: the-decision`, reads as a marker, since `#` is a comment elsewhere | a marker is read by its comment in any file, `Nugget`; the comment is not taken from the name of the file |
| archie slidev | the first slide of `archies-journey` is whole in its PDF | `zoom: 0.85`, `docs/slides/archies-journey.md:9`: the export of 2026-12-16 leaves out the last rows of its table and its button |
| | a make target that exports the decks | `docs/generated/slides` is committed, and no target of the `Makefile` writes it |
| archie diagrams | a mirror for the registry the images of Kroki come from, as `MCR` of `.archie` is one for the image of the decks, `Slidev.java:123` | the settings `diagrams.image` and `diagrams.mermaid-image` name an image whole; an image named with a mirror is not played |
