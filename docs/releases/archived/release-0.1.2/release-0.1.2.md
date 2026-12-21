# Release 0.1.2

| **Version** | **Date** | **Updated** | **Branch** |
|---|---|---|---|
| 0.1.2 | 2026-12-13 | 2026-12-18 | `archie-brings-gitstyle-to-atlassian`, not merged |

`archie` mirrors the pages of Confluence and the issues of Jira from Markdown, with the commands of git:
`status`, `list`, `log`, `diff`, `pull`, and `push`. The classes of the sync are proven on `StandInSite`, the
site a test stands in for. A repository that takes the tool plays `status`, `list`, `pull`, and `push` on its
site since 2026-12-16; what it found is a row here where it is built, and a row of the catalog that follows
where it is open.

A feature is told by where it lives: the class, its test, and the files beside them.

| Feature | The code | Its proof |
|---|---|---|
| `archie confluence status`: what a push changes, a line per page with git's letters, `A`, `M`, `R`, `T`, `U`, `+`; a page that is the same has no line, and a page no file names is left alone | `atlassian/Confluence`, `Plan`, `Pages` | `PlanTest` |
| `confluence diff`: a page of Confluence as Markdown beside its file, as git shows a difference | `atlassian/Pull`, `FromStorage` | `PlanTest`, `PullTest` |
| `confluence pull`: each page edited in Confluence in its file as Markdown, `<`, and a person it mentions in the cache of the tool. The comments of the file stay, the markers of a nugget around the text they marked | `atlassian/Pull`, `FromStorage`, `Markdown` | `PlanTest`, `PullTest`, `MarkdownTest` |
| A pull changes what was edited in Confluence, and nothing else: a block of the file that says what the page says stays as the file writes it, with its line breaks, its links, and its double brackets, and a page nobody edited gives its file back character by character. A letter Confluence writes as an entity, `&uuml;`, is pulled as the letter | `atlassian/Markdown`, `Pull`, `Storage`, `FromStorage` | `RoundTripTest`, on every page of `example/pages`; `FromStorageTest`. A block only the file changed, on a page edited elsewhere, is the page's |
| `confluence push`: creates, updates, moves, sets the status, attaches the pictures, and removes nothing; all or nothing, refused while a page is `U`, and `--force` writes over it | `atlassian/Push`, `Plan`, `Confluence` | `PushTest`, `PlanTest`, `ConfluenceTest` for the refusal, and `ArchieTest` for `--force` |
| A push writes what changed and leaves the rest: an element of the page that says what its file says stays as Confluence holds it, with its width and its layout, and a comment a colleague put on words of the page stays on them. A page that says what its file says gets no version | `atlassian/Kept`, `Plan` | `KeptTest`, `PlanTest`; a comment on words that carry bold, a link, or code is not carried over |
| `archie confluence list [--] [<file>]`: the tree Confluence has under the pages, each page with its id and its title under its parent, and the sign `?` on a page no file names; it reads, and sends nothing | `atlassian/Confluence`, `Plan` | `PlanTest`, `ConfluenceTest`, and `ArchieTest` for the usage |
| `archie confluence log [--] <file>`: the versions Confluence has of a page, the latest first, a line each with its number, when it was written, who wrote it, and its message. `archie confluence diff <version> [<version>] [--] <file>`: what changed from the one version to the other, or a version beside the file | `atlassian/Confluence`, `Plan`, `Pull` | `ConfluenceTest`, and `ArchieTest` for the usage; played on two pages of a repository that takes the tool on 2026-12-18, as its session reports |
| A repository keeps more than one set of pages: `confluence.pages` holds a name each with its `folder` and its `root-page`, in place of the one folder. A command takes every set, in the order of the file, under the name of each, and `--pages <name>` names the one; a push is all or nothing over the sets it takes. A set has titles of its own, and `archie check` a line per set | `atlassian/Confluence`, `Settings`, `Lint`, the template `archie.yaml` | `ConfluenceTest`, `ArchieTest`; a title that stands in two sets has no test |
| The people a page mentions are a cache the tool keeps: the section `people:` of `.archie.cache.yaml` beside `archie.yaml`, a line `First.Last: <account id>` each, git ignored by a line `archie init confluence` and `archie init jira` write. A pull adds a person a page mentions, and so does a push before it writes that page. The setting `confluence.people` names a file of the same form to commit, and a `people.tsv` is refused with the form the file takes | `Cache`, `atlassian/People`, `Pull`, `Storage`, `Plan`, `Init`, `example/.archie.cache.yaml` | `CacheTest`, `PeopleTest`, `PullTest`, `RoundTripTest`, `ConfluenceTest`, `InitTest` |
| A page or an issue of another stays as it is, and its children are ours: the line `confluence-sync: children` beside `confluence-id`, and `jira-sync: children` beside `jira-key` | `atlassian/Pages`, `Plan`, `Issues` | `PlanTest`, `IssuesTest` |
| A fold is a block of `<details>` with its title in `<summary>`: on the page the macro `expand`, and a pull reads it back as the block. A drawing a colleague drew on the page with draw.io is pulled as a fence with its name, and a push leaves it on the page | `atlassian/Storage`, `FromStorage`, `Push`, `Kept` | `StorageTest`, `FromStorageTest`, `PushTest`, `KeptTest` |
| An image of a page names its size in its title, `"sm"`, `"md"`, `"lg"`, or a name of the repository's own, and the setting `confluence.sizes` says how wide it is. Only the width is written, `ac:width`, and a pull writes the name whose width is nearest. A title that is no size, a number among them, refuses the page | `atlassian/Storage`, `FromStorage`, `Settings`, `Lint`, `defaults.yaml` | `StorageTest`, `FromStorageTest`, `SettingsTest`, `LintTest`; `render` played on the page of the example on 2026-12-14, not played on a site |
| A page is named in double brackets by its whole title or by its last part, `[[Trench \| Decision Log]]` as `[[Decision Log]]`: one link, named by the last part | `atlassian/Storage` | `StorageTest`; played on the page of the example on 2026-12-14 |
| `archie diagrams generate` prints the drawings on stdout and nothing else: the line that says Kroki was started goes to stderr | `Diagrams` | `DiagramsTest`; not played with Docker |
| The make targets of the records name their folder once, `ADR_RECORDS`, `docs/adr` where it is not given | `Makefile` | `make adr-check` on 2026-12-14; `adr-decide` and `adr-approve` not played |
| A new record says the word the settings have for a draft, of the repository or of its set, whatever its template says, so `review` moves it; `make adr-check` looks for the word of `ADR_DRAFT`, Draft where it is not given | `Adr`, `Makefile`, `README.md` | `AdrTest`; `make adr-check` on 2026-12-14, with and without `ADR_DRAFT` |
| A comment, `<!-- -->`, is no text of a page or an issue: on a line of its own, within a line, and over several lines. A line that held a comment only is left out, so a page with a nugget named is the same page as without it, and its checksum stays. A comment in a fence or in `code` stays, and an image in a comment is none | `Markdown`, `Storage`, `Wiki`, `README.md` | `MarkdownTest`, `StorageTest`, `WikiTest` |
| A page shows its code beside what explains it: the line `confluence-columns: code-right` of its header asks for a layout of two equal cells, what stands before a code block left and the code right, the rest as wide as the page. The text says nothing of it, a push writes the day into the first cell, and a pull brings the page back top to bottom | `Storage`, `Pages`, `Plan`, `README.md`, `example/pages/trench/the-way-out.md` | `StorageTest`, `PlanTest`, `FromStorageTest`; played on the example page on 2026-12-14; what a site shows for code in a cell of a layout is not seen before a push |
| The README says how a page and an issue are written, How a page is written: the tree, the header, and the text, each line with what GitHub shows and what Confluence gets | `README.md` | each row read in `Storage`, `Wiki`, `Pages`, `Issues`, `Plan`, and `Push` on 2026-12-14; what GitHub shows is not played |
| `status`, `diff`, `pull`, and `push` of one page, `[--] <file>` | `atlassian/Confluence` | `PlanTest`, and `ArchieTest` for the usage and a file after `--` |
| `archie jira status` and `push`: `A` and `M`, an issue created under the issue of its folder | `atlassian/Jira`, `Issues` | `IssuesTest`, and `ArchieTest` for the usage and the account; not played on a site |
| An issue by its key: `show`, `list`, `types`, `move`, `retype`, `append`, `replace` | `atlassian/Issues` | `IssuesTest`; the wait on a move that is queued has no test; not played on a site |
| `archie jira comment <key> <text>`, and `archie jira comment <key> -- <file>` for the Markdown of a file: a comment on the issue, which stays as it is; it prints the line of the issue with its link. After `--` a word is a file, and one that is missing is refused before the site is asked | `atlassian/Jira`, `Issues` | `IssuesTest`, `ArchieTest`; not played on a site |
| The site over HTTP: the account, the cloud id, JSON read by Jackson, and a refusal that says where the scopes of a token are listed | `atlassian/Site` | no test: `Site.OverHttp` builds its own client and names the gateway, so nothing stands in for Atlassian; not played |
| `archie lint`: every finding of `archie.yaml` in one run, a line each | `Lint` | `LintTest` |
| `archie diagrams`: `generate`, `up`, `check`, `down`; a `.puml` and a `.mmd` of `docs/diagrams` as an SVG under `docs/generated/diagrams`, drawn by Kroki in Docker | `Diagrams`, `docs/diagrams` | played on the two diagrams of the repository; no test |
| A slide shows a drawing, `/diagrams/<name>.svg` | `Slidev`, `docs/slides/archies-journey.md` | played, and the slide read as a picture |
| One deck plays at a time, on the port of `slidev.port`; `up` without a deck plays the one changed last; an edit of a deck's file leaves the deck that plays whole | `Slidev` | `SlidevTest`, and played |
| `archie up`, `check`, `down`: the deck and Kroki at once, for the sections that are on | `Archie` | `ArchieTest`; played before the sections |
| A section that needs something outside the tool is off until `enabled: true` turns it on: `confluence`, `jira`, `slidev`, `diagrams`, `brief`. A command of a section that is off is red, and names `archie init <section>`; `render` works | `Settings`, `defaults.yaml`, the template `archie.yaml` | `SettingsTest`, `ArchieTest`, `LintTest` |
| A line of the person, `<SECTION>_ENABLED`, in the environment, `.archie`, or `~/.archie`, turns a section on or off on that machine and wins over `archie.yaml`; a refusal, `archie init`, and `archie check` name the line and its place | `Settings`, `Account`, `example/.archie.sample` | `SettingsTest`, `AccountTest`, `ArchieTest`, `InitTest`; not played |
| `archie init [<section>...] [--all] [--off]` and `--reset`: the settings, a section on or off by its one line, the skill of the briefs and the template of the records where they are missing, a line for a program or a `host` that is not found; a second run changes nothing. At a terminal it asks for the name of an approval only while no place gives it, and `--reset` takes the name out of `.archie` | `Init`, `Account` | `InitTest`; the question at a terminal not played |
| `archie init <section>... [--off] --local` and `--global` write the line of the person, `<SECTION>_ENABLED`, into `.archie` of the folder and into `~/.archie`, and `archie.yaml` stays; `--all` takes every section, and `--reset` takes the lines out again. One of the two, with a section, `--all`, or `--reset`; `adr` is refused | `Init`, `Account` | `InitTest`, `AccountTest`; not played |
| `archie init` writes the skills `claude` works by, each to change as your own, and leaves one that is there: with `brief` on `.claude/skills/archie-dry/SKILL.md`, every fact has one home, and with `brief` and `confluence` on `.claude/skills/archie-confluence/SKILL.md`, the rules and the process the pages are kept by. Neither names anything of a repository | `Init`, the two skills, which `build.gradle` puts in the jar | `InitTest` |
| `archie man` prints the manual, the README of the build, which the jar brings | `Archie`, `build.gradle` | `ArchieTest`; not played on a jar |
| A record says who and when: the rows `Created` and `Updated`, each with the day and the author, beside `Status` and `Approved by`; a record written before keeps its row `Date`, and `archie adr list` reads either | `Adr`, `adr-template.md` | `AdrTest` |
| A record has a changelog under its header, `## Changelog`, a line per decision and per update, the oldest first; a line that is written stays as it is. `archie adr decide` adds `- <day>, <approver>: decided` | `Adr` | `AdrTest` |
| `archie adr update <number> [<summary>...]`: a record that is Decided goes back to In review, `Approved by` to Pending, and the changelog gets `- <day>, <author>: updated since <commit>[, <summary>]. archie adr diff <commit> -- <number>`; the commit is the newest of git's history in which the record says Decided. A record that is not decided yet gets the row `Updated` | `Adr`, `Archie` | `AdrTest` on a git of the test; git not played |
| `archie adr update <number> --ai-summary`: the summary is what `claude` answers to the diff, asked as a brief is, with a prompt of its own: `adr.ai-prompt`, else the skill of the folder, which `archie init adr` writes, else the jar. It needs the section `brief` on | `Adr`, `Init`, `.claude/skills/archie-adr-summary/SKILL.md`, which `build.gradle` puts in the jar | `AdrTest` on a program of the test; `claude` not played |
| `archie adr diff [<commit> [<commit>]] [--] [<number>...]`: a record on disk against its last decision, against a commit, or between two, as `git diff <commit> -- <path>` with the number where the path stands; without a number, every record that has a decision | `Adr`, `Archie` | `AdrTest` on a git of the test; git not played |
| A repository keeps more than one set of records: `adr.records` holds a name and a folder each, in place of the one folder. A command of `archie adr` works on the first set, and on another with `--records <name>`; a set has numbers of its own, and the template of its own folder. One folder, as before, has no name. A set says its status in words of its own where its entry names its `folder` and the words, `draft`, `in-review`, `decided`; a word it leaves out is the repository's. `archie lint` takes the names as the repository's own | `Adr`, `Settings`, `Archie`, `Lint`, the template `archie.yaml` | `AdrTest`, `ArchieTest`, `LintTest`; not played on a repository with two sets |
| `archie adr decide <number>... --fix-approver <name>`: the name in place of the ones a decided record has, and its changelog gets `- <day>, <who ran it>: approved by <names>, in place of <the ones before>`. A record that is not decided is refused, and one that names them already stays as it is. `archie adr edit` is removed | `Adr`, `Archie` | `AdrTest`, `ArchieTest`; not played on a record of a repository |
| A nugget is marked with the comment of its file, read by the comment in any file: `<!-- -->`, `#`, `//`, `/* */`, `'`, `%%`, `--`. A nugget left open is refused with the line that closes it in its own comment. `archie nugget --help` lists the comments from the table the command reads by, and says that `archie slidev` alone puts a nugget in place | `Nugget` | `NuggetTest`, which holds the README's table to the one of the code too; played on our README on 2026-12-14, on no file of another comment |
| `archie man` prints the manual as a reader of the README sees it: without the comments that mark its nuggets, and with a marker that stands in a fence | `Archie`, `Nugget` | `ArchieTest`, `NuggetTest`; not played on a jar |
| `archie init adr` writes the template into the folder of each set of records | `Init`, `Adr` | `InitTest` |
| What `archie adr` keeps in a record carries its label, the glasses of the logo: `[0]-[0]` in the head of the table, and under the changelog | `Adr`, `adr-template.md` | `AdrTest` |
| A drawing carries the mark of its source on its last line, `[0]-[0]` with the SHA-256 of the source and the images of Kroki that drew it. `archie diagrams generate` draws a source whose drawing does not carry its mark and leaves the others, without Kroki for a run that draws nothing; `archie diagrams status` names what a `generate` changes, `A` and `M`, with nothing written and without Docker | `Diagrams`, `Archie` | `DiagramsTest` on a Kroki of the test; played with Kroki 0.38.0 on 2026-12-14 |
| `archie diagrams down` asks Docker what of Kroki is up, stops that, and prints it; where nothing is up it stops nothing and says so | `Diagrams` | `DiagramsTest` on a Docker of the test; played on Docker on 2026-12-14 |
| A drawing takes the style of the repository: `archie diagrams generate` writes the file of the setting `diagrams.style` into each SVG as its `<style>`, the mark names the SHA-256 of the style, and `archie init diagrams` writes the style the tool brings, paper under a drawing | `Diagrams`, `Init`, `diagrams.css` | `DiagramsTest`, `InitTest`; not seen in a browser, on GitHub, or in Confluence |
| `archie slidev list` prints the decks of the folder, a line each with its name and its title, and asks Docker nothing, as `archie adr list` prints the records | `Slidev` | `SlidevTest`; played on our two decks on 2026-12-14 |
| The image of the decks takes its base from a mirror of Microsoft's registry where the line `MCR=<mirror>/` of `.archie` names one | `Slidev`, `docs/slides/Dockerfile` | `SlidevTest`; not played with a mirror |
| Archie speaks in a line of `archie adr`: the fact first, a wink of her own in each line, and the command to type last. A record that is named and is where the command would bring it gets a line on the error stream, and the command ends with 0: `Record 3 is in review already. I will look for work elsewhere.` | `Adr`, `Archie` | `AdrTest`, `ArchieTest` |
| `archie check`: of each section that is on, whether what it needs answers; one that does not is a line, and the others are still checked | `Archie`, `atlassian/Confluence`, `atlassian/Jira`, `Brief` | `ArchieTest`, `CheckTest` on a site of the test; no site and no `claude` played |
| An image is named by its tag and the digest of that tag, `<tag>@sha256:<digest>`: the base of the decks' Dockerfile, the two images of Kroki the tool pulls, and an image a make target runs. `make docker-lint` holds the Dockerfile to hadolint, red on a warning, and the pipeline runs it. [ADR003](../../../adr/adr003-toolchain-security-and-dependency-management.md) | `docs/slides/Dockerfile`, `defaults.yaml`, `Makefile`, `cicd.yaml` | `SettingsTest`, `make docker-lint` |
| `archie check` opens with the line of `adr`, which is always on: `adr: on, git answers: <the version git says>`. Where none of their sections is on, `check`, `up`, and `down` name the sections that are off, and the `archie init` that turns one on | `Archie`, `Adr` | `ArchieTest`, `AdrTest` |
| `archie brief [-s <size>] [-d <detail>] <what is briefed>`: asks `claude -p --append-system-prompt <prompt>`, the prompt from `brief.ai-prompt`, else the skill of the folder, else the jar | `Brief`, `.claude/skills/archie-brief/SKILL.md`, which `build.gradle` puts in the jar | `BriefTest` on a program of the test; `claude` not played |
| `archie wrapper` and `./archiew`: the tool in a repository without an install, the jar of the version it names, its SHA-256 checked on every run | `Wrapper`, `archiew` beside the classes | played on a jar of the machine; no download from a release |
| `archiew.bat`, the twin of `archiew` for `cmd` and PowerShell, on `curl` and `certutil`; `archie wrapper` writes it as a third file | `Wrapper`, `archiew.bat` beside the classes | `WrapperTest`: it is written, its lines end as cmd reads them, and it shares the script's texts; not run on a Windows |
| The jar on a release, `archie-<version>.jar` and `archie.jar` | `build.gradle`, `make jar`, `gh-release-jar`, `.github/workflows/cicd.yaml` | `make jar`; no release carries one yet |
| The page on GitHub Pages hands out the line that gets archie, with the version of the release it is built on; a commit that is no release is refused | `make gh-pages-build` | the refusal, played; not published |
| A release is one build: tagged on the runner, built and checked at its version, and that build is the jar, the download, and the tool that publishes the site | the job `release` of `.github/workflows/cicd.yaml`, `make git-tag-local` | not run: the first merge plays it |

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
- The people a page mentions are a cache the tool keeps, `.archie.cache.yaml`, which starts with `people:` and
  is git ignored, 2026-12-17: nobody writes a file of people by hand. The example commits one of mock people.
