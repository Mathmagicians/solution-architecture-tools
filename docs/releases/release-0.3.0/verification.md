# Verification, release 0.3.0

The checks of the release, each with its evidence and its date. The catalog is
[release 0.3.0](release-0.3.0.md).

## Before the pull request

| Check | Evidence | Date |
|---|---|---|
| `make check` | `BUILD SUCCESSFUL`, on `3c3f3c6` with the help of `confluence` and of `jira` | 2026-12-30 |
| `make install`, and the command line it put there | `archie --version` printed `archie 0.3.0-SNAPSHOT`, and `archie help` the commands | 2026-12-30 |
| Each feature the release ships has its proof; the others moved | the rows of the catalog, and its section Moved on | 2026-12-30 |
| Review findings above Nit resolved, or deferred with a reason | the review of the anchors: what it found is fixed, each with its test, or waits in the table Parked of release 0.4.0, under `archie confluence` and under the code | 2026-12-30 |
| README and the help say what the code does | the anchors, `archie lint`, `slidev.mounts`, Kroki 0.39.0, and the header of an issue read against the change; the help of `confluence` and of `jira` lists the forms its usage answers with, held by `ArchieTest` | 2026-12-30 |
| Nothing of a company is in the tree | the hosts, the people, and the keys of issues the tree names are the invented team's, and the host, the project, and the ids the settings of `data-contracts-poc` name stand in no file | 2026-12-30 |

## On the pull request

| Check | Evidence | Date |
|---|---|---|
| The jobs of `cicd.yaml` | open | |
| A deck of this repository, built on Docker by the command line that was installed, with its picture and its drawing | open: the step of `cicd.yaml` has not run | |

## After the merge

| Check | Evidence | Date |
|---|---|---|
| `v0.3.0` is on the merge commit, and the release holds the jar and the download | open | |
| The download runs on the machine it is built for | open | |
