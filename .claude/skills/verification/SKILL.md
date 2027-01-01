---
name: verification
description: The Verification phase of the spec-driven method. A release's verification.md holds the release checks on the pull request and the gate In production, the executable of the release answering on each machine it is built for. Use when the features of a release are Spec green, when preparing its pull request, and after the merge to check the release.
---

# Verification

Verification closes a release: the release checks on its pull request, then, after the merge, the executable of
the release answering on each machine it is built for. Its file is the release folder's `*verification.md`. The gate that closes
it is **In production**, once per release. The method, the folders, and the other phases are in
`plan-and-supervise`.

## Gate: In production

The gate runs in three steps: Claude runs the checks, presents the evidence in chat, and themathmagician signs off.

Before the pull request, the sequence `cicd.yaml` plays, on the developer machine: `make check`, then
`make install` and the installed `archie help`. A red step is the finding, and the pull request waits.

On the pull request:

| Check | How |
|---|---|
| Each feature the release ships is Spec green; the others moved to the next release's catalog | the overview's catalog |
| The release holds the four ground rules of the design, `CLAUDE.md` | no row the release ships, and no row that moved on, describes a gap against one; the tests of the release before are green and unchanged; `archie <command> --help` of each command the release touches, played from the fresh jar |
| `make check` green | the output of the run, the last lines into the file |
| The jobs of `cicd.yaml` green on the PR | `gh pr checks`, each run by its id into the file |
| Review findings above Nit resolved, or deferred with a reason | the review, CLAUDE.md, Review protocol; a deferred finding names the release and the feature that takes it; a gap against a ground rule of the design is never deferred |
| README and `make help` say what the code does | each read against the diff |
| Nothing of a company is in the tree | CLAUDE.md, Nothing of a company |

After the merge:

| Check | How |
|---|---|
| `v<version>` is on the merge commit, and the release holds its jar, its wrapper, and an executable per machine | `gh api repos/<repo>/tags`; the release's page |
| The executable answers on each machine it is built for | the job `native` of the run on `main`, a leg per machine: each built it and asked it for its version |
| The line of How to get archie takes the wrapper of the release, and the wrapper runs it | the line of the README, run in an empty folder, then `./archiew --version` |
| The line of a machine takes its executable, and the executable says the version | the line of the README, run in an empty folder, then `./archie --version` |
| A file of the release is held to its build | `gh attestation verify <file> -R <repo>` |
| The package is on GitHub Packages at the version | the step of `cd` that publishes it, and the page of the package |

Evidence presented: the runs by id, the PR's checks, what each executable said, and what the wrapper said.
`*verification.md` records each check with its evidence and date. On the yes, the release is in production, and the
bookkeeping below closes it.

## The bookkeeping, on the yes

In this order, each change seen by themathmagician, who stages and commits; the next release's first pull request
carries it all.

1. The overview: every row Spec green reads Archive, its gate cells filled and linked; the header names the merged
   pull request and the run on `main`. A row not Spec green
   moves to the next release's catalog first, in its state, with its gate dates and its sections of the phase files.
2. The phase files: each task to pointers, each `Open` line closed with its date or handed to the release that takes
   it, named `<version>, <feature>`. A link into another release's folder is a link only when that folder is
   `archived/`; a live release is named.
3. The folders: `release-<version>/` moves to `archived/release-<version>/`, plain `mv`; the overview of the next
   release names its branch. The branch starts from `main` after the merge.
4. The links from the folder of the next release into the archive follow the move,
   `../archived/release-<version>/`.
5. An issue is closed by `closes #N` in a commit that reaches `main`.
