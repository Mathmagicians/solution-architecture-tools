# Release 0.1.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.0 | 2026-12-12 | 2026-12-12 | not started |

The cut: `data-contracts-poc` mirrors its pages and its issues with `archie`, and its two scripts are removed.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| archie atlassian, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-atlassian-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie atlassian, the push and pull workflow | | Discovery | | | | [map](discovery.md#archie-atlassian-the-push-and-pull-workflow) |
| archie lint | | Discovery | | | | [map](discovery.md#rule-the-settings-are-linted-and-a-command-comes-back-red-when-one-fails) |
| archie adr export | | Discovery | | | | [map](discovery.md#archie-adr-export) |
| archie nugget, on a page of Confluence | | Discovery | | | | [map](discovery.md#archie-nugget-on-a-page-of-confluence) |
| archie, what 0.1.1 left | | Discovery | | | | [map](discovery.md#archie) |
| archie slides, the image the tool brings | | Parked | | | | [map](discovery.md#archie-slides) |
| archie diagrams | | Parked | | | | [map](discovery.md#archie-diagrams) |

What shipped before it is [release 0.1.1](../archived/release-0.1.1/release-0.1.1.md): the command line, the
decision records, the nuggets, the decks, the two renderers, and the download.

How each rule of the features in Discovery is proven is [the test plan](test-plan.md).

## The work package

A task is done in the repository its row names, in this order.

| Feature | Where | Task |
|---|---|---|
| archie atlassian, what the scripts do today | `solution-architecture-tools` | what the two scripts do, read in full and written into the map |
| | | a client of Atlassian over HTTP, with a stand-in of the site in its tests |
| | | `archie atlassian confluence status`, and the refusal that names the scopes of a token |
| | | `confluence push` and `pull`, with a page's pictures, and a page back to Markdown |
| | | `jira status` and `push` |
| | `data-contracts-poc` | the dry run: `status` on its pages and its issues, beside its scripts |
| archie lint | `solution-architecture-tools` | `archie lint`, the linter of the settings: every finding in one run, and a command that reads the settings lints them first |
| archie atlassian, the push and pull workflow | `solution-architecture-tools` | one workflow for Confluence and for Jira: `status`, `diff`, `pull`, and `push`, a push refused until a change is pulled, and `--force`; the pull of Jira is new |
| | `data-contracts-poc` | the targets follow the commands, `confluence-status`, `confluence-pull`, `confluence-push`, and the README's five steps become pull, edit, push |
| archie adr export | `solution-architecture-tools` | `archie adr export`, after the first question of its map |
| archie nugget, on a page of Confluence | `solution-architecture-tools` | a page shows the text of a nugget, and no marker |
| archie, what 0.1.1 left | `solution-architecture-tools` | the tool on GitHub Packages under its version |
| | | a checksum per zip on the release, SHA-256, for an install to verify before it unpacks; asked for by `data-contracts-poc`, 2026-12-12 |
| | | `archie slidev` mounts the folders a setting names beside the decks, read only, as `compose.slides.yaml` of `data-contracts-poc` mounts the pictures of another folder into its decks; asked for 2026-12-12 |
| | | the README: each scope with the command that needs it, the conventions of a page and an issue with a snippet each |
| data-contracts-poc takes archie as a dependency | `data-contracts-poc` | `archie.yaml` in `docs/atlassian`, with the values the scripts hold today |
| | | the dependency on the tool, its version named once |
| | | the targets of `docs/atlassian/Makefile` call the tool |
| | | the proof: each page rendered by the tool as by the script, then the two scripts removed |
| | | `docs/atlassian/README.md` and the README's layout say it |

## Parked

The parked features wait for the release themathmagician names for each.

| Feature | Where | Task |
|---|---|---|
| archie diagrams | `solution-architecture-tools` | `archie diagrams`, after the questions of its map |
| archie slides, the image the tool brings | `solution-architecture-tools` | an image of Slidev published with a release, pulled where no Dockerfile is named |
