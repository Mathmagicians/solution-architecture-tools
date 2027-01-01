# Verification, release 0.3.0

The checks of the release, each with its evidence and its date. The catalog is
[release 0.3.0](release-0.3.0.md).

## Before the pull request

| Check | Evidence | Date |
|---|---|---|
| `make check` | `BUILD SUCCESSFUL`, on the tree of `2d2f879` | 2026-12-30 |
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
| `v0.3.0` is on the merge commit, and the release holds the jar and the download | run 52859274101 on `138aaa4`: `make git-tag RELEASE=0.3.0`, then `released: https://github.com/Mathmagicians/solution-architecture-tools/releases/tag/v0.3.0` with `archie-0.3.0-linux-x64.zip` and `archie-0.3.0.jar` | 2026-12-30 |
| The download runs on the machine it is built for | run 52859274101, on the runner, Linux x64: `archie 0.3.0`, and `the download runs on its own Java: java.base@25.0.5.1 java.compiler@25.0.5.1 java.logging@25.0.5.1 java.net.http@25.0.5.1 jdk.compiler@25.0.5.1 jdk.internal.opt@25.0.5.1 jdk.zipfs@25.0.5.1` | 2026-12-30 |
| The run on `main` publishes the site, and what a deck wrote on Docker belongs to the user of the runner | red: run 52859274101 on `138aaa4`, the job `release` ended with exit code 2 at `make gh-pages-publish`: `rm: cannot remove 'build/site/archies-journey/404.html': Permission denied`, `make: *** [Makefile:147: gh-pages-build] Error 1`. The deck the step before built on Docker was root's, so the site of 0.3.0 is not published; open for the run of the release that follows | 2026-12-31 |
| The release opens with how to get archie, at its version, and names its features; the line of its step 1 takes the wrapper, which runs archie at that version, and the line of a machine its executable, which says that version, on a Mac with Apple silicon and on Windows too, where the executable carries no signature: what the machine says of it is written here | open | |
| `ci` of a pull request hands the jar, its wrapper, and the package to its run, and `native` an executable per machine: each leg takes GraalVM, held to its SHA-256, builds the executable from that jar, and asks it for its version on a runner of that machine; `make release-fetch RUN=<run id>` and `make native-fetch RUN=<run id>` take them to a laptop | open | |
| On `main`, `cd` takes what `ci` and `native` staged and sets up no Java: the release is published with the jar, its wrapper, and the three executables of that run, each attested, `gh attestation verify <file> -R Mathmagicians/solution-architecture-tools`, the package is on GitHub Packages, and the site is the one `ci` built | open | |
| The executable calls a site: `archie confluence status` from the executable of a machine, on a machine that has a site | open | |
