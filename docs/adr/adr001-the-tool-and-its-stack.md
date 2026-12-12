# ADR001: The tool and its stack

| | |
|---|---|
| Status | Decided |
| Date | 2026-12-12 |
| Approved by | @themathmagician |

## Impact at a glance

<!-- nugget: impact -->
| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 2 | 4 | 2 | 2 | 1 | 11 |
| After | 4 | 3 | 4 | 4 | 4 | 19 |
| **Score** | **+2** | **-1** | **+2** | **+2** | **+3** | **+8** |
<!-- /nugget -->

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

The tool starts as shell scripts in the repository of one project: bash, awk, sed, curl, and jq, with no test, and
the site they write to in their own lines. They run on a machine that has those programs in the versions the
scripts expect. The colleagues of other clients ask for them, and a copy per client is a fork per client. What is
the tool, and what is it built on, so that a client installs it and we change it without fear?

<!-- nugget: from-scripts-to-a-tool -->
```mermaid
flowchart LR
  scripts["scripts<br/>bash, awk, curl, jq"] -->|carved out| tool["archie<br/>one command line"]
  tool --> records["decision records"]
  tool --> pages["Confluence and Jira"]
  tool --> slides["slideware"]
```
<!-- /nugget -->

<!-- nugget: the-problem -->
- An architect writes the same decision three times: in a record, on a page, and on a slide.
- The three drift apart by the next steering committee.
- The scripts that kept them in line ran on one machine, and nobody dared to change them.
<!-- /nugget -->

## Decision

<!-- nugget: the-decision -->
The tool is a command line of its own, open source, and it stands on the tool that is made for each problem.
<!-- /nugget -->

<!-- nugget: the-stack -->
| Problem | Tool | Because |
|---|---|---|
| The code | Java 25, built with Gradle | a renderer needs types and unit tests, and the team that keeps the tool writes Java |
| The install | a download that brings its own runtime | a client installs one thing, on macOS, Linux, or Windows |
| The settings of a site | `archie.yaml` in the repository, read with SnakeYAML, over the defaults of the tool | a setting is public and reviewed, and a team names only what differs |
| The account and its tokens | `.archie`, which only its owner reads and git never tracks, or the environment | a token is neither public nor reviewed |
| History and review | git, and a pull request | the records, the pages, and the issues are Markdown in the repository |
| Slides and drawings | Slidev in Docker, and the engine of a drawing's format | the tool writes no renderer and no converter of its own |
| Running it | GNU make, for a person and for the pipeline | one entry point, the same on a laptop and in the pipeline |
| The terms | the MIT licence, in a public repository | a client reads, uses, and changes the tool without asking |
<!-- /nugget -->

Left behind:

- the scripts as they are: no test holds them, and each machine brings its own awk
- Go or Rust, one binary: the team that keeps the tool writes Java every day
- Node: a runtime and a tree of packages on every machine
- a converter from Mermaid to draw.io of our own: it covers a part of one diagram type, and is ours to keep
- a private repository, shared by invitation: every client is an account to keep

## Consequences

- A user downloads the tool for their machine and needs no Java, no curl, and no jq. `archie slidev` needs
  Docker, and its help says so.
- Nothing of a company is in the tool: no host, no id, no name. A team's repository holds what is theirs, and the
  example is an invented team.
- A page and an issue are rendered by classes with unit tests; the first slice gives the same bytes as the scripts.
- SnakeYAML is the one dependency the tool runs with.
- Everything in the repository is written for a reader outside it, and what is committed stays in the history.
- A command starts a fraction of a second later than a script does.
