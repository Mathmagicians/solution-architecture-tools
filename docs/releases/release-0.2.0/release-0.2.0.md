# Release 0.2.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.2.0 | 2026-12-12 | 2026-12-17 | not started |

The tool runs in the pipeline of a GitOps repository: a change to the architecture decision records is mirrored to
Confluence with the status of the change, Draft, in review for a pull request, Decided for a push to `main`.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| The decision records are mirrored from a pipeline, with the status of the change | | Discovery | | | | [map](discovery.md#the-decision-records-are-mirrored-from-a-pipeline-with-the-status-of-the-change) |
| archie confluence, two columns, the picture beside its text | | Discovery | | | | [map](discovery.md#archie-confluence-two-columns-the-picture-beside-its-text) |
| archie confluence, a diff after a push is empty | | Discovery | | | | [map](discovery.md#archie-confluence-a-diff-after-a-push-is-empty) |
| archie confluence and jira, the help says what a command takes | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-help-says-what-a-command-takes) |
| archie confluence, a pull keeps what the file holds | | Discovery | | | | [map](discovery.md#archie-confluence-a-pull-keeps-what-the-file-holds) |
| archie init, a skill for the pages of Confluence | | Discovery | | | | [map](discovery.md#archie-init-a-skill-for-the-pages-of-confluence) |
| archie init, a skill for one home per fact | | Discovery | | | | [map](discovery.md#archie-init-a-skill-for-one-home-per-fact) |
| archie jira, a comment on an issue | | Discovery | | | | [map](discovery.md#archie-jira-a-comment-on-an-issue) |
| archie confluence, more than one set of pages | | Discovery | | | | [map](discovery.md#archie-confluence-more-than-one-set-of-pages) |
| archie confluence, a list of the tree below | | Discovery | | | | [map](discovery.md#archie-confluence-a-list-of-the-tree-below) |

It follows 0.1.2, the cut. The features parked there, the push and pull workflow, the slides, and the drawings,
wait for the release themathmagician names for each.

## Parked from 0.1.2

What 0.1.2 left open, each with the fact it rests on.

| Area | What waits | The fact |
|---|---|---|
| the toolchain | Gradle 9.9.4, with its SHA-256 in the `Makefile` and a fresh `gradle/verification-metadata.xml` | ten advisories of 2026 are published against 9.7.1, two of them critical, and 9.9.4 is the open-source release that fixes them; read 2026-12-14. Which of them our build can reach is not checked |
| | Jackson 3.2.4, with a fresh `gradle/verification-metadata.xml` | eight advisories are published against 3.2.0, one of them critical, GHSA-m8xf-2cr7-77ph, and 3.2.4 fixes them; read 2026-12-14. Whether our code can reach them is not checked |
| | each GitHub Action named by a full commit SHA | GitHub's hardening guide: "Pin actions to a full-length commit SHA" |
| | `adr-check` and `adr-decide` read `BASE_REF` from the environment | the recipes of `adr-decide` and `adr-approve` read the approver and the branch that way |
| | Gradle's verification by signature | |
| the release | the release published in one step | |
| archie confluence | `archie confluence push` refuses a page that names a drawing behind its source, and `push --force` sends it | decided 2026-12-14; it waits for the tests of the sync, with a stand-in of the site |
| archie diagrams | a style for a dark page that turns the drawing itself, light lines on dark paper | the style the tool brings paints paper under a drawing; it is not seen in a browser, on GitHub, or in Confluence |
| | the options of Kroki as settings, a theme per language | an option reaches Mermaid: the header `Kroki-Diagram-Options-Theme: dark` changed the colours of a drawing, run 2026-12-14 |
| | one SHA-256 for `Diagrams`, `Wrapper`, `Plan`, and `Issues` | each has its own |
| | `archie diagrams list`, the diagrams of the folder, a line each | `archie adr list`, `archie jira list`, and `archie slidev list` are there; `status` names only a drawing behind its source |
| archie confluence | `archie confluence list`, the pages of the folder, a line each | `status` names only what a push changes |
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
| archie slidev | the first slide of `archies-journey` is whole in its PDF | `zoom: 0.85`, `docs/slides/archies-journey.md:9`: the export of 2026-12-16 leaves out the last rows of its table and its button |
| | a make target that exports the decks | `docs/generated/slides` is committed, and no target of the `Makefile` writes it |
| archie diagrams | a mirror for the registry the images of Kroki come from, as `MCR` of `.archie` is one for the image of the decks, `Slidev.java:123` | the settings `diagrams.image` and `diagrams.mermaid-image` name an image whole; an image named with a mirror is not played |
