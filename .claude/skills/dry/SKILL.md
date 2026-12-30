---
name: dry
description: DRY, the architecture principle the constitution of archie adopts, docs/adr/adr000-the-constitution-of-archie.md. Every fact has one home and everything else refers to it by name. Use before adding, reviewing, or documenting anything, and when deciding where a value, a rule, a step, a resource, or a document belongs.
---

# DRY, one place to rule them all

DRY is the principle of architecture the constitution of archie adopts, the nugget `dry` of its record:
`archie nugget docs/adr/adr000-the-constitution-of-archie.md#dry`.

The rules are the `archie-dry` skill's, the one `archie init brief` gives a repository: read it with this one,
every time. This skill holds what is this repository's: the homes of its facts, what is off limits, and its
copies.

## The homes

| Fact | Its one home | Who refers to it |
|---|---|---|
| The rules of one home per fact | the `archie-dry` skill | this skill, the `testing` and the `review-standard` skill, by name |
| The names of the tokens and their scopes | `example/.archie.sample` | the tool, the README, the workflows, by name |
| The account and its tokens | `.archie`, or the environment of a pipeline | the tool reads them for the command it runs; nothing else reads them |
| The settings of a site and their comments | the template `archie.yaml` the tool brings | `archie init`, `Settings`, the example |
| The logo and the greeting | `logo.txt` beside the classes | the tool's help, `make help` |
| The conventions of a page and an issue | the README, How a page is written, and `example/` | the renderers, their tests |
| A word of the command line: a command, a subcommand, a flag | a constant of the class that reads it, `Jira.COMMENT`, `Archie.FILES_FOLLOW` | the dispatch, the help of another class, the tests |
| The names Jira has for what it is sent and answers | `Issues.Field` | `Issues`, `Jira`, `IssueFixtures` |
| The names of the storage format: its macros, their parameters, its tags | `Storage.Name` | `Storage`, `FromStorage`, `StorageFixtures` |
| The marks of Markdown: the ending `.md`, the line of a header, the mark of a title and of a heading, the fence, the bar | `Pages` and `Markdown`, public for the root package | `Slidev`, `Adr`, `Nugget`, the renderers, `FileFixtures` |
| How a refusal lists names | `Refused.listed` | every refusal that names what there is, in both packages, and their tests |
| The format of a line a command prints, the tab between its cells too | a constant of the class that prints it, `Adr.BETWEEN`, `Issues.BETWEEN`, `Slidev.LISTED` | that command, and its tests |
| The names of the JSON Confluence speaks, and where an answer holds what | `InConfluence` | `Plan`, `Push`, `Pull`, `Confluence`, and the fixtures |
| What Docker is asked: its words, and the two commands the decks and the drawings share | `Slidev`, and `Slidev.Docker.up` and `stop` | `Slidev`, `Diagrams`, and their fixtures |
| The statuses of a page the tool knows; the names draw.io has for the parameters of its macro | `Plan`; `Push.Drawio` | `Push`, `FromStorage`, `Trench`, `ConfluenceFixtures` |
| A subcommand more than one command takes; a program the tool calls | `Archie.LIST`, `STATUS`, `DIFF`, and `Atlassian.PUSH`, `PULL`; `Archie.DOCKER`, `GIT` | the class of each command, which names it as its own |
| The SHA-256 of bytes; what a refusal says of a wait that was cut short | `Sha256`; `Refused.INTERRUPTED` | both packages |
| The line that gets archie into a repository | the README, How to get archie | the page `make gh-pages-build` writes, which reads the line from the README |
| That a text of the Java sources stands in one place, and the texts two facts spell alike | the tool's own `archie lint`, by the setting `lint.sources` of `archie.yaml`, and `src/two-facts.txt` | `DryTest`, which plays `archie lint` on the repository in `make check` |
| What a test builds: a file of settings, a line of the command, an issue, a record, a fragment of a page | the `*Fixtures` class of that thing, a factory or a builder | the tests, which type no part of it |
| A skill the tool brings | `.claude/skills/archie-<name>/SKILL.md` of this repository | the build packs it, `archie init` writes it, the code names it by `Brief.skill` |
| The version | the git tag; the next minor or major, the line `release` of `gradle.properties` | Gradle, `make version`, the release |
| How anything runs | the Makefile | humans, every workflow step, the README's commands |
| What we do and how | README | `CLAUDE.md` and the skills point at it and never restate it |
| A release's features, their states, and gate dates | the overview's catalog in `docs/releases/<folder>/`, headed `# Release <version>` | the folder's phase files, by link; a feature's rules are its map's |
| A release's branch | the overview's **Branch** cell | the sync, the milestone, the maps and the skills by "the release's branch"; `git` and `gh` by `BRANCH` |
| History | git, written by themathmagician | agents read: `status`, `diff`, `log`, `show` |

## Off limits for agents

- `.archie` and `.env*`: never read, never opened, never sourced. `make` carries the values into the one
  command that needs them, and that is the whole contact.
- Git writes: no `add`, `commit`, `push`, `pull`, `checkout`, `rebase`, `tag`, `stash`, `config`, no branch
  changes. Staging is themathmagician's.
- `.claude/settings.json`: themathmagician's guard. A rule that blocks a task is a finding, never an edit.

## The copies of this repository

The logo's path stands in the Makefile and in the tool, and the names of the skills the tool brings in
`build.gradle` and in the code. The `testing` skill says where the drift of a copy is proven.

## In review

The `review-standard` skill checks every change against this skill and `archie-dry`, and ranks what it finds.
