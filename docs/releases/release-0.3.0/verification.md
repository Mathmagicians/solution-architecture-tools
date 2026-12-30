# Verification, release 0.3.0

The checks of the release, each with its evidence and its date. The catalog is
[release 0.3.0](release-0.3.0.md).

## Before the pull request

| Check | Evidence | Date |
|---|---|---|
| `make check` | `BUILD SUCCESSFUL`, on `1042c5a` with the element no pull reads, the link to a page, the layout of a table, and the backslash before a mark | 2026-12-30 |
| The release holds [the constitution](../../adr/adr000-the-constitution-of-archie.md) | the gaps the review and the plan named are fixed, each a row of the catalog with its test; an element no pull reads is named on a line `!`, a link to a page stays on its words, a table keeps its layout and the widths of its columns, and a paragraph that opens with the mark of a block comes back as that paragraph; what a colleague set on a cell or a paragraph, as the colour of a cell and a line break, is a row of the table Parked of release 0.4.0, and waits on what the editor of a site writes | 2026-12-30 |
| `make install`, and the command line it put there | `archie --version` printed `archie 0.3.0-SNAPSHOT`, and `archie help` the commands | 2026-12-30 |
| Each feature the release ships has its proof; the others moved | the rows of the catalog, and its section Moved on | 2026-12-30 |
| Review findings above Nit resolved, or deferred with a reason | the review of the anchors: what it found is fixed, each with its test, or waits in the table Parked of release 0.4.0, under `archie confluence`, with what no site was asked for | 2026-12-30 |
| README and the help say what the code does | the anchors, `archie lint`, `slidev.mounts`, Kroki 0.39.0, and the header of an issue read against the change; the help of `confluence` and of `jira` lists the forms its usage answers with, held by `ArchieTest`; the line `!` is in the help, played from the fresh jar, and in the README's table of the letters | 2026-12-30 |
| Nothing of a company is in the tree | the hosts, the people, and the keys of issues the tree names are the invented team's, and the host, the project, and the ids the settings of `data-contracts-poc` name stand in no file | 2026-12-30 |

## On the pull request

| Check | Evidence | Date |
|---|---|---|
| The jobs of `cicd.yaml` | run 52841039949 on `4ee27f0`: `ci` passed, job 163574478835; `release` is skipped on every branch but `main` | 2026-12-30 |
| The records the release decides, ADR000 and ADR004, are in review | `archie adr list` says In review for both | 2026-12-30 |
| A deck of this repository, built on Docker by the command line that was installed, with its picture and its drawing | a step of the job `ci` of run 52841039949, which passed: `archie slidev build archies-journey` ended 0, and the site holds `images/archies-glasses.svg` and `diagrams/archies-journey.svg` | 2026-12-30 |

## After the merge

| Check | Evidence | Date |
|---|---|---|
| `v0.3.0` is on the merge commit, and the release holds the jar and the download | open | |
| The download runs on the machine it is built for | open | |
