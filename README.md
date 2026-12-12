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
archie help
archie init
archie adr init
archie adr list
archie adr add <title>
archie adr edit <number>
archie adr review
archie adr decide
archie nugget <file>[#<nugget>]
archie slidev up <deck>
archie slidev check
archie slidev down
archie slidev export
archie slidev build
archie atlassian confluence status
archie atlassian confluence pull
archie atlassian confluence render <file>
archie atlassian confluence push
archie atlassian jira status
archie atlassian jira render <file>
archie atlassian jira push
```

## Install

Download `archie` for your machine, macOS, Linux, or Windows, from
[github.com/Mathmagicians/solution-architecture-tools/releases](https://github.com/Mathmagicians/solution-architecture-tools/releases),
and unpack it. It needs no Java on your machine: the download brings the three modules of Java the tool runs
on, `java.base`, `java.logging`, and `java.net.http`, and nothing else of it.

```bash
archie help
archie --version
```

## Requirements

| For | You need |
|---|---|
| The tool | to download it from [the releases](https://github.com/Mathmagicians/solution-architecture-tools/releases); its dependencies are baked in, the Java it runs on too |
| `archie atlassian` | a site of Atlassian Cloud, and an account with an API token for Confluence and one for Jira |
| `archie adr edit` | an editor, named by `VISUAL` or `EDITOR` |
| `archie slidev` | Docker, and a Dockerfile for Slidev, named by the setting `slidev.dockerfile`; [`slides/Dockerfile`](slides/Dockerfile) is ours |
| Building it yourself | Java 25, GNU make, and git |

## Set up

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

## Use

Colleagues edit the pages in Confluence too. Their edits come into your files first, so a push never writes over
them.

| Step | Command | Gives |
|---|---|---|
| 1. Look | `archie atlassian confluence status` | the plan, a line per page, nothing written |
| 2. Pull | `archie atlassian confluence pull` | each page edited in Confluence, in its file as Markdown: the change is the diff of the file in git |
| 3. Edit | the `.md` files | `archie atlassian confluence render <file>` shows a page as Confluence gets it, nothing sent |
| 4. Look again | `archie atlassian confluence status` | the plan now |
| 5. Push | `archie atlassian confluence push` | the plan carried out |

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
- The issues of Jira go the same way with `archie atlassian jira status` and `push`; an issue is not pulled.
- `archie help <command>` says what a command does, with its options and an example.

## Decide together

A decision is a record in `docs/adr`, and it is decided the way code is merged: in a pull request. Its status
is in the file, so everyone reads it from the repository.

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

## How a page is written

A page is a `.md` file, its `# ` line the title, and a folder is a page with children. [`example/`](example) is a
small tree of pages and issues of an invented team, with its settings, to read and to run:

```bash
archie atlassian confluence render example/<page>.md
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
- `archie slidev export` and `archie slidev build` put the nuggets in place the same way.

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
- GNU make - the entry point for humans and the pipeline
- GitHub Actions, GitHub Releases, GitHub Packages - the pipeline, the downloads, and the tool as a dependency

## Licence

[MIT](LICENSE).

## Roadmap

The plan is in [`docs/releases`](docs/releases), a folder per release.

- [ ] [0.1.0](docs/releases/release-0.1.0/release-0.1.0.md), the pages of Confluence and the issues of Jira,
  mirrored from Markdown
- [ ] [0.2.0](docs/releases/release-0.2.0/release-0.2.0.md), the tool in the pipeline of a GitOps repository: the
  architecture decision records mirrored to Confluence with the status of the change, Draft, In review for a pull
  request, Decided for a push to `main`