- A repository keeps its pages in sets by name under `confluence.pages`, called pages, never roots, and
  `--pages <name>` names one for every command of the sync, a push too, 2026-12-17. The records and the pages
  say nothing of each other.
- The tree Confluence has below our pages is listed by `archie confluence list`, which reads and writes
  nothing, 2026-12-17: nothing is done that can break a page of a colleague.
- A comment of Jira takes a text as `append` does, and after `--` a file; it prints the line of the issue and
  its link, 2026-12-17.
- A skill the tool writes is generic, with each fact once, and one of an earlier release is never written
  over, 2026-12-16. The rules of one home per fact are in the skill the tool writes, 2026-12-17.
- A round trip breaks nothing that exists, 2026-12-17: a pull keeps a block of the file that says what the page
  says, and the history of a page is read with `log` and `diff <version>`, 2026-12-18.
- A drawing is PlantUML or Mermaid, drawn as an SVG by Kroki. The tool generates no draw.io file and converts no
  drawing into another language.
- What is generated to keep is committed under `docs/generated`, a folder per kind; what is generated on the way
  stays under `build`.
- The download with a Java of its own is built for Linux; every other machine takes the jar.
- A section that needs something outside the tool is off as the tool comes, and `adr`, which needs nothing, has
  no line that turns it off. `--off` without a section is refused, and `--reset` is `--all --off` with the name
  of an approval forgotten: the line out of `.archie` of the folder, never out of `~/.archie`.
