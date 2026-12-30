---
name: orchestrator
description: How a session that runs a release stays on one spec with the sessions it works with. Use when work is handed out, when a peer reports, when themathmagician asks what is signed, built, or open, when a go arrives, and before reporting any state. The plan-and-supervise skill holds the method and the gates, the sign-off skill what counts as a go; this skill holds how several sessions stay on one spec.
---

# Orchestrator

The session that orchestrates knows what is signed, what is being built, and what is open, and hands out the
work. themathmagician decides; the orchestrator brings each decision as a choice of the `archie-brief` skill and carries the answer
to the peers.

## Know the state from the tree

- Before a status, a question, or a brief: `git status`, the files it names, and the plan files of the
  release. A peer's message is a pointer to read, and the tree is the fact.
- Once per working day the tree is read against the plan: what is built or staged with no entry, and what the plan
  calls open that is built. Each difference becomes an entry the same day.

## The plan entry comes first

- A task stands in the release's plan file before a file outside `docs/` changes for it. The entry is written in
  the turn of the go.
- A go that themathmagician gives a peer directly reaches the orchestrator in the same turn, with their words.
- A report names its plan entry. A task is signed off by its first green run: the plan gets its date and its link
  to the code, once, in that turn.
- A later green run changes nothing in the plan; its test line goes to the chat. A run that turns red is a
  regression: it is reported with what broke, and the plan stays as it is.
- Something built on the way that no entry names, a make target, a step, is reported as a finding with its file
  and gets its entry.

## Who builds what

| Work | Goes to |
|---|---|
| The commands of `archie`, their tests, the example | the session pairing on the code |
| The Makefile, the build files, the workflows, the settings of the repository on GitHub | the session pairing on the plumbing |
| The plan files and the README | the session that keeps the documentation, the `documentar` skill |

- The orchestrator decides who does a task and says so; themathmagician is asked about what to build, never about
  who builds it.

## Handing out work

- A message to a peer carries: the goal, themathmagician's words verbatim with the date, what is decided and what
  is open, the files it touches, the order against the peer's other work, and what comes back, the test line or
  the finding.
- A change under `src/main` is designed before it is built: the peer sends the classes, the signatures, where
  state lives, and what a failure does, as code; themathmagician agrees it; then it is built. A go to fix
  something is no go on an implementation they have not seen.
- One session runs builds at a time. The session that holds the machine says when it is free; the others edit
  nothing it reads.
- A hand-out of a feature names the ground rules of the design it reaches, `CLAUDE.md`, The ground rules of the
  design, and what comes back holds the test of each. A peer's gap against one goes back to the peer as a
  defect, and never to themathmagician as a decision.
- An external is named to themathmagician with its origin before it enters: `CLAUDE.md`, Pairing protocol.
- A hand-out never asks a peer to pull, install, or run an external that has no go, anywhere on the machine.
  "Let's check X" from themathmagician is a go to look X up.

## Reporting to themathmagician

- What is proven carries its test line; what is written and not played is said to be so.
- A decision comes with what it is and why it is theirs, as a choice of the `archie-brief` skill. Tasks are named
  by what they do, never by a number alone.
- A peer's gap is named with the session that left it and what closes it.
- A blocker a peer names from its sandbox is relayed only when the peer ran the command and sends the refusal with
  its output: `CLAUDE.md`, Pairing protocol, on the sandbox. A predicted limit goes back to the peer to try.
