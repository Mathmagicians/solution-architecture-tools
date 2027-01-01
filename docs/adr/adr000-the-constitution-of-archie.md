# ADR000: The constitution of archie

| `[0]-[0]` | kept by `archie adr` |
|---|---|
| Status | In review |
| Created | 2026-12-30, @themathmagician |
| Approved by | Pending |

## Preamble

<!-- nugget: preamble -->
archie is a command line for a solution architect, whose work is with people: the developers and their tickets,
the colleagues who edit a page, the board that approves a decision. What the architect writes for them, a
record, a page, an issue, a deck, is Markdown in a repository, where git keeps it and a pull request reviews it.
archie takes it to where they read it, Confluence, Jira, a browser, and brings back what they changed there.

A team gives archie its pages, its issues, and its tokens. archie holds itself to this constitution, so that
the team can.
<!-- /nugget -->

## Impact at a glance

| Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|
| **+1** | **=** | **+2** | **=** | **+1** | **+4** |
| 3 to 4 | 3 to 3 | 3 to 5 | 3 to 3 | 3 to 4 | |

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The bold number is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

archie writes to what a team shares: pages colleagues edit in Confluence, issues developers work in Jira, records
a pull request decides. It grows by areas and by commands, and a file a team committed with one release is read
by the next.

A rule of its design that is said feature by feature is said again with the next one, and a gap against it is
weighed against a date.

Which rules hold for every command and every feature, without being asked?

## Decision

Four rules are the constitution of archie. They hold for every command and every feature, in a release and in a
fix, because a team trusts a tool that writes to its pages for what the tool never does.

<!-- nugget: the-constitution -->
| Rule | Holds when |
|---|---|
| **A round trip changes nothing** | a pull and then a push change no page, and a push and then a pull no file; what a push sets, a command reads back |
| **Nothing breaks, and nothing is lost** | a file, a setting, and a command line of the release before give what they gave; what a page or an issue holds and its file cannot stays there, or the push is refused and names it; a push is all or nothing |
| **A command reads as `git` and `gh` read** | `archie <command> <subcommand> [flags] [--] [<file>...]`; a plan before a write; one word, one shape, and one order for one thing in every area; an argument that names nothing is refused, never taken as everything |
| **The help says what a command takes** | `--help` after every command lists each form it takes, its flags, what the sign of a line it prints means, and an example; a refusal answers with the forms the help lists; the README says the same |
<!-- /nugget -->

- None of the four is asked, traded for a date, or parked.
- A gap against one is a defect of the release it is found in: it is fixed test first, in the change that finds
  it.
- A design that cannot hold one stops before the code, and is decided with its facts.
- A feature is held to the four three times: in its map before it is built, by a test that was red, and in its
  review.
- A decision record binds as the four do. A change is done when it holds every record of `docs/adr` it reaches,
  and its report names each with the line it holds. A change that cannot hold a record stops before the code:
  the record is changed first, and decided again.
- The grammar and the help are [ADR002](adr002-a-full-command-line-unix-style.md), and what a page and an issue
  hold is the [README](../../README.md#how-a-page-is-written).

One principle of architecture is adopted with the four:

<!-- nugget: dry -->
**DRY, one home per fact.** A text, a value, a rule, a step, and a document stand in one place, and every other
place refers to it by name. [`archie lint`](../../README.md#archie-lint) holds the Java sources to it, and the
tool lints the repository it is built in.
<!-- /nugget -->

Left behind:

- a rule said per feature, in its map: the feature between two that say it ships without it
- a gap listed as a finding, or parked for a release: a release ships a command that breaks the rule
- a rule held by review alone: the gap is found after the feature is built

## Consequences

- A feature is larger: its round trip is a test, `RoundTripTest` plays every page of `example/`, and each form
  it takes is in its help and in the README.
- A push that would lose what a file cannot hold is refused: `status` names it on a line `!`, and
  `push --force` is the word that writes it.
- A file, a setting, and a command line a team committed with one release give the same with the next: the
  tests of the release before stay as they are.
- A user who knows one command knows the next: its shape, its plan before a write, its help.
- What a site holds and no file can, as a macro the tool does not read, is a case of every feature of the sync
  before its first line.
- A text a class types a second time is red in `make check`: `DryTest` plays `archie lint` on this repository.
