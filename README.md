# archie

```
          .    *          .
       *      /\      *
             /* \           .
      .     / *  \     *
           /__<3__\
         8d[0]-[0]b8       * . *
         8  \ uu /  8     /
   [v]   '  /|><|\-------*        [ ]-->[ ]
   [v]     /_|01|_\                 '-->[ ]
   [v]

  Hello, I am Archie Diagnome, a command line for a solution architect.
```

A command line for a solution architect. It supports you to graciously navigate your stakeholders: the developers
and their Jira tickets, the architecture decision records, that document your wisdom over time, documentation kept
fresh in Confluence, and slideware for those approval meetings with IT boards, all with a unix style command line
and a git based flow. Your records, your pages, and your issues are Markdown in your
repository, and you status, pull, and push them.

```
archie init [<section>...] [--all] [--off] [--local | --global]
archie init --reset [--local | --global]
archie lint
archie wrapper
----
archie adr list
archie adr add <title>
archie adr review
archie adr decide
archie adr decide <number> --fix-approver <name>
archie adr diff [<commit> [<commit>]] [--] [<number>...]
archie adr update <number> [<summary>...] [--ai-summary]
archie nugget <file>[#<nugget>]
archie confluence status
archie confluence list
archie confluence log <file>
archie confluence diff
archie confluence diff <version> [<version>] <file>
archie confluence pull
archie confluence render <file>
archie confluence push
archie jira status
archie jira render <file>
archie jira push
archie jira show <key>
archie jira list [<JQL>]
archie jira types
archie jira move <key> <status>
archie jira retype <key> <type> [<parent key>]
archie jira append <key> <text>
archie jira replace <key> <text> <new text>
archie jira comment <key> <text>
archie jira comment <key> -- <file>
archie slidev list
archie slidev up [<deck>]
archie slidev check
archie slidev down
archie slidev export
archie slidev build
archie diagrams generate
archie diagrams status
archie diagrams up
archie diagrams check
archie diagrams down
archie brief [-s <size>] [-d <detail>] <what is briefed>
----
archie up
archie check
archie down
----
archie help
archie man
```

`archie up` starts what archie runs in Docker: the deck that was changed last, in the browser, and Kroki, which
draws the diagrams. One deck plays at a time, on the port of the setting `slidev.port`: `archie slidev up <deck>`
stops the deck that plays and plays that one in its place. `archie check` says what is up, and `archie down`
stops it.

<!-- nugget: get-archie -->
## How to get archie

