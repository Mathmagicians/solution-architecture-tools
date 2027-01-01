# ADR004: What only Docker shows is proven on Docker

| `[0]-[0]` | kept by `archie adr` |
|---|---|
| Status | In review |
| Created | 2026-12-30, @themathmagician |
| Approved by | Pending |

## Impact at a glance

| Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|
| **=** | **=** | **+1** | **=** | **+1** | **+2** |
| 3 to 3 | 3 to 3 | 3 to 4 | 3 to 3 | 3 to 4 | |

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The bold number is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

`archie slidev` starts Docker: it builds an image, and it starts a container with the folders a deck gets and
its port. The unit tests give Docker a stand-in, a program that answers 0 to every command, and prove the
command line the tool builds.

What Docker does with that command line no stand-in says. Docker makes the folder a mount lands in, and cannot
in a folder it only reads: a deck whose folder keeps a `public` of its own does not start, and the tests of the
command line that starts it are green.

At which level is it proven what Docker does with what the tool gives it?

## Decision

<!-- nugget: the-decision -->
What only Docker shows is proven on Docker: the mount, the start, and the build of a deck are played by the
command line that was installed, on the Docker of the pipeline, because a stand-in says what we believe Docker
does.
<!-- /nugget -->

- Two steps of [`cicd.yaml`](../../.github/workflows/cicd.yaml) play it, in a pull request and before the tag of
  a release. `make slides-mounts-check` builds a deck of this repository, `archie slidev build archies-journey`,
  and holds the site to the picture and the drawing the deck gets. `make docker-root-check` holds what Docker
  wrote to its owner, the one who ran the tool. The same targets play it on a machine with Docker.
- A unit test proves what the tool decides, which folders a deck gets and which command line it builds, and
  asks no Docker.
- No new test gives Docker a stand-in for what Docker does.

Left behind:

- a stand-in that answers as Docker would: it is green where the command is red
- Docker in the unit tests: `make check` then runs on no machine without Docker

## Consequences

- The pipeline needs Docker on its runner, and a run takes the build of the image of the decks.
- `make check` needs no Docker, and a defect only Docker shows is found in the pull request, before the tag.
- The decks of this repository keep a picture of their own, `docs/slides/public/images/archies-glasses.svg`,
  so the step meets the case.
- A command that starts Docker in a new way gets its step in the pipeline with it.