- `archie init adr` writes the template of the records, in place of `archie adr init`.
- `archie init` starts no program, calls no site, and reads no token; whether what a section needs answers is
  `archie check`. Of `.archie` it reads the name of an approval and the lines `<SECTION>_ENABLED`.
- Of a person's own file only the line `enabled` of a section overrides `archie.yaml`, on and off; every other
  setting is the repository's. A usage refusal ends 1, and 2 stays for a command or a flag the tool does not
  know.
- The tool writes the line of a person too: `--local` and `--global`, named as `git config` names the
  repository and the home folder. A reset with one of them takes the lines `<SECTION>_ENABLED` out of that
  file and leaves the name of an approval.
- The manual has one home, the README: `archie man` prints the one the jar was built with, and `archie help
  <command>` stays the short form.
- A record is a file, and its author changes it in the tool they write in. Who approved it is written by
  `archie adr decide` alone: the first name, a name beside it with `--approver`, and the right name in place
  of a wrong one with `--fix-approver`. `archie adr edit` is no command of the tool, 2026-12-14: it read
  illogical beside `update`.
- A decision that changes is decided again: `archie adr update` sends it back to In review and clears who
  approved, and the approval of the pull request stamps it. The changelog keeps who decided before.
- The commit a change is measured against is the one on `main` where the record last said Decided, found in
  git's history: this repository merges by squash, so a commit of a branch never reaches `main`. `update`
  writes that commit into its line, the first moment it is needed.
