# Discovery, release 0.3.0

The one map of [release 0.3.0](release-0.3.0.md) that is open: its rules, each with its examples. What is built
is a row of the release.

## archie slidev, what a deck gets beside its decks

**Goal:** themathmagician, 2026-12-30: "so what should be mounted should come from archie.yaml with sensible
defaults, right?" A deck starts in a repository whose decks keep pictures of their own, and what a deck gets
beside its decks is a setting.

- `Slidev.java:400`: each entry of the folder of the decks, but a deck and `node_modules`, is mounted whole and
  read-only at its name, and `Slidev.java:405` mounts the folder of `diagrams.drawings` at
  `/slides/public/diagrams`.
- Where the folder of the decks has a `public` without `diagrams`, Docker is to make `diagrams` in a folder it
  only reads, and no deck starts: seen on Docker in `data-contracts-poc`, 2026-12-30, by its sessions, and not
  played here.
- The decks of this repository have no `public` that git tracks, so the pipeline, which builds them for the
  site, never met it. `SlidevTest` gives Docker a stand-in that answers 0 to every command.

**Story:** Archie wants to keep the pictures of her decks beside them, in `public`, and show a drawing on a
slide, so that a deck starts with both.

### Rule: A deck gets the folders the setting `slidev.mounts` names

A line of the setting is a place in the folder of the decks, and the folder of the repository a deck gets there.

- no `slidev.mounts`: the folder of `diagrams.drawings` at `public/diagrams`, as release 0.2.0 gives it, and a
  slide shows `<img src="/diagrams/archies-journey.svg">`
- `public/diagrams: docs/generated/diagrams` and `public/trench: example/pages/trench`: a deck gets both, and a
  slide shows `<img src="/trench/ladder.svg">`
- the setting with lines of its own, and none for the drawings: a deck gets no drawing
- `mounts: {}`: a deck gets no folder
- a folder that is not there is not mounted, as the drawings are not before `archie diagrams generate` drew one

### Rule: A folder beside the decks that a mount lands in is given by what it holds

- `docs/slides/public/images/archies-glasses.svg`, and no `public/diagrams`: a deck gets `public/images` and
  the drawings at `public/diagrams`, it starts, and the folder of the decks holds what it held
- `docs/slides/public/diagrams`, a folder of the decks' own: the mount takes its place
- `styles`, `package.json`, and the Dockerfile: each whole, at its name, as release 0.2.0 gives them
- every folder is given to be read only
- a picture added to `public` while a deck plays: the deck has it after `archie slidev down` and `up`, since
  what `public` holds is read when the deck starts

### Rule: What only Docker shows is proven on Docker

themathmagician, 2026-12-30: "i dont want faked docker in a test, that is a super bad test".

- the pipeline, in a pull request and before the tag of a release: the command line `make install` put on the
  runner builds a deck of this repository on the Docker of the runner, `archie slidev build archies-journey`;
  it ends 0, and the site has `images/archies-glasses.svg` and `diagrams/archies-journey.svg`
- on the code of release 0.2.0 that step is red: `docs/slides/public` holds a picture and no `diagrams`
- which folders a deck gets, from the settings and the folder of the decks, is a unit test that asks no Docker
- no test gives Docker a stand-in for what this map says
