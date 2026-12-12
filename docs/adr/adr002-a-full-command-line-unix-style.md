# ADR002: A full command line, unix style

| | |
|---|---|
| Status | Decided |
| Date | 2026-12-12 |
| Approved by | @themathmagician |

## Impact at a glance

| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 2 | 3 | 3 | 3 | 2 | 13 |
| After | 4 | 4 | 4 | 3 | 4 | 19 |
| **Score** | **+2** | **+1** | **+1** | **=** | **+2** | **+6** |

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

The scripts take a mode as a flag, `--apply`, `--render`, `--pull`, and each script has its own. The tool grows
areas, Confluence, Jira, decision records, slides, and it runs for a person at a terminal and in a pipeline. What
does a command look like, so that a user who knows one knows them all, and a pipeline runs it as a person does?

## Decision

Everything the tool does is a command, and a command reads as `gh` reads:
`archie <command> <subcommand> [flags] [--] [<file>...]`, because an architect has `git` and `gh` in the
fingers already.

- What a command gives goes to standard output, what it has to say to standard error.
- It ends with 0 when it did what it was asked, 1 when it did not, and 2 for a command or a flag it does not know.
- `--help` works after every command, and says the usage, the subcommands, the flags, and an example. `--` ends
  the flags.
- A plan before a write: `status` prints what `push` does, a line per thing with a sign, and writes nothing.
- A step of a record's way is a command the pipeline runs: `archie adr review` in a pull request,
  `archie adr decide` on a merge to `main`.
- What runs in Docker has `up`, `check`, and `down`.
- A question is asked of a person at a terminal only, and has an answer without one.

Left behind:

- a mode as a flag, as the scripts have it: a write hides behind an option
- a step that is a click, or a script of the pipeline: a person cannot run it at a terminal
- a prompt a command waits at: a pipeline cannot answer it

## Consequences

- A command chains: `archie adr list | grep Draft`.
- A pipeline runs the tool as a person does, and a command that ends red fails the job.
- The logo is for a terminal; piped output is text only.
- A new area is a new command, with the same shape and its own help.
- A command that is not built yet says so, and ends with 1.
