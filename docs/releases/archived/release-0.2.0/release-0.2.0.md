# Release 0.2.0

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.2.0 | 2026-12-13 | 2026-12-21 | `archie-brings-gitstyle-to-atlassian`, not merged |

`archie` mirrors the pages of Confluence and the issues of Jira from Markdown, with the commands of git. What a
command does is in the README; a row here is where it lives and what proves it. The sync is proven on
`StandInSite`, the site a test stands in for, and a repository that takes the tool plays it on its site since
2026-12-16.

| Feature | The code | Its proof |
|---|---|---|
| `archie confluence status`, `diff`, `pull`, and `push`, of every page or of one `<file>` | `atlassian/Confluence`, `Plan`, `Pages`, `Pull`, `Push`, `FromStorage` | `PlanTest`, `PullTest`, `PushTest`, `ConfluenceTest`, `ArchieTest` |
| A pull changes what was edited in Confluence, and nothing else | `atlassian/Markdown`, `Pull` | `RoundTripTest`, `MarkdownTest`, `FromStorageTest` |
| A pull merges as git merges: both edits in the file, a block edited in both places between the marks, and a push of a mark refused | `atlassian/Markdown`, `Pull`, `Plan`, `Confluence` | `MarkdownTest`, `PlanTest`, `ConfluenceTest`; not played on a site |
| A push writes what changed and leaves the rest | `atlassian/Kept`, `Plan` | `KeptTest`, `PlanTest` |
| `archie confluence list`, `log`, and `diff <version> [<version>]` | `atlassian/Confluence`, `Plan`, `Pull` | `PlanTest`, `ConfluenceTest`, `ArchieTest`; `log` and `diff <version>` played on a site, 2026-12-18 |
| More than one set of pages, `confluence.pages` and `--pages <name>` | `atlassian/Confluence`, `Settings`, `Lint` | `ConfluenceTest`, `ArchieTest`, `LintTest` |
| The people a page mentions, a cache the tool keeps, `.archie.cache.yaml` | `Cache`, `atlassian/People`, `Pull`, `Storage`, `Init` | `CacheTest`, `PeopleTest`, `PullTest`, `RoundTripTest`, `InitTest` |
| A page and an issue of another, `confluence-sync: children` and `jira-sync: children` | `atlassian/Pages`, `Plan`, `Issues` | `PlanTest`, `IssuesTest` |
| What a page takes: the size of an image, double brackets, a comment, two columns, a fold, a drawing of draw.io | `atlassian/Storage`, `FromStorage`, `Markdown`, `Wiki` | `StorageTest`, `FromStorageTest`, `MarkdownTest`, `WikiTest` |
| `archie jira status` and `push`, and an issue by its key: `show`, `list`, `types`, `move`, `retype`, `append`, `replace`, `comment` | `atlassian/Jira`, `Issues` | `IssuesTest`, `ArchieTest`; `comment` not played on a site |
| The site over HTTP | `atlassian/Site` | no test: nothing stands in for the gateway |
| `archie lint` | `Lint` | `LintTest` |
| `archie init`: a section on or off, for the repository and for the person, and the skills and the templates a section needs | `Init`, `Account`, `Settings`, the skills under `.claude/skills` | `InitTest`, `AccountTest`, `SettingsTest` |
| `archie check`, `up`, and `down` | `Archie`, `atlassian/Confluence`, `Jira`, `Brief` | `ArchieTest`, `CheckTest`; no site and no `claude` played |
| `archie brief` | `Brief`, `.claude/skills/archie-brief/SKILL.md` | `BriefTest`; `claude` not played |
| `archie man` | `Archie`, `Nugget`, `build.gradle` | `ArchieTest`, `NuggetTest` |
| `archie adr`: who and when, the changelog, `update`, `diff`, `decide --fix-approver`, and sets of records with words of their own | `Adr`, `Archie`, `adr-template.md`, `Makefile` | `AdrTest`, `ArchieTest`, `make adr-check` |
| `archie nugget`, marked with the comment of its file | `Nugget` | `NuggetTest` |
| `archie diagrams`: `generate`, `status`, `up`, `check`, `down`, the mark of a drawing, and its style | `Diagrams`, `diagrams.css` | `DiagramsTest`; played with Kroki 0.38.0 on 2026-12-14 |
| `archie slidev`: `list`, one deck at a time, a drawing on a slide, a mirror of the registry | `Slidev`, `docs/slides` | `SlidevTest`; not played with a mirror |
| `archie wrapper`, `./archiew`, and `archiew.bat` | `Wrapper` | `WrapperTest`; `archiew.bat` not run on a Windows, no download from a release |
| The jar on a release, the page that hands out its line, and a release that is one build | `build.gradle`, `Makefile`, `.github/workflows/cicd.yaml` | `make jar`; the first merge plays the rest |
| An image by its tag and its digest, the Gradle wrapper and every jar by their SHA-256 | `docs/slides/Dockerfile`, `defaults.yaml`, `Makefile`, `gradle/verification-metadata.xml` | `SettingsTest`, `make docker-lint`, `make gradle-verification` |

The decision is [ADR003](../../../adr/adr003-toolchain-security-and-dependency-management.md).

## Not played in this release

- `archie jira comment` on a site
- a download of the jar from a release, and the line the page hands out
- `archie brief` with `claude`, and `archie check` with a site, with Docker, and with `claude`

## Moved on

What the plan of this release held and the release does not: the parity with the scripts and their removal
from `data-contracts-poc`, the pull and the diff of Jira, a command that lints the settings before it runs,
`archie adr export`, a nugget embedded in a page, the tool as a package, the image of Slidev the tool brings,
and a source that cannot be drawn. They are in the catalog of [the releases that follow](../../), with what
the first runs on a site found.
