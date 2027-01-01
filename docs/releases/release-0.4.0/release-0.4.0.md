# Release 0.4.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.4.0 | 2026-12-30 | 2026-12-30 | not started |

The tool runs in the pipeline of a GitOps repository: a change to the architecture decision records is mirrored to
Confluence with the status of the change, Draft, in review for a pull request, Decided for a push to `main`.

It follows release 0.3.0. A row here is what is open, and [the test plan](test-plan.md) says how it is proven.

<!-- nugget: features -->
| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| The decision records are mirrored with the status of the change | | Discovery | | | | [map](discovery.md#the-decision-records-are-mirrored-with-the-status-of-the-change) |
| archie confluence, a push knows of a draft | | Discovery | | | | [map](discovery.md#archie-confluence-a-push-knows-of-a-draft) |
| archie confluence, a pull keeps what the file holds | | Discovery | | | | [map](discovery.md#archie-confluence-a-pull-keeps-what-the-file-holds) |
| archie confluence, two columns, the picture beside its text | | Discovery | | | | [map](discovery.md#archie-confluence-two-columns-the-picture-beside-its-text) |
| archie confluence and jira, the people are a cache the tool keeps | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-people-are-a-cache-the-tool-keeps) |
| archie confluence and jira, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie jira, the push and pull workflow | | Discovery | | | | [map](discovery.md#archie-jira-the-push-and-pull-workflow) |
| archie, what 0.1.1 left | | Discovery | | | | [map](discovery.md#archie) |
| archie adr export | | Discovery | | | | [map](discovery.md#archie-adr-export) |
| archie nugget, list and show | | Discovery | | | | [map](discovery.md#archie-nugget-list-and-show) |
| archie code, the repositories and their activity | | Discovery | | | | [map](discovery.md#archie-code-the-repositories-and-their-activity) |
| archie lint, the pins of a repository | | Discovery | | | | [map](discovery.md#archie-lint-the-pins-of-a-repository) |
| archie slides, the image the tool brings | | Parked | | | | [map](discovery.md#archie-slides) |
<!-- /nugget -->

## Parked

What waits beside the rows, each for the release themathmagician names for it.

| Area | What waits | The fact |
|---|---|---|
| the toolchain | Gradle 9.9.4 and Jackson 3.2.4, each with a fresh `gradle/verification-metadata.xml` | advisories are published against 9.7.1 and 3.2.0, three of them critical, read 2026-12-14; which our build reaches is not checked |
| | `adr-check` and `adr-decide` read `BASE_REF` from the environment | `adr-approve` reads the approver and the branch that way |
| | Gradle's verification by signature; the release published in one step | |
| | the pipeline builds from an empty Gradle home, so a jar `gradle/verification-metadata.xml` does not hold is red in the pull request that brings it | `gradle/actions/setup-gradle` restores the jars Gradle downloaded, its page read 2026-12-29; no build has run from an empty Gradle home |
| archie init | an `archie.yaml` that is there gets the comments of the template of the tool that runs, and keeps its values | `archie init` leaves a file that is there, but for the line `enabled`; a comment sets nothing, so a file of an older template runs as it is; asked for by a repository that takes the tool, 2026-12-30 |
| archie lint | a bug to resolve: a link to a heading of its page, `[the ladder](#The-ladder)` under `## The ladder`, is named as leading to an anchor no file places, and a pull writes that link where a colleague linked to the heading in Confluence | `Anchors.placed` reads the marks `<a name>` alone, and a pull writes the `ac:anchor` of a link as it is, `FromStorage.java`; the links read are the words of the heading joined by dashes, with their capitals; Atlassian's pages on links and on the macro `anchor` name no rule for the anchor of a heading of Cloud, read 2026-12-31; found by a repository that takes the tool, 2026-12-31 |
| archie confluence | a push refuses a page that names a drawing behind its source, and `push --force` sends it | decided 2026-12-14 |
| | a page left out of the sync by a line of its header or a setting | `confluence-sync: children` leaves the page of a folder, and takes its children |
| | `status`, `diff`, `pull`, and `push` take more than one file, as `render` does | each takes one, and a second is answered with the usage, which the help lists since 0.3.0 |
| | a changed item of a list is written alone | a part a push keeps or writes is an element of the page, `Kept.java` |
| | played on the test site: a comment on words and under a page, a fence that mirrors a file in a fold, an SVG with a width in a cell, a code block in a cell of a layout, an anchor and a link to one, an anchor a push carries, a macro no pull reads, and a diff after a push | proven on a stand-in, or not at all |
| | a link that has no words of its own, and shows the title of its page, stays where the file changes the words around it | `Kept.A_LINK_ON_WORDS` carries a link by the words of its body, plain text or not; which form a site writes is not checked, and no test plays on a site |
| | what a colleague set on a cell or a paragraph stays where the file changes that element: the colour and the merge of a cell, the alignment of a paragraph, a line break within a paragraph, two paragraphs in a cell | an element whose words change is written as the file renders it, `Kept.of`, but for the layout of a table; a pull reads no attribute of them and a line break as a space, and which of them the editor of a site writes on every element is not checked: a list that is too long refuses a push that loses nothing |
| | an anchor a file typed before 0.3.0, which a push wrote as text, becomes the macro | the text reads as the macro reads, so the page keeps the text and `status` has no line; nothing of the page is lost, and whether such a page exists is not checked |
| | a file names the space of a page of another space | a pull writes the title of that page alone, and a link a file adds leads to the page of that title in the space of the pages; a link the page holds keeps its space, `Kept.asThePageHoldsIt`; how a file writes a space is not decided |
| archie jira | a mention of a person in a comment | whether the token may search people is not checked |
| | played on a site: the components, the parent, and the links a header names, and `archie jira show` of them | proven on a stand-in; which end of a link the words `blocks` show is read from Atlassian's page on the model of a link, 2026-12-30 |
| | a line taken out of a header takes its component or its link off the issue | a push sets what a header names and removes none, as it removes no page |
| archie adr | a record that is a page of Confluence too, its status a label in capitals, `{status:<text>:<colour>}` | `review` and `decide` compare a status letter for letter, and do not move such a record |
| | `archie adr review` of a decided record says how it is opened again | |
| archie nugget | a heading of Markdown, `# nugget: the-decision`, reads as a marker | a marker is read by its comment, in any file |
| archie diagrams | a source that cannot be drawn leaves the others drawn, and the command ends red | |
| | a style that turns the drawing itself for a dark page; the options of Kroki as settings | the style the tool brings paints paper under a drawing |
| | `archie diagrams list`; a mirror for the registry of Kroki's images | `adr`, `jira`, and `slidev` have a `list`; `MCR` is a mirror for the decks only |
| archie wrapper | the pin of a repository moves to a named release from the archie the repository runs, without a download by hand, its SHA-256 held to the release | `archie wrapper` takes no version, and writes the pin of the archie that runs it: the jar of the next release is on the machine first; asked for by a repository that takes the tool, 2026-12-31 |
| archie slidev | one slide of a deck is written as a PNG | `archie slidev export [<deck>...]` gives a deck as a PDF and a PowerPoint, and takes no format and no slide; asked for by a repository that takes the tool, 2026-12-31 |
| | the first slide of `archies-journey` is whole in its PDF | `zoom: 0.85`, `docs/slides/archies-journey.md:9` |
| | a make target that exports the decks | `docs/generated/slides` is committed, and no target writes it |
| the executable | a command beyond its version is played by the executable of each machine: one that reads the settings, one that calls a site, and `archie lint` of the Java sources | a leg of the job `native` asks the executable for its version alone, and the unit tests play on the jar |
| | an executable for Linux on arm64, and for an Intel Mac | GraalVM Community Edition 25.6.5.1 has an archive for Linux on arm64 and none for an Intel Mac; such a machine runs `archiew` |
| Archie's voice | the help of every command but `adr` and `diagrams`, and the line of a section that is off | the lines of `archie adr` have it |
