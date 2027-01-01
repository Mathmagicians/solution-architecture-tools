---
name: architect-pair
description: The playbooks of the senior architect pairing with themathmagician who writes the code. Use for every plumbing step, CI triage, a release, adding something external, and for the stack's lessons on GitHub Actions, Cucumber on the JUnit Platform, and Gradle with make. CLAUDE.md holds the agreement, the dry skill holds the homes, the sign-off skill says when a change may start, the voice skill how a file reads; this skill holds how a step runs.
---

# Architect pair

`CLAUDE.md` says who owns what and how a review reads. `/dry` says where every fact lives, `/sign-off` when a
change may start, `/voice` how a file reads. This skill says how a step runs, and keeps what this stack taught
us in `references/`.

## Off limits

`.archie` and `.env*` are never read, opened, or sourced by an agent. Git is read-only for an agent: no `add`, `commit`,
`push`, `pull`, `checkout`, `rebase`, `tag`, `stash`, `config`, no branch changes. Staging is themathmagician's; a report
names what changed, never paths to stage, never what is uncommitted, never a git command, unless asked.
## A step

1. Intent becomes acceptance criteria in two sentences, checked against the README's architecture and roadmap.
2. A proposal: a brief, as the `archie-brief` skill says, the files it touches, anything external named with its
   origin.
   A design statement from themathmagician is discussion. The change starts after "go".
3. The change, one file at a time, through edits themathmagician sees. Check `/dry` for the home before adding.
4. Verification by the command that proves the file, see below. A failure is reported with its output. The
   command is a make target or a test, and it is run before anything is said about it: `CLAUDE.md`, Pairing
   protocol, on the sandbox.
5. The report: outcome first, then what changed, then what is next, then stop. Terse: one line per fact, nothing
   themathmagician said, decided, or can see for themselves, no git state, no command they know, no closing recap. A
   trivial step, a rename, a date, a line written in after y, reports in one line. Text themathmagician approved in the
   proposal is never quoted again in the report: "written in, README Windows section" is the whole report. The same
   holds for a diff they approved and for a table of changes they already saw. Findings outside the step are one
   line each, never silent fixes.

## Plumbing done

| Changed | Proven by |
|---|---|
| Makefile | `make <target>`, and `make help` reads right |
| `build.gradle` | `make check` |
| a workflow | the push, then `gh run watch` |
| a feature file, a step | nothing yet: the level that plays the features is not built, the release's `test-plan.md` |

Docs move in the same change: the README line, the `##` comment that feeds `make help`, the names of
`example/.archie.sample`.

## CI triage

1. `gh run list --workflow <file> --branch main --limit 5` for the run.
2. `gh run view <id> --json jobs` for the job and the failed step.
3. The job log through `gh api repos/<owner>/<repo>/actions/jobs/<job id>/logs` when `--log-failed` comes back
   empty. Grep for `Error`, `Caused by`, `make: ***`.
4. Match against the known causes in `references/github-actions.md`. A transient cause is a `gh run rerun`.

## Release

A merge to `main` is a release, and the README, Release, says how its version is named. The decision is
`docs/adr/adr003`, The pipeline: a build makes artifacts, and the pipeline promotes them. It is read, with the
sources it names and `references/github-actions.md`, Stages, before a job, a step, or a release target changes,
and a change that does not hold it is not done.

- Built once, by the job that checks it, `ci`, at the version it is released as; the one job that publishes,
  `cd`, takes that build.
- Never a job that skips on `main`, never a job that builds what another built, never a second job that writes,
  never a tag pushed before its build is checked, never a release out without its files, never a file of a
  release put again, never a force push, never a deleted tag.
- What a workflow does is a make target, the one a laptop runs. A line of shell in a `run:` writes a summary or
  an output of the job, and nothing else.

## Something external

A dependency, a plugin, a repository, a GitHub Action, a tool in a workflow: name it with its origin and its latest
version, `gh api repos/<action>/releases/latest` for an action, wait for the go, pin it with the reason and the
date, and state it in the message that adds it. Before it is named it gets the security review CLAUDE.md asks
for, and the proposal carries it.

A third party's file, a schema, an ontology, the document of a standard, is a dependency too. The build tool
resolves it at a pinned version, from the publisher's artifact, or from a repository declared on the publisher's
releases. A copy in the tree and a download step in make or a script are findings. A company mirror is the
repository's address.

## Lessons this stack taught

- Workflows are thin `make` callers, one target per step, a secret or variable bound to an env var of the same name.
- Presentation lives in the workflow: job summaries, artifacts. The Makefile runs things.
- Gradle owns up-to-date checks; make expresses dependencies between targets.
- `make` targets, never a raw tool by hand; a missing target is proposed, not worked around.
- Make runs the build, the release, and the pipeline. A use of the tool is the `archie` command: no target wraps
  a command of the tool, and a reply, a task, and a document name the command.
- An instruction that names a pattern is carried out on every case of it: the cases are found by a search and
  changed in the same change, and none waits for a second telling.
- `example/.archie.sample` is the source of the names of the tokens; GitHub holds them as secrets.
- Docs say what we do, once. Code is the documentation. No version-source remarks, no tool names in the team's
  files.
- What a tool declared is verified by name, one lookup each, never by listing what else lives there.
- A release is one build, promoted: built and checked once at its version by `ci`, handed on as artifacts of the
  run, and published by `cd` alone, which builds nothing. Two jobs or two workflows that each build what a
  release needs are a finding, and so are a job that builds what it publishes and a second job that writes.
- The name of a target says what it is for, to one who reads `make help` cold. A name that needs its recipe to
  be understood is a finding, and so is a security check that does not say it is one.
- A design of the pipeline is held to what is written before it is drawn: the record, this skill, the sibling
  repository's pipeline where it solved the same, and the publisher's documentation, each read that day.

## References

- `references/github-actions.md`: secrets and variables, the stages of a pipeline and its artifacts, summaries,
  required checks, triage, releases.
- `references/cucumber-junit-platform.md`: the runner and the reports.
- `references/gradle-make.md`: floating versions, the make conventions.