The tool is one jar, which runs on a Java 25, the same file on macOS, Linux, and Windows, and one executable
per machine, which needs no Java.
[A release](https://github.com/Mathmagicians/solution-architecture-tools/releases/latest) brings it three ways:

| You want archie | You get | You do |
|---|---|---|
| in a repository, at one version for everyone who checks it out | `archiew`, the wrapper, committed with the repository | one line, once |
| on your own machine | `archie`, one executable, which needs no Java | one line, which takes the executable of your machine |
| in a build, as a dependency | the package `dk.mathmagicians.tools:archie` | name the registry and the package in your build |

**`archiew`, in a repository.** The tool comes with the checkout, and nobody installs it:

1. Once, in the repository, one line takes the wrapper from the release:

   ```bash
   curl -fsSL --remote-name-all "https://github.com/Mathmagicians/solution-architecture-tools/releases/latest/download/{archiew,archiew.bat,archiew.properties}" && chmod +x archiew
   ```

2. Commit the three files it took, `archiew`, `archiew.bat`, and `archiew.properties`. The properties name the
   version and the SHA-256 of its jar; compare it with the one the release shows beside the jar.

3. Everyone runs the tool through the wrapper: `./archiew` in a shell, `archiew.bat` in `cmd` and PowerShell on
   Windows.

   ```bash
   ./archiew --version
   ./archiew help
   archiew.bat help        # on Windows
   ```

- `./archiew` downloads the jar of that version once, from its release, into `~/.cache/archiew`, and checks it
  against the SHA-256 on every run, then runs it on the Java 25 of the machine. Without the SHA-256 it runs
  nothing.
- `archiew.bat` does the same with `curl` and `certutil`, which Windows brings, and keeps the jar in the same
  folder, `%USERPROFILE%\.cache\archiew`.
- A new version of the tool is the line of step 1 again: it takes the three files of the release it names, and
  the two lines of `archiew.properties` are what changes.
- Behind a proxy of your company, as Artifactory, your machine names its mirror of GitHub once, with its
  trailing slash, `export ARCHIEW_MIRROR=https://<mirror>/`: `./archiew` takes the jar of every repository from
  there, and the line of step 1 takes the wrapper there too, with that address in place of
  `https://github.com/`. The files you commit keep the public address, and the SHA-256 holds the jar to the
  jar of the release.
- A line `url=<the address of the jar>` of `archiew.properties` names the jar of one repository, where it is
  at another address.

**`archie`, on your own machine.** The tool is one executable, `archie`, which needs no Java. A release holds
the executable of each machine under the name of that machine; one line takes yours and saves it as `archie`,
to put on your path:

| Your machine | Its file on a release | You save it as |
|---|---|---|
| Linux, x64 | `archie-linux-x64` | `archie` |
| macOS, Apple silicon | `archie-macos-aarch64` | `archie` |
| Windows, x64 | `archie-windows-x64.exe` | `archie.exe` |

```bash
curl -fsSLo archie https://github.com/Mathmagicians/solution-architecture-tools/releases/latest/download/archie-linux-x64 && chmod +x archie
./archie --version
```

- On Windows the line is `curl -fsSLo archie.exe` with the file `archie-windows-x64.exe`, and no `chmod`.
- On another machine, as an Intel Mac, `archiew` runs archie on its Java 25.
- `archie lint` reads Java sources with the compiler of a JDK: run it through `archiew`, on a JDK.
- A file of a release is held to the build that made it:
  `gh attestation verify archie -R Mathmagicians/solution-architecture-tools` names the run and the commit.
- The executables carry no signature of Apple or of Microsoft, and macOS and Windows may warn of a file that was
  downloaded. macOS opens it from System Settings, Privacy & Security, Open Anyway:
  [Safely open apps on your Mac](https://support.apple.com/en-us/102445).

**`archie`, in a build.** A build that takes archie as a dependency takes the package
`dk.mathmagicians.tools:archie`, at the version of a release, from the Maven registry of this repository on
GitHub Packages, `https://maven.pkg.github.com/mathmagicians/solution-architecture-tools`. GitHub Packages asks
a token to read a package, a public one too: a personal access token (classic) with the scope `read:packages`,
and in a workflow its `GITHUB_TOKEN` with `packages: read`. The wrapper and the executables ask none.
<!-- /nugget -->

### Additional tools

The tool is all `archie help`, `archie init`, `archie nugget`, and `archie adr add`, `list`, `review`, and
`decide` need: the executable, or the jar and a Java 25. A workflow that reaches outside the tool needs what
it reaches for:

| For | You need | Without it |
|---|---|---|
| `archie lint`, the sources the setting `lint.sources` names | a JDK, whose compiler reads the Java, and `archiew`, which runs the tool on it | the command says this Java brings no compiler |
| `archie adr decide`, your name as the approver | [`gh`](https://cli.github.com), the command line of GitHub, logged in | name yourself: `--approver`, or the line `ADR_APPROVER` of `.archie` |
| `archie adr diff`, `archie adr update` | git, with the history of the repository | the command says git is not on this machine |
| `archie adr update --ai-summary` | [`claude`](https://code.claude.com/docs/en/cli-reference), as `archie brief` needs it, and the section `brief` on | write the summary yourself: `archie adr update <number> <summary>` |
| The decision records in a pull request | git, GNU make, and a pipeline, [ours](.github/workflows/adr.yaml) is for GitHub | you run `archie adr review` and `decide` at a terminal |
| `archie confluence`, `archie jira` | a site of Atlassian Cloud, and an account with an API token for Confluence and one for Jira | `render` works; `status`, `pull`, and `push` do not |
| `archie slidev` | [Docker](https://docs.docker.com/get-docker/), and a Dockerfile for Slidev, named by the setting `slidev.dockerfile`; [`docs/slides/Dockerfile`](docs/slides/Dockerfile) is ours | the command says Docker is missing |
| `archie diagrams` | [Docker](https://docs.docker.com/get-docker/); it pulls the two images of [Kroki](https://kroki.io) the settings name | the command says what Docker answered |
| `archie brief` | [`claude`](https://code.claude.com/docs/en/cli-reference), the command line of Claude Code, logged in; the tool passes it no token | the command says `claude` is not on this machine |
| The check that `.archie` is not committed | git | a file of tokens git tracks is not refused |
| Building it yourself | Java 25, GNU make, and git | |

## Set up with archie

1. In the repository that holds your pages, write the file of settings:

   ```bash
   archie init
   ```

   It writes `archie.yaml`, every setting with a comment that says what it is and where its value is found in
   Confluence and in Jira. Fill in the values and commit the file. It holds no account and no token.

   The tool reads `archie.yaml` of the folder it is run in, and of no folder above it: run it where the file
   is, at the top of your repository. A path a setting names is from that folder.

2. Give the tool your account and its API tokens, in `.archie` beside `archie.yaml`, a name and a value per
   line. [`example/.archie.sample`](example/.archie.sample) lists the names and the scopes each token needs.

   ```bash
   cp example/.archie.sample .archie
   chmod 600 .archie
   echo .archie >> .gitignore
   ```

   - `.archie` is never committed: the tool reads no token from a file git tracks, or one others on the machine
     can read.
   - `~/.archie`, in your home folder, serves every repository: a token it names is taken from there.
   - A variable of the environment of the same name wins over both files, so a pipeline needs no file.

3. Turn on what you use. A section of `archie.yaml` that needs something outside the tool is off until you
   turn it on: `confluence` and `jira`, which need your site, `slidev` and `diagrams`, which need Docker, and
   `brief`, which needs `claude`.

   ```bash
   archie init confluence jira     # those sections on: the line enabled: true under each
   archie init brief               # on, and the skill .claude/skills/archie-brief/SKILL.md, to change as your own
   archie init adr                 # the template of the records, adr-template.md.sample, to change as your own
   archie init diagrams            # on, and the style of the drawings, docs/diagrams/diagrams.css, to change as your own
   archie init slidev --off        # off again
   archie check                    # tests that external tools you have enabled work on this machine
   ```

   - `archie init` changes nothing on a second run, and a file that is there stays as it is, but for the line
     `enabled` of a section you name. `--all` is every section, and `--reset` every section off, with your name
     for an approval out of `.archie`.
   - A command of a section that is off does nothing, and names the `archie init` that turns it on. `render`
     reads a file only, and works where its section is off.
   - With `brief` on, `archie init` writes the skill `.claude/skills/archie-dry/SKILL.md` too: the rule
     `claude` writes by, every fact has one home, to change as your own.
   - With `brief` and `confluence` both on, `archie init` writes the skill
     `.claude/skills/archie-confluence/SKILL.md` too: the rules and the process `claude` keeps your pages by,
     to change as your own.
   - With `confluence` or `jira` on, `archie init` adds the line `.archie.cache.yaml` to `.gitignore`: the
     cache of the tool, what it learned from your site, as the people a page mentions.

4. Turn a section on or off for yourself, where your machine differs from the repository: a private computer
   without Jira, a laptop without Docker. The line is written into your own `.archie`, and `archie.yaml` stays
   as it is.

   ```bash
   archie init jira --off --global     # off for you, in every repository: JIRA_ENABLED=false in ~/.archie
   archie init brief --local           # on for you, in this repository: BRIEF_ENABLED=true in .archie
   archie init --reset --global        # your lines out of ~/.archie: every section follows archie.yaml again
   ```

   A command that is refused by a line of your own names the line and its place.

### archie init

**SYNOPSIS**

```
archie init
archie init <section>... [--off] [--local | --global]
archie init --all [--off] [--local | --global]
archie init --reset [--local | --global]
```

**DESCRIPTION**

Without a section, it writes `archie.yaml`. With a section, it turns that section on, and writes what the
section needs. A section is one of `confluence`, `jira`, `slidev`, `diagrams`, and `brief`; `adr` is always
on, and `archie init adr` writes the template of the records.

A section is on or off in four places, and the first one that says it wins:

| Place | Says it for | Its line | Written by |
|---|---|---|---|
| the environment | one run, or a pipeline | `JIRA_ENABLED=false` | you |
| `.archie` of the folder | you, in this repository | `JIRA_ENABLED=false` | `archie init jira --off --local` |
| `~/.archie` | you, in every repository | `JIRA_ENABLED=false` | `archie init jira --off --global` |
| `archie.yaml` | everyone | `enabled: false` under `jira:` | `archie init jira --off` |

**OPTIONS**

| Option | Does |
|---|---|
| `--off` | turns the sections off, in place of on |
| `--all` | takes every section |
| `--local` | writes your own line, in `.archie` of the folder; it takes a section, `--all`, or `--reset` |
| `--global` | writes your own line, in `~/.archie`; it takes a section, `--all`, or `--reset` |
| `--reset` | turns every section off in `archie.yaml`, and takes your name for an approval out of `.archie`; with `--local` or `--global` it takes your own lines out of that file |

**FILES**

| File | Holds | Committed |
|---|---|---|
| `archie.yaml` | the settings of the repository | yes |
| `.archie` | your account, your tokens, your name for an approval, and your own lines | never |
| `~/.archie` | the same, for every repository on this machine | never |
| `.archie.cache.yaml` | what the tool learned from your site and keeps: the people a page mentions | never |

`.archie` is written for its owner only. One that git tracks, or that others on the machine can read, is
refused.

**EXIT STATUS**

`0`, with `1` for a form above it does not take, which it answers with its usage, and with `2` for a flag it
does not know.

### archie lint

**SYNOPSIS**

```
archie lint
```

**DESCRIPTION**

It reads `archie.yaml` and what that file names, and prints a line per finding,
`<file>:<line>: <what it is about>: <what fails>`, every finding in one run, and nothing when all holds. It
reads no token and calls no site.

| It reads | A finding is |
|---|---|
| `archie.yaml` | a setting the tool does not know, and a folder or a file a setting names that is not there |
| the pages of the folder the setting `confluence.pages` names, or of each set | a link to an anchor that no file places |
| the Java sources of the folder the setting `lint.sources` names | a text a class types that stands in two places |
| the Dockerfile the setting `slidev.dockerfile` names | a last stage that names no `USER`, and a last `USER` that is root |

A link of a page to an anchor is held to an anchor its page places, [How a page is written](#the-text). A link
that stands over two lines is read as a push reads it, and named at the line it opens on:

```
docs/pages/trench/trench.md:14: the-way-out.md#the-ladder: leads to an anchor no file places
```

The sources are read as the compiler of a JDK reads them, and held to one home per fact:

```yaml
lint:
  sources: src
```

```
src/main/java/Ladder.java:12: "the way out": is spelled again in src/test/java/LadderTest.java:30
```

- A mark of one or two characters, a number, a text block, and what an annotation names are no finding.
- A text two facts spell alike has a line in the file `two-facts.txt` of that folder: the text as it is typed,
  and what the facts are. A line whose text stands in one place again is a finding too.

  ```
  "status"   the subcommand, and a name of the JSON of Jira
  ```

- The tool lints the repository it is built in: ours are [`archie.yaml`](archie.yaml) and
  [`src/two-facts.txt`](src/two-facts.txt).

A Dockerfile is held to a user that is not root, so what a container writes into your folders is yours. Root is
named by its name or its number, and a user the build names, `USER ${OWNER}`, is no finding,
[Slideware](#slideware):

```
docs/slides/Dockerfile:2: FROM: is followed by no USER: a container writes as the user of its base
docs/slides/Dockerfile:9: USER root: plays as root: what a container writes is root's
```

**EXIT STATUS**

`0`, with `1` for a finding.

## How to use

A workflow per stakeholder, each with its commands. `archie help <command>` says what a command does, with its
options and an example. `archie man` prints this manual, the README of the version that runs: `archie man | less`.

| Workflow | For | Commands |
|---|---|---|
| [Decision records](#decision-records) | your decisions, decided together | `archie adr` |
| [Confluence](#confluence) | documentation kept fresh | `archie confluence` |
| [Jira](#jira) | the developers and their tickets | `archie jira` |
| [Slideware](#slideware) | the approval meetings | `archie nugget`, `archie slidev` |
| [Drawings](#drawings) | one design, drawn for every format | `archie diagrams` |

### Decision records

A decision is a record in `docs/adr`, a `.md` file with its number, its status, and its impact at a glance.

| Command | Gives |
|---|---|
| `archie init adr` | the template of the folder, `adr-template.md.sample`, and the prompt of a summary, to change as your own |
| `archie adr add <title>` | a new record from the template, with the number after the last one, the day, and your name |
| `archie adr list` | the records, a line each: number, status, date, title |
| `archie adr diff [<number>...]` | what changed in a record since it was decided |
| `archie adr update <number> [<summary>]` | a decided record back in review, with a line in its changelog |

A record is decided the way code is merged: in a pull request. Its status is in the file, so everyone reads it
from the repository.

<!-- nugget: adr-review -->
| Step | Who | Does | The record says |
|---|---|---|---|
| 1. Write | the author | `archie adr add <title>`, and writes the context, the decision, and its impact | Draft |
| 2. Ask | the author | `archie adr review`, commits, and opens a pull request | In review |
| 3. Approve | anyone who may write to the repository | approves the pull request | Decided, approved by them |
| 4. Merge | the author | merges | Decided, on `main` |
<!-- /nugget -->

<!-- nugget: adr-approval -->
- An approval is a commit: the pipeline writes the name of the one who approves into the row `Approved by`, as
  `@<user>`, and commits it to the branch of the pull request with that person as its author. A second approval
  adds a second name.
- A pull request with a record that still says Draft is red, and says which command moves it.
- The same commands work at a terminal: `archie adr decide <number>` stamps a record by hand, with the name of
  `--approver`, or the line `ADR_APPROVER=@First.Last` of your `.archie`, or else your user of GitHub.
- A wrong name is fixed by the command that wrote it: `archie adr decide <number> --fix-approver @First.Last`
  writes the name in place of the ones there, and the changelog says who stood there.
<!-- /nugget -->

The pipeline is three make targets, `adr-check`, `adr-decide`, and `adr-approve`, and a workflow that calls
them: [`.github/workflows/adr.yaml`](.github/workflows/adr.yaml) is ours for GitHub. Another pipeline calls the
same targets, with the branch and the one who approved, with `ADR_RECORDS=<folder>` where the records are
in another folder than `docs/adr`, and with `ADR_DRAFT=<word>` where the setting `adr.draft` names another
word than Draft.

A decision that changes is decided again. You change the record in your editor, and the tool keeps its
history in the record:

<!-- nugget: adr-update -->
| Step | Who | Does | The record says |
|---|---|---|---|
| 1. Look | the author | `archie adr diff <number>` | what changed since it was decided, as git shows a difference |
| 2. Update | the author | `archie adr update <number> <summary>`, commits, and opens a pull request | In review, approved by Pending, and a line in its changelog |
| 3. Approve | anyone who may write to the repository | approves the pull request | Decided, approved by them, and a line in its changelog |
<!-- /nugget -->

```markdown
| `[0]-[0]` | kept by `archie adr` |
|---|---|
| Status | In review |
| Created | 2026-12-10, @Archie.Diagnome |
| Updated | 2026-12-13, @Greta.Gnome |
| Approved by | Pending |

## Changelog

- 2026-12-12, @Archie.Diagnome: decided
- 2026-12-13, @Greta.Gnome: updated since cb45b6a, a deck plays on four ports, where it played on one. archie adr diff cb45b6a -- 2

<sub>`[0]-[0]` kept by `archie adr`</sub>
```

- The table and the changelog are kept by the tool, and carry Archie's glasses, `[0]-[0]`. The rest of the
  record is yours.
- A line of the changelog stays as it is written: the next one is added under it.
- `cb45b6a` is the commit on `main` where the record last said Decided. `archie adr update` finds it in git's
  history, and the line names the command that shows the change.
- `archie adr diff` reads as `git diff` does, the commits first and the records after `--`: `archie adr diff
  cb45b6a 9d0e1f2 -- 2` is record 2 between two commits.
- `archie adr update <number> --ai-summary` has `claude` write the summary from the diff, with the prompt
  `.claude/skills/archie-adr-summary/SKILL.md`, which `archie init adr` writes, to change as your own.

A repository keeps more than one set of records, and they never mix: the records of a team beside the records
of the guild it belongs to, each in its own folder.

<!-- nugget: adr-records -->
```yaml
adr:
  records:
    burrow: docs/adr          # the first: what archie adr works on
    guild: docs/guild/adr     # archie adr list --records guild
```

- `--records <name>` names the set a command of `archie adr` works on. Without it, the first set of
  `archie.yaml` is taken.
- A set has numbers of its own, and a template of its own, `adr-template.md.sample` in its folder, which
  `archie init adr` writes.
- One folder, `records: docs/adr`, has no name and needs none.
- A set says its status in words of its own where its entry names them: under `guild:` the lines
  `folder: docs/guild/adr` and `decided: Accepted`. A word it leaves out is the repository's.
<!-- /nugget -->

- The settings `adr.records`, `adr.template`, `adr.ai-prompt`, `adr.draft`, `adr.in-review`, and `adr.decided`
  name another folder or several sets, one template for every set, another prompt for a summary, and other
  words for the three statuses.

### Confluence

A page is a `.md` file, its `# ` line the title, and a folder is a page with children:
[How a page is written](#how-a-page-is-written) says what each line of it becomes. [`example/`](example) is a
small tree of pages and issues of an invented team, with its settings, to read and to run in that folder:

```bash
cd example
archie confluence render pages/trench/the-way-out.md
```

Colleagues edit the pages in Confluence too. Their edits come into your files first, so a push never writes over
them. The workflow is pull, compare, push, on the one branch that holds the pages as Confluence has them:

| Step | Command | Gives |
|---|---|---|
| 1. Look | `archie confluence status` | what a push changes, a line per page, nothing written; `U` is a page a colleague edited |
| 2. Pull | `archie confluence pull` | each page edited in Confluence, merged into its file as git merges: your edits stay beside theirs |
| 3. Commit | `git diff`, and `git commit` | what the pull changed in each file, kept in git |
| 4. Edit | the `.md` files | `archie confluence render <file>` shows a page as Confluence gets it, nothing sent |
| 5. Compare | `archie confluence diff` | what a push changes in each page, as git shows a difference |
| 6. Push | `archie confluence push` | the pages as the files |

A line of `status` starts with a letter, as a line of `git status` does, and a page that is the same has no line:

| Letter | The page |
|---|---|
| `A` | is created |
| `M` | is updated |
| `R` | is moved |
| `T` | gets another status |
| `U` | was edited in Confluence since the last push |
| `!` | loses what its file cannot hold, which stops a push |
| `+` | gets an image attached |
| `<` | was pulled into its file, a line of `pull` |
| `?` | is in Confluence under your pages, and no file names it, a line of `list` |

- A push creates, updates, and moves pages, and removes none. A page of Confluence that no file names is not
  ours: it is left as it is, and no line says it.
- `archie confluence list` lists the tree Confluence has under your pages, as `archie adr list` lists the
  records: each page with its id and its title under its parent, and a page no file names with the sign
  `?`. With a `<file>` it is the tree under that page. It reads, and writes nothing.
- `archie confluence log <file>` lists the versions Confluence has of a page, as `git log` lists commits:
  the latest first, a line each with its number, when it was written, who wrote it, and its message.
  `archie confluence diff 12 14 -- <file>` shows what changed from version 12 to version 14, and
  `archie confluence diff 12 -- <file>` version 12 beside the file. Both read, and write nothing.
- A pull changes what was edited in Confluence, and nothing else: a block of the file that says what the
  page says stays as the file writes it, with its line breaks, its links, and its comments. A page nobody
  edited gives its file back character by character. A block a pull writes keeps a link and an anchor whole
  on a line, and no line of it opens with what opens a list, a heading, a quote, or a row.
- A paragraph a colleague opens with such a mark stays a paragraph: a pull writes a backslash before the mark,
  `\- no list` and `2\. no step`, as GitHub shows it, and a push reads the line as its words.
- A pull merges as git does: it compares the file as it is on your disk, committed or not, with the page, and
  with the version of the page the file last held, which Confluence keeps. A block you changed since the last
  push or pull stays, beside the blocks a colleague edited in Confluence.
- A block edited in both places is in the file twice, between the marks git writes, yours first. The pull ends
  red and names the file. Keep what is right and take the marks out: a push of a file with a mark is refused.

  ```markdown
  <<<<<<< files
  We dig sideways, because the rock is above.
  =======
  We dig upwards, with a ladder.
  >>>>>>> confluence
  ```

- A pulled file is committed before anything else. Confluence takes a page as pulled once a pull wrote it into
  its file: a file git puts back as it was, by `git restore` or `git stash`, and the file of another branch,
  show no `U`, and a push of one writes over the colleague's edit.
- A push is all or nothing: with a page marked `U`, nothing is pushed. `pull` brings the edit into its file, and
  `push --force` writes over it.
- A push writes what changed and leaves the rest: an element of the page that says what its file says stays as
  Confluence holds it, with the width and the layout a colleague gave it. A table whose rows change in the
  file keeps its layout, and the widths of its columns as long as it has as many columns. A page that says
  what its file says has no line and gets no version, and its line `Updated` keeps its day.
- A comment a colleague put on words of the page stays on them, as long as the file has those words: on words
  that are bold, a link, or code too.
- A push loses nothing of a page without a word. What a colleague put there and the tool does not read, a
  macro as the contents of a page, a date, an emoticon, a task, words in italics or in colour, stays where
  its file says what its element says, and one on a line of its own stays above the text written under it.
  Where a push writes the element it stands in, `status` names it on a line `!`, with the file and the line,
  and nothing is pushed: change the line in Confluence and pull, or `push --force` writes the page without
  it. A comment whose words the file breaks, with bold in the middle of them, is named the same way.
- A link a colleague made to a page stays on its words, where the file changes the words around them: a link
  to a page no file names, and one on other words than the name of its page. A link by a name of a page comes
  off where the file writes the name as words.
- An anchor a colleague placed, and a link to one, stay on the page: a file that holds none takes none off.
  Where the file changes the words around them, the anchor is in the element written in their place, and the
  link on its words, with the space of its page where that is another. An anchor leaves a page with the
  element it stands in, or in Confluence; one on a line of its own stays where the element under it leaves.
- An image that is on the page as its file is, is not attached again.
- `status`, `diff`, `pull`, and `push` take a `<file>`, after `--` where its name starts with a dash, and handle
  that page only. Two dashes with no file after them name no page and are answered with the usage:
  `archie confluence push -- $file`, with a variable that is empty, pushes nothing.
- An image names its size in its title, `![the ladder](ladder.svg "sm")`, and the setting `confluence.sizes`
  says how wide a name is, in one place: the tool brings `sm`, `md`, and `lg`. Only the width is set, so a
  picture keeps its ratio, and one file is a thumbnail in a table and a drawing under a heading.
- A fold is written as a browser folds it, a block of `<details>` with its title in `<summary>`. On the page it
  is the macro `expand`, and a pull reads it back as the block:

  ```markdown
  <details>
  <summary>The way out, step by step</summary>

  We dig upwards, because the way out is up.

  </details>
  ```

- A drawing a colleague drew on the page with draw.io is pulled as a fence with its name,
  `` ```drawio the-ladder.drawio ``, and stays theirs: a push leaves it on the page, and no Mermaid is made of
  it.

A repository keeps more than one set of pages, each the tree of a folder under a page of its own in
Confluence: the pages of a team beside the pages of the guild it belongs to.

```yaml
confluence:
  pages:
    burrow:
      folder: docs/pages
      root-page: 1001
    guild:
      folder: docs/guild
      root-page: 2002
```

- A command takes every set, in the order of `archie.yaml`, and prints the lines of a set under its name,
  `guild:`. A push is all or nothing over the sets it takes.
- `--pages <name>` names the one set a command works on: `archie confluence push --pages guild` pushes the
  pages of the guild, and an edit in Confluence on a page of the burrow does not stop it. A `<file>` is of
  the set whose folder holds it.
- A set has titles of its own: a name in a text is a link to a page of its set.
- One folder, `pages: docs/pages` beside `root-page`, has no name and needs none. Beside sets, `root-page`
  is refused: a set names its own.
- The people are one cache for every set, `.archie.cache.yaml` beside `archie.yaml`.

### Jira

An issue is a `.md` file too, written as [a page is](#how-a-page-is-written), and it goes the way of a page; an
issue is not pulled.

| Step | Command | Gives |
|---|---|---|
| 1. Look | `archie jira status` | what a push changes, a line per issue, `A` created and `M` updated, nothing written |
| 2. Edit | the `.md` files | `archie jira render <file>` shows an issue as Jira gets it, nothing sent |
| 3. Push | `archie jira push` | the issues as the files |

An issue of Jira that no file holds is read and changed by its key:

| Command | Gives |
|---|---|
| `archie jira show <key>` | the issue: its type, status, parent, components, links, summary, and description |
| `archie jira list [<JQL>]` | the issues of the project, or of the JQL, a line per issue |
| `archie jira types` | the issue types of the project |
| `archie jira move <key> <status>` | the issue in that status |
| `archie jira retype <key> <type> [<parent key>]` | the issue with that issue type, under that parent |
| `archie jira append <key> <text>` | the text as a paragraph at the end of its description |
| `archie jira replace <key> <text> <new text>` | the new text where the text stands in its description |
| `archie jira comment <key> <text>` | the text as a comment on the issue, which stays as it is; it prints the link of the issue |
| `archie jira comment <key> -- <file>` | the Markdown of the file as that comment |

### Slideware

A deck is a `.md` file of `docs/slides`, played by Slidev in Docker. A slide is compact, so it takes a nugget of a record or a
page, a named part of it, and never a copy: the text and the drawing have one home.

1. Name the nugget where the text lives, between two comments:

   ```markdown
   <!-- nugget: the-decision -->
   We dig upwards, because the way out is up.
   <!-- /nugget -->
   ```

2. Find it and look at it:

   ```bash
   archie nugget docs/adr/adr001-the-tool-and-its-stack.md                 # the nuggets of a file
   archie nugget docs/adr/adr001-the-tool-and-its-stack.md#the-decision    # that nugget
   ```

3. In the deck, write a line where the nugget goes, with its address, `<file>#<nugget>`:

   ```markdown
   <!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#the-decision -->
   ```

4. Play the deck. The tool puts each nugget in place of its line, writes the deck it plays under `build/slides`,
   and leaves your deck as it is. A nugget that is not there stops the command, which names the file and the
   nugget.

   ```bash
   archie slidev up <deck>
   ```

- `archie slidev list` names the decks of the folder, a line each with its title, as `archie adr list` names
  the records.
- After a change to the deck or to a record, `archie slidev up <deck>` again shows it in the browser.
- A deck gets what its folder holds beside the decks, the pictures of `public`, the styles, the components: a
  slide shows `public/images/hat.svg` as `<img src="/images/hat.svg">`. The setting `slidev.mounts` gives it
  folders of the repository too, each at its place in the folder of the decks, as the line
  `public/trench: example/pages/trench`; without the setting a deck gets the drawings, at `public/diagrams`.
  What is added to `public` while a deck plays is there after `archie slidev down` and `up`.
- On a machine that may not pull from Microsoft's registry, the line `MCR=<mirror>/` of your `.archie` names a
  mirror of it, with its trailing slash: the image of the decks takes its base from there. A Dockerfile of your
  own takes it as `ARG MCR`, as ours does.
- What Slidev writes is yours, and never root's: the tool makes the folders a deck is written into, and builds
  the image for their owner, a user and a group by their numbers. A Dockerfile of your own takes them as
  `ARG OWNER` and plays as `USER ${OWNER}`, as ours does; without the two lines it plays as the user its image
  has.
- `archie slidev export` writes each deck as a PDF and a PowerPoint under `docs/generated/slides`, to commit,
  and `archie slidev build` as a site; both put the nuggets in place the same way.

A nugget lives in any file, marked with the comment that file writes, each marker a line of its own. It closes
as it opens: `# /nugget` for `# nugget: <name>`. `archie nugget --help` lists the comments too.

<!-- nugget: nugget-comments -->
| The marker | In |
|---|---|
| `<!-- nugget: <name> -->` | Markdown, HTML, SVG, XML |
| `# nugget: <name>` | a Makefile, YAML, a shell script, a Dockerfile |
| `// nugget: <name>` | Java, Gradle, JavaScript, TypeScript |
| `/* nugget: <name> */` | CSS |
| `' nugget: <name>` | PlantUML |
| `%% nugget: <name>` | Mermaid |
| `-- nugget: <name>` | SQL |
<!-- /nugget -->

- Only `archie slidev` puts a nugget in place, for `up`, `export`, and `build`. GitHub shows a file as it is,
  and `archie man` prints this manual without the markers of its own nuggets.
- A nugget of code comes as its lines: the deck writes the fence around the line that takes it.

### Drawings

A diagram is written as text in `docs/diagrams`, a `.puml` file of PlantUML or a `.mmd` file of Mermaid, and
the text is what you edit. The drawing is generated from it, an SVG under `docs/generated/diagrams`, and
committed, so a page, a deck, and a PDF take the same picture. Ours are
[`archies-journey.mmd`](docs/diagrams/archies-journey.mmd) and
[`archie-asks-around.puml`](docs/diagrams/archie-asks-around.puml).

<!-- nugget: diagrams-commands -->
```bash
archie init diagrams         # on, and the style of the drawings, docs/diagrams/diagrams.css
archie diagrams generate     # docs/diagrams/<name>.mmd as docs/generated/diagrams/<name>.svg
archie diagrams status       # what generate would draw, a line per drawing, nothing written
archie diagrams check        # whether Kroki answers
archie diagrams down         # stop it
```
<!-- /nugget -->

<!-- nugget: diagrams-rules -->
- Kroki draws, in Docker on this machine: `generate` starts it when it is down, and no diagram leaves the
  machine.
- A drawing takes your style: `generate` writes the CSS file `docs/diagrams/diagrams.css` into each SVG, and a
  change of it makes every drawing `M`. `archie init diagrams` writes ours, to change as your own: paper under
  a drawing, so its lines show on a dark page. Without the file a drawing is as Kroki drew it.
- A page shows a drawing as any image, `![the flow](../generated/diagrams/flow.svg)`, and a push attaches it.
- A slide shows it as `<img src="/diagrams/flow.svg">`: `archie slidev` gives a deck the folder of the drawings,
  unless the setting `slidev.mounts` names other folders, [Slideware](#slideware).
<!-- /nugget -->

- A drawing carries the mark of its source on its last line, under Archie's glasses, `[0]-[0]`: the SHA-256 of
  the source and the images of Kroki that drew it. `generate` draws a source that changed and leaves the others,
  and `status` names a drawing that is behind its source, `A` not drawn and `M` changed, without Docker.
- The settings `diagrams.sources`, `diagrams.drawings`, `diagrams.style`, `diagrams.port`, `diagrams.image`, and
  `diagrams.mermaid-image` name other folders, another style, another port, and other versions of Kroki.

### How a page is written

A page, an issue, a record, and a deck are Markdown that reads as it is: GitHub and your editor show the file,
and nothing in it is written for a tool alone to read. What Confluence, Jira, and a deck have more of, the tool
gives them from that same text. [`example/`](example) has the lines below in a page or an issue.

#### The tree

The folder of the setting `confluence.pages` is the tree of the pages, and the one of `jira.issues` the tree of
the issues.

| In the folder | Is |
|---|---|
| the first line of a file that starts with `# ` | the title of the page, the summary of the issue |
| a folder with a file of its name, `trench/trench.md` | a page, an issue |
| another `.md` file of that folder, and a folder in it | a child of that page, an issue with that one as its parent |
| the one `.md` file at the top of the pages | the page the setting `confluence.root-page` names, or the `root-page` of its set |

A title has parts, as `Trench | The Way Out` has two, and a text names the page by the last one, `The Way Out`.

#### The header

What a file says that is no text of its page is in its header, its first lines, between two lines `---`.

| Line | Says |
|---|---|
| `confluence-id: <id>` | which page of Confluence the file is. A push writes it into the file of a page it creates, so the file keeps its page when its title or its folder changes |
| `confluence-width: fixed` | that the page has the narrow width. Without the line it is as wide as the window |
| `confluence-columns: code-right` | that the page shows its code beside what explains it, in [two columns](#two-columns) |
| `confluence-sync: children` | on the page of a folder at the top, beside its `confluence-id`: the page is another's and stays as it is, and its children are yours |
| `jira-key: <key>` | which issue of Jira the file is. A push writes it into the file of an issue it creates |
| `type: Story` | the issue type. Without the line it is `Task` |
| `labels: trench ladder` | the labels, a space between them |
| `priority: High` | the priority |
| `assignee: @Greta.Gnome` | the one the issue is assigned to, a name the people of the cache have |
| `components: Shoring, Water Works` | the components, by their names, a comma between them. Without the line they stay as Jira has them |
| `parent: TRENCH-9` | the parent of an issue no folder gives one, as an Epic under an issue no file holds |
| `blocks: TRENCH-2` | a link to that issue, by the words Jira shows the link with, as `is blocked by` and `relates to` are. A push sets a link, and removes none |
| `jira-sync: children` | beside its `jira-key`: the issue is another's and stays as it is, and its children are yours |

#### The text

A page and an issue take the Markdown GitHub shows: headings, paragraphs, lists with two spaces a level, tables,
fenced code, `code`, **bold**, and links. A page takes more, each written as Markdown that reads by itself:

| You write | GitHub shows | Confluence gets |
|---|---|---|
| a quote, `> The first step is this sprint.` | a quote | an info panel |
| a row `Status` in a table, with `In review` beside it | the row | the row, and the status of the page |
| a table whose header row is empty | a table without a header | a table with its first column as the header |
| the heading `## Pages` | the heading | the heading, and the children of the page listed under it |
| the name of a page as it stands, `The Way Out` | the words | a link to that page |
| the name in double brackets, `[[Home]]` | the name in its brackets | a link to that page |
| `@Greta.Gnome` | the name | a mention of that person |
| a link to Jira, `[the board](https://<your-site>.atlassian.net/browse/TRENCH-1)` | a link | a smart link: Confluence shows what it leads to |
| an image, `![The ladder](ladder.svg "sm")` | the image | the image attached to the page, as wide as `sm` is |
| `{status:Done:Green}` | the words in their braces | a status label in that colour |
| `<sub>the small print</sub>` | small text | small text |
| an anchor, `<a name="the-ladder"></a>` | nothing, and a place a link leads to | the macro `anchor` in that place |
| a link to an anchor, `[the ladder](the-way-out.md#the-ladder)` | a link to that place of the file | a link to that anchor of the page |
| a comment, `<!-- a note -->` | nothing | nothing, and an issue of Jira nothing either |
| a fence `jira` that holds a JQL | the JQL as code | the issues of the JQL, as a table of Jira |
| a fence `yaml contract.yaml` | what the fence holds | the file of that name, under a panel that says it is generated |
| a fence `mermaid flow.drawio` that holds Mermaid | the Mermaid, drawn | the drawing `flow.drawio` beside the page, in draw.io |
| a fence `mermaid` | the Mermaid, drawn | the Mermaid as code |

- A name of several words is a link as it stands, in a paragraph, a list, and a table, and so is a whole
  title, `Trench | The Way Out`, its bar written `\|` in a cell. A name of one word, a heading, and the page
  itself are no link; the double brackets make a link of any name, and of a whole title.
- A quote goes on over an empty line that holds its mark, `>`: its paragraphs, its lists, and its code blocks
  are one info panel, and a pull reads the panel back as that quote.
- A status the tool knows has its colour, Draft, Ready for review, In review, In progress, Approved, and
  Decided, and another word is taken as written. A page without the row has the status of the setting
  `confluence.default-status`.
- A person is named as `@First.Last`, and the tool keeps who that is: the section `people:` of its cache,
  `.archie.cache.yaml` beside `archie.yaml`, a line per person, `First.Last: <the account id of Atlassian>`.
  A pull adds a person a page mentions, and so does a push before it writes that page: a mention stays a
  mention on a machine whose cache is empty. The file is git ignored. [`example/`](example/.archie.cache.yaml)
  has no site to learn from: its cache is written by hand, and committed.
- An anchor stands where a reader lands: after the words of a heading, in a cell of a table, or on a line of a
  paragraph. A link leads to it by the file of its page, named from the folder of the file that links, and
  `[the ladder](#the-ladder)` leads to an anchor of the page itself. A pull reads both back, and
  [`archie lint`](#archie-lint) names a link to an anchor no file places. A page no file holds is named by
  its title, `[the first step](Trench | The Stairs#the-first-step)`: a pull writes the link so, and a push
  writes it back. A `)`, a `#`, a `/`, and a `%` of such a title are written as an address writes them, `%29`,
  `%23`, `%2F`, and `%25`; what holds a slash before an anchor is a path, and a link as typed.
- A push writes the day into the page, as a row `Updated` of the table the page opens with, or else as its first
  line.
- The file a fence names, a `.yaml` or a `.yml`, is beside the page, or in a folder under the setting
  `confluence.mirrored-files`. The fence of Jira needs the setting `confluence.jira-server`, and the drawing of
  draw.io `confluence.drawio-macro`.

#### Two columns

A page of Confluence shows its code beside what explains it where its header asks for that, and its text says
nothing of it: GitHub shows the same file top to bottom.

````markdown
---
confluence-columns: code-right
---
# Trench | The Way Out

## The ladder

A service builds with one command, and the pipeline runs the same one.

```bash
make check
```
````

- What stands before a code block is the left column, and the code the right: a paragraph, a list, a table,
  an image, as many as there are since the heading or the code block before.
- Code blocks that follow each other share the right column.
- What no code block follows is as wide as the page: a heading, a section without code, and the text after the
  last code block.
- A pull brings the page back top to bottom, as it is written.

#### A nugget and a drawing

A text and a drawing have one home, and the file that shows them takes them from there.

- A part a deck takes is marked where it lives, by two comment lines that GitHub, Confluence, and Jira do not
  show: [Slideware](#slideware). A page with a nugget named is the same page as without it.
- A pull keeps the comments of a file, which a page never holds: the two lines of a nugget stay around its
  text, also where that text was edited in Confluence.
- A drawing for every reader is an image line, `![the flow](../generated/diagrams/flow.svg)`, of a drawing
  `archie diagrams generate` drew: [Drawings](#drawings).

## The constitution

Four rules hold for every command and every feature: a round trip changes nothing, nothing breaks and nothing
is lost, a command reads as `git` and `gh` read, and the help says what a command takes. They are
[ADR000](docs/adr/adr000-the-constitution-of-archie.md), and `archie nugget
docs/adr/adr000-the-constitution-of-archie.md#the-constitution` prints them. The record opens with what archie
is for, and adopts DRY, one home per fact.

## Build it yourself

```bash
make               # the targets
make check         # format, compile, unit tests, jar: what the pipeline runs
make install       # the command line from this checkout, under ~/.local; PREFIX=<folder> for another place
make docker-lint      # the Dockerfile of the decks, held to hadolint's rules; it needs Docker
make slides-mounts-check   # a deck built on Docker by the command line of this checkout, held to what its mounts bring; it needs Docker
make docker-root-check     # security: no file a container wrote under build is root's; after slides-mounts-check
make release-stage    # the files of a release ci builds, the jar after its check, its wrapper, and its notes, in build/staged
make native-check     # after release-stage: archie as the executable of this machine, built from that jar, and asked for its version; it needs native-image of GraalVM on the path
make gradle-verification   # after a change of a dependency: the SHA-256 Gradle holds every jar to
archie help
```

On Windows, `make` runs in Git Bash, the shell Git for Windows brings: `make install` puts `archie` under
`~/.local/bin` there as on macOS and Linux.

## Release

- A merge to `main` is a release: the pipeline checks it and tags it `v<version>`, with the version Gradle
  reads from the last tag, the next patch, `make version`. The first one is `0.1.0`.
- A release is one build. The job `ci` builds the jar once, at the version it is released as, checks it, and
  hands it on. The job `native` builds the executable of each machine from that jar, on a runner of that
  machine, and asks it for its version: it compiles no source and plays no test. The job `cd` alone publishes,
  and builds nothing: the tag, the release with the jar, its wrapper, and the executables on it, each attested,
  the package on GitHub Packages, and the site.
- Until `cd` publishes it, a build is a candidate: the files of its run, which no repository takes. The step
  of `cd` that creates the release on GitHub, with its files, is what makes it a release.
- A release is published with its files, and does not change: a file it holds stays as it is. It says how to
  get it: its notes open with [How to get archie](#how-to-get-archie), with that release where this page says
  the latest, and name its features. The record is [ADR003](docs/adr/adr003-toolchain-security-and-dependency-management.md), The
  pipeline.
- The next minor or major is named once, by the line `release=0.3.0` of `gradle.properties`: it is the next
  release while it is above the next patch of the last tag, and the patches count on from there. The input
  `version` of the workflow `cicd` names the version of one run, as `gh workflow run cicd -f version=0.3.0`.

## Tech Stack

- Java 25 - the tool
- GraalVM Community Edition 25.6.5.1, its `native-image` - builds the executable of a machine from the jar,
  held to the SHA-256 of its archive
- Gradle 9.7.1 (Groovy DSL) - wrapper committed and held to the SHA-256 of its distribution, and every jar held
  to its SHA-256 in `gradle/verification-metadata.xml`
- Spotless 8.10.4 with google-java-format, AOSP style - the formatting of the Java sources
- JUnit Jupiter - the unit tests, at the version Gradle brings for it
- SnakeYAML 2.5 - reads `archie.yaml`
- Jackson 3.2.0 - reads and writes the JSON a site of Atlassian speaks
- Kroki 0.39.0, `yuzutech/kroki` and `yuzutech/kroki-mermaid`, in Docker - draws PlantUML and Mermaid as SVG
- hadolint 2.16.1, `hadolint/hadolint`, in Docker - holds the Dockerfile of the decks to its rules
- An image is named by its tag and the digest of that tag, a jar by its version and its SHA-256:
  [ADR003](docs/adr/adr003-toolchain-security-and-dependency-management.md)
- GNU make - the entry point for users and the pipeline
- GitHub Actions - the pipeline
- GitHub Releases - the files of a release: the jar, its wrapper, and an executable per machine
- GitHub Packages - the jar as a package, for a build that takes archie as a dependency

## Licence

[MIT](LICENSE).

## Roadmap

The plan is in [`docs/releases`](docs/releases), a folder per release, and a release says what it holds.

- [x] [0.1.1](docs/releases/archived/release-0.1.1/release-0.1.1.md)
- [x] [0.2.0](docs/releases/archived/release-0.2.0/release-0.2.0.md)
- [ ] [0.3.0](docs/releases/release-0.3.0/release-0.3.0.md)
- [ ] [0.4.0](docs/releases/release-0.4.0/release-0.4.0.md)
