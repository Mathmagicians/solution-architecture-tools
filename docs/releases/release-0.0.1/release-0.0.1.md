# Release 0.0.1

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.0.1 | 2026-12-12 | 2026-12-12 | not started |

The cut: `data-contracts-poc` mirrors its pages and its issues with `arch-tool`, and its two scripts are removed.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| arch-tool | | Discovery | | | | [map](discovery.md#arch-tool) |
| arch-tool atlassian, what the scripts do today | | Discovery | | | | [map](discovery.md#arch-tool-atlassian-what-the-scripts-do-today) |
| data-contracts-poc takes arch-tool as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-arch-tool-as-a-dependency) |
| arch-tool atlassian, the push and pull workflow | | Parked | | | | [map](discovery.md#arch-tool-atlassian-the-push-and-pull-workflow) |
| arch-tool slides | | Parked | | | | [map](discovery.md#arch-tool-slides) |
| arch-tool diagrams | | Parked | | | | [map](discovery.md#arch-tool-diagrams) |

How each rule of the three features in Discovery is proven is [the test plan](test-plan.md).

## The work package

A task is done in the repository its row names.

| Feature | Where | Task |
|---|---|---|
| arch-tool | `solution-architecture-tools` | the repository, public, with its licence, its build, and its pipeline |
| | | `arch-tool`, in Java, with `help` and `init` |
| | | the pipeline puts the command line on the release on GitHub, a download per operating system; `make install` builds the same from a checkout |
| | | `arch-tool.yaml` and `.arch-tool`, read as their rules say |
| | | `example/`: pages and issues of an invented team, their settings, and a `people.tsv` of mock people |
| | | the README: access, the file of settings, the conventions of a page and an issue, the workflow |
| | | the review of the carve out, once, before the repository is public: themathmagician's |
| | | published to GitHub Packages under a version |
| arch-tool atlassian, what the scripts do today | `solution-architecture-tools` | `atlassian`: what the two scripts do today, behind the tool's commands |
| | | tests of its own, on the example, with no call to Atlassian: a page to storage format, and back to Markdown |
| data-contracts-poc takes arch-tool as a dependency | `data-contracts-poc` | `arch-tool.yaml` in `docs/atlassian`, with the values the scripts hold today |
| | | the dependency on the tool, its version named once |
| | | the targets of `docs/atlassian/Makefile` call the tool |
| | | the proof: each page rendered by the tool as by the script, then the two scripts removed |
| | | `docs/atlassian/README.md` and the README's layout say it |

## Parked

The two parked features wait for the release themathmagician names for each.

| Feature | Where | Task |
|---|---|---|
| arch-tool atlassian, the push and pull workflow | `solution-architecture-tools` | `status`, `diff`, `pull`, and `push`, with `--force`, of Confluence and of Jira; the pull of Jira is new |
| | `data-contracts-poc` | the targets follow the commands, `confluence-status`, `confluence-pull`, `confluence-push`, and the README's five steps become pull, edit, push |
| arch-tool diagrams | `solution-architecture-tools` | `arch-tool diagrams`, after the questions of its map |
