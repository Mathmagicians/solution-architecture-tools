# Release 0.1.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.0 | 2026-12-12 | 2026-12-12 | not started |

The cut: `data-contracts-poc` mirrors its pages and its issues with `archie`, and its two scripts are removed.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| archie | | Discovery | | | | [map](discovery.md#archie) |
| archie atlassian, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-atlassian-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie atlassian, the push and pull workflow | | Parked | | | | [map](discovery.md#archie-atlassian-the-push-and-pull-workflow) |
| archie slides | | Parked | | | | [map](discovery.md#archie-slides) |
| archie diagrams | | Parked | | | | [map](discovery.md#archie-diagrams) |

How each rule of the three features in Discovery is proven is [the test plan](test-plan.md).

## The work package

A task is done in the repository its row names.

| Feature | Where | Task |
|---|---|---|
| archie | `solution-architecture-tools` | the repository, public, with its licence, its build, and its pipeline |
| | | `archie`, in Java, with `help` and `init` |
| | | the pipeline puts the command line on the release on GitHub, a download per operating system; `make install` builds the same from a checkout |
| | | `archie.yaml` and `.archie`, read as their rules say |
| | | `example/`: pages and issues of an invented team, their settings, and a `people.tsv` of mock people |
| | | the README: access, the file of settings, the conventions of a page and an issue, the workflow |
| | | the review of the carve out, once, before the repository is public: themathmagician's |
| | | published to GitHub Packages under a version |
| archie atlassian, what the scripts do today | `solution-architecture-tools` | `atlassian`: what the two scripts do today, behind the tool's commands |
| | | tests of its own, on the example, with no call to Atlassian: a page to storage format, and back to Markdown |
| data-contracts-poc takes archie as a dependency | `data-contracts-poc` | `archie.yaml` in `docs/atlassian`, with the values the scripts hold today |
| | | the dependency on the tool, its version named once |
| | | the targets of `docs/atlassian/Makefile` call the tool |
| | | the proof: each page rendered by the tool as by the script, then the two scripts removed |
| | | `docs/atlassian/README.md` and the README's layout say it |

## Parked

The two parked features wait for the release themathmagician names for each.

| Feature | Where | Task |
|---|---|---|
| archie atlassian, the push and pull workflow | `solution-architecture-tools` | `status`, `diff`, `pull`, and `push`, with `--force`, of Confluence and of Jira; the pull of Jira is new |
| | `data-contracts-poc` | the targets follow the commands, `confluence-status`, `confluence-pull`, `confluence-push`, and the README's five steps become pull, edit, push |
| archie diagrams | `solution-architecture-tools` | `archie diagrams`, after the questions of its map |
