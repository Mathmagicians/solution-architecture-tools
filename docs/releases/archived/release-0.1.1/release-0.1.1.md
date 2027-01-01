# Release 0.1.1

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.1 | 2026-12-12 | 2026-12-12 | `carve-out`, merged as `cb45b6a` |

`archie` is a command line of its own, public, with a download that brings its Java: the decision records, the
nuggets, the decks, and a page and an issue rendered as Atlassian gets them. The sync with a site, `status`,
`pull`, and `push`, is not in it.

A feature is told by where it lives: the class, its test, and the files beside them.

| Feature | The code | Its proof |
|---|---|---|
| `archie`, `help`, `--version`, a command it does not know | `Archie`, `Refused`, `logo.txt` | `ArchieTest` |
| `archie init`: the file of settings, and the name of an approval in `.archie` | `Init`, the template `archie.yaml` beside the classes | `InitTest` |
| The settings: `archie.yaml` over the defaults of the tool | `Settings`, `defaults.yaml` | the tests of the commands that read them |
| The account and its tokens: `.archie` of the project and of the home folder, the environment first; refused when git tracks the file or others read it | `Account`, `example/.archie.sample` | `AccountTest` |
| `archie confluence render` and `archie jira render`: a page as storage format, an issue as wiki markup, nothing sent | `atlassian/Storage`, `Wiki`, `Markdown`, `Text`, `Checksum` | `StorageTest`, `WikiTest`, on `example/` |
| `archie adr`: `init`, `list`, `add`, `edit`, `review`, `decide`, with who approved | `Adr`, `adr-template.md` | `AdrTest` |
| A record in a pull request: red while Draft, and an approval is a commit by the one who approves | `make adr-check`, `adr-decide`, `adr-approve`, `.github/workflows/adr.yaml` | not played: no pull request was approved by a second person |
| `archie nugget`: a named part of a file, and its address | `Nugget` | `NuggetTest` |
| `archie slidev`: `up`, `check`, `down`, `export`, `build`, with the nuggets of a deck in place | `Slidev`, `docs/slides` | `SlidevTest`, Docker faked |
| The site of the decks on GitHub Pages | `make gh-pages-build`, `gh-pages-publish`, `gh-pages-check`, the jobs `ci` and `cd` of `.github/workflows/cicd.yaml` | the run of the workflow on the merge |
| The download: the tool with the three modules of Java it runs on, a zip per machine | `build.gradle`, `make download`, `download-check`, the jobs `ci` and `cd` of `.github/workflows/cicd.yaml` | `make download-check`, on macOS and on Linux |
| The example of the Trench team | `example/` | the tests of the renderers play on it |
| The repository: public, MIT, its build, its pipeline, its settings on GitHub | `LICENSE`, `Makefile`, `.github/` | `make check`, `make gh-check` |

The decisions are [ADR001](../../../adr/adr001-the-tool-and-its-stack.md) and
[ADR002](../../../adr/adr002-a-full-command-line-unix-style.md), both Decided.

## Not played in this release

- `archie slidev export` and `up` in Docker, with a deck that takes nuggets
- the download of Windows and of macOS on Apple silicon
- the steps of the README's How to get archie

## Moved on

What the plan of this release held and the release does not: the sync with a site, the linter of the settings,
the tool as a package, the image of Slidev the tool brings, the drawings. They are in the catalog of
[the releases that follow](../../).
