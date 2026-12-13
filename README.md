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
archie init
archie lint
archie wrapper
----
archie adr init
archie adr list
archie adr add <title>
archie adr edit <number>
archie adr review
archie adr decide
archie nugget <file>[#<nugget>]
archie slidev up [<deck>]
archie slidev check
archie slidev down
archie slidev export
archie slidev build
archie diagrams generate
archie diagrams up
archie diagrams check
archie diagrams down
archie atlassian confluence status
archie atlassian confluence diff
archie atlassian confluence pull
archie atlassian confluence render <file>
archie atlassian confluence push
archie atlassian jira status
archie atlassian jira render <file>
archie atlassian jira push
archie atlassian jira show <key>
archie atlassian jira list [<JQL>]
archie atlassian jira types
archie atlassian jira move <key> <status>
archie atlassian jira retype <key> <type> [<parent key>]
archie atlassian jira append <key> <text>
archie atlassian jira replace <key> <text> <new text>
----
archie up
archie check
archie down
----
archie help
```

`archie up` starts what archie runs in Docker: the deck that was changed last, in the browser, and Kroki, which
draws the diagrams. One deck plays at a time, on the port of the setting `slidev.port`: `archie slidev up <deck>`
stops the deck that plays and plays that one in its place. `archie check` says what is up, and `archie down`
stops it.

## How to get archie

The tool is one jar, `archie-<version>.jar`, on
[the releases](https://github.com/Mathmagicians/solution-architecture-tools/releases). It runs on the Java 25 of
your machine, the same file on macOS, Linux, and Windows.

In a repository, the tool comes with the checkout, and nobody installs it:

1. Once, in the repository, one line takes the jar of the latest release and has it write the wrapper:

   ```bash
   curl -fsSLO https://github.com/Mathmagicians/solution-architecture-tools/releases/latest/download/archie.jar && java -jar archie.jar wrapper && rm archie.jar
   ```

2. Commit the two files it wrote, `archiew` and `archiew.properties`. The properties name the version and the
   SHA-256 of the jar that wrote them; compare it with the one the release shows beside the jar.

3. Everyone runs the tool through the wrapper, on Windows in the shell git brings:

   ```bash
   ./archiew --version
   ./archiew help
   ```

- `./archiew` downloads the jar of that version once, into `~/.cache/archiew`, and checks it against the
  SHA-256 on every run. Without the SHA-256 it runs nothing.
- A new version of the tool is a change of those two lines.

On a machine of your own, the jar runs as it is: download it, and `java -jar archie-<version>.jar help`.

On Linux without Java, the release has a zip that brings its own, `archie-<version>-linux-x64.zip`: unpack it,
and put its `bin/archie` on your path.

### Additional tools

The jar and a Java 25 are all `archie help`, `archie init`, `archie nugget`, and `archie adr add`, `list`,
`review`, and `decide` need. A workflow that reaches outside the tool needs what it reaches for:

| For | You need | Without it |
|---|---|---|
| `archie atlassian` | a site of Atlassian Cloud, and an account with an API token for Confluence and one for Jira | `render` works; `status`, `pull`, and `push` do not |
| `archie slidev` | [Docker](https://docs.docker.com/get-docker/), and a Dockerfile for Slidev, named by the setting `slidev.dockerfile`; [`docs/slides/Dockerfile`](docs/slides/Dockerfile) is ours | the command says Docker is missing |
| `archie diagrams` | [Docker](https://docs.docker.com/get-docker/); it pulls the two images of [Kroki](https://kroki.io) the settings name | the command says what Docker answered |
| `archie adr edit` | an editor, named by `VISUAL` or `EDITOR` | the command says no editor is named |
| `archie adr decide`, your name as the approver | [`gh`](https://cli.github.com), the command line of GitHub, logged in | name yourself: `--approver`, or the line `ADR_APPROVER` of `.archie` |
| The check that `.archie` is not committed | git | a file of tokens git tracks is not refused |
| The decision records in a pull request | git, GNU make, and a pipeline, [ours](.github/workflows/adr.yaml) is for GitHub | you run `archie adr review` and `decide` at a terminal |
| Building it yourself | Java 25, GNU make, and git | |

## Set up with archie

1. In the repository that holds your pages, write the file of settings:

   ```bash
   archie init
   ```

   It writes `archie.yaml`, every setting with a comment that says what it is and where its value is found in
   Confluence and in Jira. Fill in the values and commit the file. It holds no account and no token.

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

## How to use

A workflow per stakeholder, each with its commands. `archie help <command>` says what a command does, with its
options and an example.

| Workflow | For | Commands |
|---|---|---|
| [Confluence](#confluence) | documentation kept fresh | `archie atlassian confluence` |
| [Jira](#jira) | the developers and their tickets | `archie atlassian jira` |
| [Decision records](#decision-records) | your decisions, decided together | `archie adr` |
| [Slideware](#slideware) | the approval meetings | `archie nugget`, `archie slidev` |
| [Drawings](#drawings) | one design, drawn for every format | `archie diagrams` |

### Confluence

A page is a `.md` file, its `# ` line the title, and a folder is a page with children. [`example/`](example) is a
small tree of pages and issues of an invented team, with its settings, to read and to run:

```bash
archie atlassian confluence render example/<page>.md
```

Colleagues edit the pages in Confluence too. Their edits come into your files first, so a push never writes over
them.

| Step | Command | Gives |
|---|---|---|
| 1. Look | `archie atlassian confluence status` | what a push changes, a line per page, nothing written |
| 2. Pull | `archie atlassian confluence pull` | each page edited in Confluence, in its file as Markdown: the change is the diff of the file in git |
| 3. Edit | the `.md` files | `archie atlassian confluence render <file>` shows a page as Confluence gets it, nothing sent |
| 4. Compare | `archie atlassian confluence diff` | what a push changes in each page, as git shows a difference |
| 5. Push | `archie atlassian confluence push` | the pages as the files |

A line of `status` starts with a letter, as a line of `git status` does, and a page that is the same has no line:

| Letter | The page |
|---|---|
| `A` | is created |
| `M` | is updated |
| `R` | is moved |
| `T` | gets another status |
| `U` | was edited in Confluence since the last push |
| `+` | gets an image attached |
| `<` | was pulled into its file, a line of `pull` |

- A push creates, updates, and moves pages, and removes none. A page of Confluence that no file names is not
  ours: it is left as it is, and no line says it.
- A push is all or nothing: with a page marked `U`, nothing is pushed. `pull` brings the edit into its file, and
  `push --force` writes over it.
- `status`, `diff`, `pull`, and `push` take a `<file>`, after `--` where its name starts with a dash, and handle
  that page only.

### Jira

An issue is a `.md` file too, and it goes the way of a page; an issue is not pulled.

| Step | Command | Gives |
|---|---|---|
| 1. Look | `archie atlassian jira status` | what a push changes, a line per issue, `A` created and `M` updated, nothing written |
| 2. Edit | the `.md` files | `archie atlassian jira render <file>` shows an issue as Jira gets it, nothing sent |
| 3. Push | `archie atlassian jira push` | the issues as the files |

An issue of Jira that no file holds is read and changed by its key:

| Command | Gives |
|---|---|
| `archie atlassian jira show <key>` | the issue: its type, status, parent, summary, and description |
| `archie atlassian jira list [<JQL>]` | the issues of the project, or of the JQL, a line per issue |
| `archie atlassian jira types` | the issue types of the project |
| `archie atlassian jira move <key> <status>` | the issue in that status |
| `archie atlassian jira retype <key> <type> [<parent key>]` | the issue with that issue type, under that parent |
| `archie atlassian jira append <key> <text>` | the text as a paragraph at the end of its description |
| `archie atlassian jira replace <key> <text> <new text>` | the new text where the text stands in its description |

### Decision records

A decision is a record in `docs/adr`, a `.md` file with its number, its status, and its impact at a glance.

| Command | Gives |
|---|---|
| `archie adr init` | the template of the folder, `adr-template.md.sample`, to change as your own |
| `archie adr add <title>` | a new record from the template, with the number after the last one |
| `archie adr list` | the records, a line each: number, status, date, title |
| `archie adr edit <number>` | the record in your editor |

A record is decided the way code is merged: in a pull request. Its status is in the file, so everyone reads it
from the repository.

| Step | Who | Does | The record says |
|---|---|---|---|
| 1. Write | the author | `archie adr add <title>`, and writes the context, the decision, and its impact | Draft |
| 2. Ask | the author | `archie adr review`, commits, and opens a pull request | In review |
| 3. Approve | anyone who may write to the repository | approves the pull request | Decided, approved by them |
| 4. Merge | the author | merges | Decided, on `main` |

- An approval is a commit: the pipeline writes the name of the one who approves into the row `Approved by`, as
  `@<user>`, and commits it to the branch of the pull request with that person as its author. A second approval
  adds a second name.
- A pull request with a record that still says Draft is red, and says which command moves it.
- The same commands work at a terminal: `archie adr decide <number>` stamps a record by hand, with the name of
  `--approver`, or the line `ADR_APPROVER=@First.Last` of your `.archie`, or else your user of GitHub.

The pipeline is three make targets, `adr-check`, `adr-decide`, and `adr-approve`, and a workflow that calls
them: [`.github/workflows/adr.yaml`](.github/workflows/adr.yaml) is ours for GitHub. Another pipeline calls the
same targets, with the branch and the one who approved.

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

- After a change to the deck or to a record, `archie slidev up <deck>` again shows it in the browser.
- `archie slidev export` writes each deck as a PDF and a PowerPoint under `docs/generated/slides`, to commit,
  and `archie slidev build` as a site; both put the nuggets in place the same way.

### Drawings

A diagram is written as text in `docs/diagrams`, a `.puml` file of PlantUML or a `.mmd` file of Mermaid, and
the text is what you edit. The drawing is generated from it, an SVG under `docs/generated/diagrams`, and
committed, so a page, a deck, and a PDF take the same picture. Ours are
[`archies-journey.mmd`](docs/diagrams/archies-journey.mmd) and
[`archie-asks-around.puml`](docs/diagrams/archie-asks-around.puml).

```bash
archie diagrams generate     # docs/diagrams/<name>.mmd as docs/generated/diagrams/<name>.svg
archie diagrams check        # whether Kroki answers
archie diagrams down         # stop it
```

- Kroki draws, in Docker on this machine: `generate` starts it when it is down, and no diagram leaves the
  machine.
- A page shows a drawing as any image, `![the flow](../generated/diagrams/flow.svg)`, and a push attaches it.
- A slide shows it as `<img src="/diagrams/flow.svg">`: `archie slidev` gives a deck the folder of the drawings.
- The settings `diagrams.sources`, `diagrams.drawings`, `diagrams.port`, `diagrams.image`, and
  `diagrams.mermaid-image` name other folders, another port, and other versions of Kroki.

## Build it yourself

```bash
make               # the targets
make check         # format, compile, unit tests, jar: what the pipeline runs
make install       # the command line from this checkout, under ~/.local; PREFIX=<folder> for another place
make download-check   # the download for this machine, unpacked and run on the Java it brings
archie help
```

## Release

- A merge to `main` is a release: the pipeline checks it and tags it `v<version>`, with the version Gradle
  reads from the last tag, the next patch, `make version`. The first one is `0.1.0`.
- The next minor or major is named once: run the workflow `cicd` on `main` with the input `version`, as
  `gh workflow run cicd -f version=0.2.0`, and the patches count on from there.

## Tech Stack

- Java 25 - the tool, and the runtime its download brings, cut by `jlink` to the modules the tool runs on
- Gradle 9.7.1 (Groovy DSL) - wrapper committed
- Spotless 8.10.4 with google-java-format, AOSP style - the formatting of the Java sources
- JUnit Jupiter - the unit tests, at the version Gradle brings for it
- SnakeYAML 2.5 - reads `archie.yaml`
- Jackson 3.2.0 - reads and writes the JSON a site of Atlassian speaks
- Kroki 0.36.0, `yuzutech/kroki` and `yuzutech/kroki-mermaid`, in Docker - draws PlantUML and Mermaid as SVG
- GNU make - the entry point for humans and the pipeline
- GitHub Actions, GitHub Releases, GitHub Packages - the pipeline, the downloads, and the tool as a dependency

## Licence

[MIT](LICENSE).

## Roadmap

The plan is in [`docs/releases`](docs/releases), a folder per release.

- [x] [0.1.1](docs/releases/archived/release-0.1.1/release-0.1.1.md), the command line and its download: the
  decision records, the nuggets, the decks, and a page and an issue rendered as Atlassian gets them
- [ ] [0.1.0](docs/releases/release-0.1.0/release-0.1.0.md), the pages of Confluence and the issues of Jira,
  mirrored from Markdown
- [ ] [0.2.0](docs/releases/release-0.2.0/release-0.2.0.md), the tool in the pipeline of a GitOps repository: the
  architecture decision records mirrored to Confluence with the status of the change, Draft, In review for a pull
  request, Decided for a push to `main`
