---
name: dry
description: The constitution of this repository. Every fact has one home and everything else refers to it by name. Use before adding, reviewing, or documenting anything, and when deciding where a value, a rule, a step, a resource, or a document belongs.
---

# DRY, one place to rule them all

Every fact has one home. Everything else refers to it by name, never by copy. A second copy of the same knowledge
is the trigger to extract, and the question before writing anything is: where does this already live?

A fact that is someone else's has its home with them: we refer to it by a pinned version and never copy it.

## The homes

| Fact | Its one home | Who refers to it |
|---|---|---|
| The names of the tokens and their scopes | `example/.archie.sample` | the tool, the README, the workflows, by name |
| The account and its tokens | `.archie`, or the environment of a pipeline | the tool reads them for the command it runs; nothing else reads them |
| The settings of a site and their comments | the template `archie.yaml` the tool brings | `archie init`, `Settings`, the example |
| The logo and the greeting | `logo.txt` beside the classes | the tool's help, `make help` |
| The conventions of a page and an issue | the README, How a page is written, and `example/` | the renderers, their tests |
| The version | the git tag | Gradle, `make version`, the release |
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

## Unavoidable copies

Across languages and tools a copy cannot be a reference: the logo's path stands in the Makefile and in the tool.
The copy names its source in a comment, and the `testing` skill says where its drift is proven.

## DRY reads before it writes

- `grep` for the pattern before declaring it new.
- Search for an existing step before writing one, and for a parameter type before a second step text.
- The constant that logs a line before a test retypes it: the pattern is built from the message, and read by the
  first and the last group, so a placeholder added in the middle changes nothing.
- A rule in the README before a rule in a comment, a comment before a rule in the chat.

## The documents follow the code, unasked

A change that makes a document say what is no longer so changes the document in the same change: the README's
commands and tables, a command's help, the Makefile's `##` comments, the plan, a skill. It is never an open
question and never a task for themathmagician; the report names the lines that changed.

## DRY shapes the architecture

A rule of a page lives in one class, and a command calls it. Duplication across two commands is a missing class
they share.

## In review

The `review-standard` skill checks every change against this skill and ranks what it finds.
