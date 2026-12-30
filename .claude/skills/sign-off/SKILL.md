---
name: sign-off
description: What counts as a go and what does not. Use before every change to a file, owned or not, before acting on a question, a design statement, a failing command, or a gap noticed on the way, and when a fix or a skeleton is asked for. The rule broken most often, so it has its own file.
---

# Sign-off

A change starts after a go on that change. Everything else is discussion, and discussion gets a proposal and a
full stop.

## A go

- "do it", "go", "make the stubs", "you do it", "fix it".
- "y" or "ok", covering the proposal just made and nothing after it. A sentence after the "y" that opens a new
  topic is a question.
- A gap against a ground rule of the design, `CLAUDE.md`, The ground rules of the design: its go stands. It is
  fixed test first in the change that finds it, as the `software-factory` skill, A defect and its kind, says,
  and the report names what changed. It is never brought as a question, and never waits as a finding.

## Not a go

- A design statement: "these classes shouldn't exist", "the lambda should live in the record", "the param should
  be folder". A "should" is a design statement, even a one-word rename.
- A requirement inside a question: "id has to be a uuid, give me hints how that works". Answer the question.
- A described intent: "so we need to clean up the converter". Restate it as acceptance criteria, propose, stop.
- A command that fails. Report the cause and the fix, change nothing, owned files included.
- A gap noticed on the way to answering something: a missing lookup, a stale comment, a target that would help.
  Ownership says who edits, never when. The gap is a finding in one line; the edit waits for the go on it.
- An error. It is never a reason to change dependencies, plugins, source sets, packages, files, or the wiring
  between them. Report it with the options and stop.

## One proposal, one edit

- A message is one proposal, never a list to pick a go out of, and never split into a part to act on and a part to
  propose.
- After the go, one edit at a time, small enough to accept at a glance: the line, the current text, the
  replacement. Through the Edit tool, so themathmagician sees each diff.
- The go covers the edit proposed, not the file. The next edit is the next proposal.

## Fix means the findings

"Fix it" after a review means apply the findings, one edit at a time, in themathmagician's names and structure. A
restructure, a rename, a move is a proposal of its own. themathmagician's structure is their intent. A go on one thing
never covers a move, a trim, or a rewrite of themathmagician's code folded into it: their `Converter` moved and trimmed
under a go for the console was the sixth incident, and the rule now stands in CLAUDE.md.

## A skeleton

"Leave hints", "outline it", "make the skeleton" means real blocks in place, compiling or validating where the
tool allows, with one-line `# FIXME` markers where themathmagician's code goes. Never a prose comment outlining code, and
never the implementation.

## The report

Outcome first, then what changed, then what is next, then stop. A question ends the turn: the answer, and no
work started on it.
