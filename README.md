# arch-tool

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
arch-tool help
arch-tool init
arch-tool adr init
arch-tool adr list
arch-tool adr add <title>
arch-tool adr edit <number>
arch-tool adr review
arch-tool adr decide
arch-tool nugget <file>[#<nugget>]
arch-tool slidev up <deck>
arch-tool slidev check
arch-tool slidev down
arch-tool slidev export
arch-tool slidev build
arch-tool atlassian confluence status
arch-tool atlassian confluence pull
arch-tool atlassian confluence render <file>
arch-tool atlassian confluence push
arch-tool atlassian jira status
arch-tool atlassian jira render <file>
arch-tool atlassian jira push
```

## Install

Download `arch-tool` for your machine, macOS, Linux, or Windows, from
[github.com/Mathmagicians/solution-architecture-tools/releases](https://github.com/Mathmagicians/solution-architecture-tools/releases),
and unpack it. It runs on the Java 25 of your machine.

```bash
arch-tool help
arch-tool --version
```

## Requirements

| For | You need |
|---|---|
| The tool | to download it from [the releases](https://github.com/Mathmagicians/solution-architecture-tools/releases); its dependencies are baked in, and it runs on Java 25 |
| `arch-tool atlassian` | a site of Atlassian Cloud, and an account with an API token for Confluence and one for Jira |
| `arch-tool adr edit` | an editor, named by `VISUAL` or `EDITOR` |
| `arch-tool slidev` | Docker, and a Dockerfile for Slidev, named by the setting `slidev.dockerfile`; [`slides/Dockerfile`](slides/Dockerfile) is ours |
| Building it yourself | Java 25, GNU make, and git |

## Set up

1. In the repository that holds your pages, write the file of settings:

   ```bash
   arch-tool init
   ```

   It writes `arch-tool.yaml`, every setting with a comment that says what it is and where its value is found in
   Confluence and in Jira. Fill in the values and commit the file. It holds no account and no token.

2. Give the tool your account and its API tokens, in `.arch-tool` beside `arch-tool.yaml`, a name and a value per
   line. [`example/.arch-tool.sample`](example/.arch-tool.sample) lists the names and the scopes each token needs.

   ```bash
   cp example/.arch-tool.sample .arch-tool
   chmod 600 .arch-tool
   echo .arch-tool >> .gitignore
   ```

   - `.arch-tool` is never committed: the tool reads no token from a file git tracks, or one others on the machine
     can read.
   - `~/.arch-tool`, in your home folder, serves every repository: a token it names is taken from there.
   - A variable of the environment of the same name wins over both files, so a pipeline needs no file.

## Use

Colleagues edit the pages in Confluence too. Their edits come into your files first, so a push never writes over
them.

| Step | Command | Gives |
|---|---|---|
| 1. Look | `arch-tool atlassian confluence status` | the plan, a line per page, nothing written |
| 2. Pull | `arch-tool atlassian confluence pull` | each page edited in Confluence, in its file as Markdown: the change is the diff of the file in git |
| 3. Edit | the `.md` files | `arch-tool atlassian confluence render <file>` shows a page as Confluence gets it, nothing sent |
| 4. Look again | `arch-tool atlassian confluence status` | the plan now |
| 5. Push | `arch-tool atlassian confluence push` | the plan carried out |

A line of the plan starts with a sign:

| Sign | The page |
|---|---|
| `=` | is the same |
| `+` | is created |
| `~` | is updated |
| `>` | is moved |
| `*` | gets another status |
| `!` | was edited in Confluence, and stays as it is until it is pulled |
| `<` | was pulled into its file |
| `?` | is in Confluence and no file names it; it stays |
| `^` | gets an image attached |

- A push creates, updates, and moves pages, and removes none.
- `status`, `pull`, and `push` take a `<file>`, and handle that page only.
- The issues of Jira go the same way with `arch-tool atlassian jira status` and `push`; an issue is not pulled.
- `arch-tool help <command>` says what a command does, with its options and an example.

## How a page is written

A page is a `.md` file, its `# ` line the title, and a folder is a page with children. [`example/`](example) is a
small tree of pages and issues of an invented team, with its settings, to read and to run:

```bash
arch-tool atlassian confluence render example/<page>.md
```

## Slideware

A deck is a `.md` file, played by Slidev in Docker. A slide is compact, so it takes a nugget of a record or a
page, a named part of it, and never a copy: the text and the drawing have one home.

1. Name the nugget where the text lives, between two comments:

   ```markdown
   <!-- nugget: the-decision -->
   We dig upwards, because the way out is up.
   <!-- /nugget -->
   ```

2. Find it and look at it:

   ```bash
   arch-tool nugget docs/adr/adr001-the-tool-and-its-stack.md                 # the nuggets of a file
   arch-tool nugget docs/adr/adr001-the-tool-and-its-stack.md#the-decision    # that nugget
   ```

3. In the deck, write a line where the nugget goes, with its address, `<file>#<nugget>`:

   ```markdown
   <!-- nugget: docs/adr/adr001-the-tool-and-its-stack.md#the-decision -->
   ```

4. Play the deck. The tool puts each nugget in place of its line, writes the deck it plays under `build/slides`,
   and leaves your deck as it is. A nugget that is not there stops the command, which names the file and the
   nugget.

   ```bash
   arch-tool slidev up <deck>
   ```

- After a change to the deck or to a record, `arch-tool slidev up <deck>` again shows it in the browser.
- `arch-tool slidev export` and `arch-tool slidev build` put the nuggets in place the same way.

## Build it yourself

```bash
make               # the targets
make check         # format, compile, unit tests, jar: what the pipeline runs
make install       # the command line from this checkout, under ~/.local; PREFIX=<folder> for another place
arch-tool help
```

## Release

- A merge to `main` is a release: the pipeline checks it and tags it `v<version>`, with the version Gradle
  reads from the last tag, the next patch, `make version`. The first one is `0.1.0`.
- The next minor or major is named once: run the workflow `cicd` on `main` with the input `version`, as
  `gh workflow run cicd -f version=0.2.0`, and the patches count on from there.

## Tech Stack

- Java 25 - the tool, and the runtime its download brings
- Gradle 9.7.1 (Groovy DSL) - wrapper committed
- Spotless 8.10.4 with google-java-format, AOSP style - the formatting of the Java sources
- JUnit Jupiter - the unit tests, at the version Gradle brings for it
- SnakeYAML 2.5 - reads `arch-tool.yaml`
- GNU make - the entry point for humans and the pipeline
- GitHub Actions, GitHub Releases, GitHub Packages - the pipeline, the downloads, and the tool as a dependency

## Licence

[MIT](LICENSE).

## Roadmap

The plan is in [`docs/releases`](docs/releases), a folder per release.

- [ ] [0.0.1](docs/releases/release-0.0.1/release-0.0.1.md), the pages of Confluence and the issues of Jira,
  mirrored from Markdown
- [ ] [0.1.0](docs/releases/release-0.1.0/release-0.1.0.md), the tool in the pipeline of a GitOps repository: the
  architecture decision records mirrored to Confluence with the status of the change, Draft, In review for a pull
  request, Decided for a push to `main`