- `archie adr diff` reads as `git diff` does, the commits first and the records after `--`.
- What changed is said by the command that shows it, and by a summary where the author gives one, in their
  words or from `claude`.
- The wrapper has a twin for Windows, `archiew.bat`, as `gradlew` has `gradlew.bat`: `cmd` and PowerShell
  need no shell of git.
- The pages and the issues are two commands, `archie confluence` and `archie jira`, as their sections of
  `archie.yaml` are named. `archie atlassian`, which 0.1.1 released, is no command.
- The prompt of a brief has one home, the skill of this repository, and the setting that names another is
  `brief.ai-prompt`. A brief is `s` and `2` where nothing says otherwise, and ends with its size and its detail.
- `archie brief` appends the prompt to what `claude` brings, so a brief is written in the folder, with what the
  folder gives a session. The tool reads and passes no token and no login.

## Not played

- `archie jira comment` on a site
- a download of the jar from a release, and the line the page hands out
- `archie brief` with `claude`, and `archie check` with a site, with Docker, and with `claude`

## Moved on

What the plan of this release held and the release does not: the parity with the scripts and their removal
from `data-contracts-poc`, the pull and the diff of Jira, a command that lints the settings before it runs,
`archie adr export`, a nugget embedded in a page, the tool as a package, the image of Slidev the tool brings,
and a source that cannot be drawn. They are in the catalog of [the releases that follow](../../), 0.2.0, with
what the first runs on a site found.
