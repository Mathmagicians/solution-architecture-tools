---
name: code-research
description: How the code of other repositories is researched - where a fact comes from, how it is pinned, where a clone goes, how a finding reaches its page, its ticket, and the peer who writes the tickets. Use when a question is answered from code that is not this repository's - a repository, a pipeline, a registry, a deployment - when repositories are surveyed, when a repository is checked before it is retired, and before a finding is passed on.
---

# Code research

A question about code is answered from the code, by its fact, its file, and its line. What the code can settle is
looked up; a question to themathmagician is what no code settles.

## A fact and its source

- Every fact carries its source: `<repository>@<short commit>:<path>:<line>`, a pipeline by its id and a run by its
  id, a page of documentation by its address and the day it was read.
- A fact is said plainly, as the code says it. No absolute words, no adjective that carries no information:
  "the field is passed on as typed".
- What was not read is said once, in one place, with its reason: no access, no credentials, a command the settings
  refuse. It is not repeated under every row.
- A lead from a peer, a ticket, or a page is a lead: it is read in the code before it is passed on.
- A subagent's report is a lead too: its key lines are read again before they are relayed, and the message says
  which lines were read and which were taken from the report.

## The source, not a copy

- Nothing reaches a registry, a release, or a cluster without being in a repository. A search that ends at "not
  on this machine" goes on: the organization lists its repositories and its pipelines, and the one that holds it is
  cloned.
- A copy is not the source: a schema in a proof of concept, in a front end, or in a generated folder. The
  repository the pipeline builds from is.
- The branch the pipeline builds is read, the default branch of the repository: `development/dev` where it is
  that, and not an older `main`.
- A history question is read in the full history: a bare clone with `--filter=blob:none` gives every commit and
  fetches a file only when it is shown.

## Where it is read from

- `az` and `gh` as the shell is logged in, `az` with `AZURE_EXTENSION_USE_DYNAMIC_INSTALL=no`, so nothing installs
  itself.
- A clone goes into the workspace, beside the clones of its project, as `<project>/<repository>`, and not into a
  temporary folder. A clone made by mistake is removed by the one who made it.
- What a run writes on the way, a listing, a dump, stays out of the repository the session works in.
- A clone, a run listing, and a pipeline listing read; none writes to the repository read, runs its pipeline, or
  posts.

## A survey of repositories

- One page per repository, in the folder of the research, and a table of contents in its README: a row per
  repository with the facts at a glance, what it takes and gives, its format, its checks on input, its state, its
  last commit, and its key finding.
- A page and the synthesis carry the stats: lines of code, known vulnerabilities as a scanner reports them, the
  three top committers, the last commit by a person, the main branch, the last pipeline run that succeeded on it,
  and the open and stale branches.
- A repository is presumed dead when its last commit by a person is older than the date the survey names.
- An important finding about a repository updates its page in the same pass.

## A repository to retire

One row per repository, each column pinned:

| Column | Read from |
|---|---|
| branches, and the last commit of each, by a person | the history |
| pipelines, their runs, and the last that succeeded | the pipelines of the organization |
| what the pipeline template creates, and what the repository passes it | the pipeline file, and the template |
| its component or archive entry, and its release per environment | the repository of the configurations |
| the image it builds, and whether that image is released | the pipeline, the build file, the releases |
| infrastructure a running component shares with it | its chart and settings, against the released components |
| its dependents | the build files and the pipelines of the other repositories |
| its owner | a file that names one, or "not in the repository" |
| the verdict | running, configured and not released, archived, or no deploy found |

## Who does what

- The research is this session's, and the findings are passed to the peer that writes the tickets, which posts
  them. This session posts nothing to a ticket.
- A finding to fix goes to its ticket; the page of the repository keeps the fact.
- A folder of a peer is changed by that peer: a proposal is agreed with it first.
- An explainer teaches the subject first, what it is and how it works, then where we stand in it.
- Nothing of a company is written into this repository: a finding that names one is told in chat and to the peer.

## The reply

Tweet size: what was found, with the one source that carries it, and what was not read.
