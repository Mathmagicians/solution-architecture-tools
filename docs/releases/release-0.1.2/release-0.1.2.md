# Release 0.1.2

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.2 | 2026-12-12 | 2026-12-13 | `archie-brings-gitstyle-to-atlassian` |

The cut: `data-contracts-poc` mirrors its pages and its issues with `archie`, and its two scripts are removed.

What is built of it is [in the archive](../archived/release-0.1.2/release-0.1.2.md), a line each. A row here is
what is open.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---|---|---|---|---|---|---|
| archie confluence and jira, what the scripts do today | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-what-the-scripts-do-today) |
| data-contracts-poc takes archie as a dependency | | Discovery | | | | [map](discovery.md#data-contracts-poc-takes-archie-as-a-dependency) |
| archie confluence and jira, the push and pull workflow | | Discovery | | | | [map](discovery.md#archie-confluence-and-jira-the-push-and-pull-workflow) |
| archie lint | | Discovery | | | | [map](discovery.md#rule-the-settings-are-linted-and-a-command-comes-back-red-when-one-fails) |
| archie adr export | | Discovery | | | | [map](discovery.md#archie-adr-export) |
| archie nugget, on a page of Confluence | | Discovery | | | | [map](discovery.md#archie-nugget-on-a-page-of-confluence) |
| archie, what 0.1.1 left | | Discovery | | | | [map](discovery.md#archie) |
| archie diagrams | | Discovery | | | | [map](discovery.md#archie-diagrams) |
| archie slides, the image the tool brings | | Parked | | | | [map](discovery.md#archie-slides) |

What shipped before it is [release 0.1.1](../archived/release-0.1.1/release-0.1.1.md).

How each rule is proven is [the test plan](test-plan.md).

## The work package

A task is done in the repository its row names, in this order.

| Feature | Where | Task |
|---|---|---|
| archie confluence and jira, what the scripts do today | `data-contracts-poc` | the dry run: `status` on its pages and its issues, beside its scripts |
| | `solution-architecture-tools` | the tests of the sync, with a stand-in of the site |
| | | what the Confluence script does beside the sync, a command each: `show`, `markdown`, `attachments`, `moved` |
| archie confluence and jira, the push and pull workflow | `solution-architecture-tools` | `jira diff` and `jira pull`, and a push of Jira refused until a change is pulled |
| | `data-contracts-poc` | the targets follow the commands, `confluence-status`, `confluence-pull`, `confluence-push`, and the README's five steps become pull, edit, push |
| archie lint | `solution-architecture-tools` | a command that reads the settings lints them first |
| archie diagrams | `solution-architecture-tools` | a source that cannot be drawn leaves the others drawn |
| archie adr export | `solution-architecture-tools` | `archie adr export`, after the first question of its map |
| archie nugget, on a page of Confluence | `solution-architecture-tools` | a page shows the text of a nugget, and no marker |
| archie, what 0.1.1 left | `solution-architecture-tools` | `archie brief` played with `claude`, and `archie check` with a site, with Docker, and with `claude` |
| | | the tool on GitHub Packages under its version |
| | | a checksum per zip on the release, SHA-256, for an install to verify before it unpacks; asked for by `data-contracts-poc`, 2026-12-12 |
| | | `archie slidev` mounts the folders a setting names beside the decks, read only, as `compose.slides.yaml` of `data-contracts-poc` mounts the pictures of another folder into its decks; asked for 2026-12-12 |
| | | the README: each scope with the command that needs it, the conventions of a page and an issue with a snippet each |
| data-contracts-poc takes archie as a dependency | `data-contracts-poc` | `archie.yaml` at the root, with the values the scripts hold today, its settings naming the folders under `docs/atlassian` |
| | | `archiew` and `archiew.properties`, with the version and the SHA-256 of a release that carries the jar |
| | | the targets of `docs/atlassian/Makefile` call the tool |
| | | the proof: each page rendered by the tool as by the script, then the two scripts removed |
| | | `docs/atlassian/README.md` and the README's layout say it |

## Parked

The parked features wait for the release themathmagician names for each.

| Feature | Where | Task |
|---|---|---|
| archie slides, the image the tool brings | `solution-architecture-tools` | an image of Slidev published with a release, pulled where no Dockerfile is named |
