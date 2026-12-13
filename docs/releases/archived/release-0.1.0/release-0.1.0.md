# Release 0.1.0, what is built

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.0 | 2026-12-13 | 2026-12-13 | `archie-brings-gitstyle-to-atlassian`, not merged |

What of release 0.1.0 is built, a line each. No command of `archie atlassian` is played against a site yet, and
the classes of the sync have no test: the proof, and the features that are not built, are in the plan of 0.1.0,
with [the releases that follow](../../).

A feature is told by where it lives: the class, its test, and the files beside them.

| Feature | The code | Its proof |
|---|---|---|
| `archie atlassian confluence status`: what a push changes, a line per page with git's letters, `A`, `M`, `R`, `T`, `U`, `+`; a page that is the same has no line, and a page no file names is left alone | `atlassian/Confluence`, `Plan`, `Pages` | no test, not played |
| `confluence diff`: a page of Confluence as Markdown beside its file, as git shows a difference | `atlassian/Pull`, `FromStorage` | no test, not played |
| `confluence pull`: each page edited in Confluence in its file as Markdown, `<`, and a person it mentions in the file of the people | `atlassian/Pull`, `FromStorage` | no test, not played |
| `confluence push`: creates, updates, moves, sets the status, attaches the pictures, and removes nothing; all or nothing, refused while a page is `U`, and `--force` writes over it | `atlassian/Push`, `Plan` | no test, not played |
| `status`, `diff`, `pull`, and `push` of one page, `[--] <file>` | `atlassian/Confluence` | no test, not played |
| `archie atlassian jira status` and `push`: `A` and `M`, an issue created under the issue of its folder | `atlassian/Jira`, `Issues` | no test, not played |
| An issue by its key: `show`, `list`, `types`, `move`, `retype`, `append`, `replace` | `atlassian/Issues` | no test, not played |
| The site over HTTP: the account, the cloud id, JSON read by Jackson, and a refusal that says where the scopes of a token are listed | `atlassian/Site` | no test, not played |
| `archie lint`: every finding of `archie.yaml` in one run, a line each | `Lint` | `LintTest` |
| `archie diagrams`: `generate`, `up`, `check`, `down`; a `.puml` and a `.mmd` of `docs/diagrams` as an SVG under `docs/generated/diagrams`, drawn by Kroki in Docker | `Diagrams`, `docs/diagrams`, `make diagrams` | played on the two diagrams of the repository; no test |
| A slide shows a drawing, `/diagrams/<name>.svg` | `Slidev`, `docs/slides/archies-journey.md` | played, and the slide read as a picture |
| One deck plays at a time, on the port of `slidev.port`; `up` without a deck plays the one changed last; an edit of a deck's file leaves the deck that plays whole | `Slidev` | `SlidevTest`, and played |
| `archie up`, `check`, `down`: the deck and Kroki at once | `Archie`, `make archie-up`, `archie-check`, `archie-down` | played; no test |
| `archie wrapper` and `./archiew`: the tool in a repository without an install, the jar of the version it names, its SHA-256 checked on every run | `Wrapper`, `archiew` beside the classes | played on a jar of the machine; no test, no download from a release |
| The jar on a release, `archie-<version>.jar` and `archie.jar` | `build.gradle`, `make jar`, `gh-release-jar`, `.github/workflows/cicd.yaml` | `make jar`; no release carries one yet |
| The page on GitHub Pages hands out the line that gets archie, with the version of the latest release that carries its jar | `make gh-pages-build`, `.github/workflows/pages.yaml` | a dry run of make; not published |

## Decided while it was built

2026-12-12 and 2026-12-13, each the answer to a question of a map.

- The sync speaks git's letters from its first release, and a page no file names has no line.
- One page edited in Confluence refuses the whole push, and a push removes nothing.
- The state in Atlassian keeps the names the scripts gave it, `comms-sync-hash`, `comms-sync-version`, and
  `sync-hash`, so a page the script wrote is the same to the tool.
- The account and its tokens keep their names: `CONFLUENCE_USER`, `CONFLUENCE_API_TOKEN`, `JIRA_USER`,
  `JIRA_API_TOKEN`.
- The key of the Jira project is the setting `jira.project`; the id of the Jira server and the key of the draw.io
  macro are settings too.
- The statuses of a page and their colours, and the version message of a page, are in the tool.
- What the scripts do for an issue beside the sync is a command each; the pull and the diff of Jira are not built.
- JSON is read by Jackson, and the tool has no reader of its own.
- `data-contracts-poc` takes the tool by `archiew`, the jar of a release.
- The company's `people.tsv` stays in `data-contracts-poc`, named by `archie.yaml`; the tool has one of mock
  people.
- A drawing is PlantUML or Mermaid, drawn as an SVG by Kroki. The tool generates no draw.io file and converts no
  drawing into another language.
- What is generated to keep is committed under `docs/generated`, a folder per kind; what is generated on the way
  stays under `build`.
- The download with a Java of its own is built for Linux; every other machine takes the jar.

## Not played

- a command of `archie atlassian` against a site: the first is `status`, from `data-contracts-poc`, beside its
  scripts
- a page of Confluence read back into Markdown, held against the file it started as
- a download of the jar from a release, and the line the page hands out
