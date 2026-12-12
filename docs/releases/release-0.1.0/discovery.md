# Discovery, release 0.1.0

The maps of the features in [the catalog](release-0.1.0.md). The Atlassian sync of `data-contracts-poc` becomes
`archie`, a command line in this repository, `solution-architecture-tools`, public, open source, and
`data-contracts-poc` takes it as a dependency.

A path under `docs/atlassian`, `platform.gradle`, and `Dockerfile` are files of `data-contracts-poc`, named with
their line where a fact is read from one.

## archie

**Goal:** one command line for a solution architect, `archie`, in the repository `solution-architecture-tools`.
Its commands read as git's: an area, then what it does.

A solution architect swims between three waters, and the tool helps in each, themathmagician, 2026-12-12:
documenting with the developers on Confluence, presenting for management on slides, and updating the
architecture decision records. What it brings first is a git style workflow to Confluence and Jira.

```
archie help
archie init
archie atlassian confluence status
archie atlassian confluence diff <file>
archie atlassian confluence pull
archie atlassian confluence push
archie atlassian jira status
archie atlassian jira diff <file>
archie atlassian jira pull
archie atlassian jira push
archie diagrams generate
archie diagrams convert <file> --to <format>
```

`atlassian confluence pull` and `push`, `diagrams generate`, `init`, and a help are themathmagician's,
2026-12-12; the others are drafted after them.

The architect of every story is Archie Diagnome, the gnome of the logo: Archie wants, Archie sees. The invented
team of `example/` is the Trench team, whose IT project is in a trench, and Archie is busy digging it out,
themathmagician, 2026-12-12.

**Story:** Archie wants one command line to download, and sees it tell what it does and what it needs from her, so
that she mirrors her first page without reading its sources.

### Rule: The tool explains itself

- `archie`, `archie help`, and `archie --help`: the areas, `atlassian` and `diagrams`, a line each
- `archie help atlassian confluence push`: what a push does, its options, and an example
- a command the tool does not know: the help of the nearest area, and the command ends red

### Rule: The tool is written in Java, and its pipeline builds a command line a user executes

Decided 2026-12-12.

- A push to `main` of `solution-architecture-tools`: the pipeline builds, tests, and on a release tag puts the
  command line on the release on GitHub, a download per operating system, macOS, Linux, Windows
- A user downloads the one for their machine from the releases on GitHub, unpacks it, and runs `archie help`
- A user checks the repository out and builds it: `make install`, then `archie help`, the same command line
- `archie --version`: the version of the release, or of the commit it was built from

### Rule: archie init writes the file of settings

- `archie init`, in a repository without `archie.yaml`: the file is written at the root, every setting
  with a comment that says what it is and where its value is found, the values left to fill in; the command says
  what it wrote and what comes next, the tokens in `.archie`
- `archie init`, where `archie.yaml` is there: the command says so, writes nothing, and ends red
- `archie init` writes no token, and asks for none

### Rule: Nothing of a company is in the tool

Decided 2026-12-12: absolutely nothing company specific goes with the tool.

- The tool's sources, its tests, its examples, its README, and its history hold no host, no id of a page, a
  server, or a macro, no key of a project, no name of a person, a client, or a system, and no page or issue of a
  company
- The repository starts on a history of its own: no commit of `data-contracts-poc` is carried over
- The carve out is reviewed for it once, by themathmagician, before the repository is public

### Rule: The settings of a site are the repository's that uses the tool

- `archie.yaml`, at the root of the repository that uses the tool, committed: the host, the id of the root
  page, the id of the Jira server, the key of the draw.io macro, the default status, the folder of the pages, the
  folder of the issues, and the file of the people. It holds no account and no token
- `archie atlassian confluence status` without `archie.yaml`: the command names the file it looks for and
  each setting it needs, and ends red

### Rule: The settings are linted, and a command comes back red when one fails

Drafted 2026-12-12, from themathmagician's words: a settings linter, that comes back if something fails.

- `archie lint`, with `archie.yaml` as `archie init` wrote it and its values filled in: nothing is
  printed, and the command ends green
- a setting the tool does not know, a setting without the value a command needs, a folder or a file a setting
  names that is not there, a format of the drawings the tool does not support: a line per finding on standard
  error, `archie.yaml:<line>: <the setting>: <what fails>`, and the command ends red
- every finding is printed in one run, not the first only
- a command that reads the settings lints them first: with a finding it prints the findings, does nothing else,
  and ends red
- the lint reads no token and calls no site

### Rule: The account and its tokens are in .archie, a file that is never committed

- `.archie` holds the account and its API tokens, a name and a value per line, and nothing else. Today they are
  in `.env.private` of `docs/atlassian`, which make sources
- The tool looks for `.archie` in the project, beside `archie.yaml`, and in the home folder of the user,
  `~/.archie`, in Gradle's order, decided 2026-12-12: a token the home folder's file names is taken from there,
  any other from the project's
- A variable of the environment wins over both files, so a pipeline needs no file
- `.archie` of the project that git tracks, or that git does not ignore: the command says so, reads no token,
  and ends red
- `.archie` that others on the machine can read: the command says so, with the `chmod` that mends it, and ends
  red, as `ssh` does for a key
- No token: the command names `.archie`, the names it looks for, and the scopes the command needs, and ends red
- The tool prints no token: not in its help, not in an error, not with a flag for more output
- `example/` holds `.archie.sample`, the names without values

### Rule: The tool comes with an example a reader can run

- The folder `example/` of the tool: a small tree of pages and issues of an invented team, its file of settings
  with a placeholder host, and a `people.tsv` of mock people, invented names with invented account ids
- `archie atlassian confluence render example/<page>.md`: the page as Confluence storage format, nothing
  sent, with a mention of a mock person
- The tool's tests play on the example

### Rule: The README says how to set the tool up and how a page is written

- How to give the tool access: the account, an API token with its scopes, each scope with the command that needs
  it, and the names of the environment variables
- The file of settings, each setting with what it is and where its value is found in Confluence and in Jira
- The conventions of a page's Markdown, each with a snippet from `example/`: the title and the folders as the
  tree of pages, the header that names a page's id, the status row, an info panel, a mention and `people.tsv`,
  small text and a status label, a table with its first column as the header, the heading `Pages`, a link to
  another page, a link to Jira and a fence of JQL, a fence that mirrors a file, a drawing of draw.io, an image
- The conventions of an issue's Markdown, the same way
- The workflow: status, pull, edit, diff, push
- Today these conventions are the comment at the top of `docs/atlassian/confluence/confluence-sync.sh`, lines 15
  to 92, with the site's name in it

**Questions**

1. What a user downloads: a folder with the tool and a Java runtime cut for it with `jlink`, as the `Dockerfile`
   of `data-contracts-poc` cuts one, so the machine needs no Java, as drawn; or one jar with a launcher, which
   needs a Java on the machine; or a native binary of GraalVM, a new external?
2. `archie init` leaves the values to fill in, as drawn, or asks for each?
3. The licence of `solution-architecture-tools`?
4. The build: Java 25 and the Gradle wrapper behind make, as `data-contracts-poc` builds, as drawn, or another
   version, another build tool?
5. A plan in a public repository names `data-contracts-poc` and its files as the tool's first user, as drawn, or
   names no repository?

Answered 2026-12-12: the id of the Jira server and the key of the draw.io macro are settings, in `archie.yaml`.

Answered 2026-12-12: the company's `people.tsv` stays in `data-contracts-poc`, named by `archie.yaml`; the tool
has one of mock people.

## archie atlassian, what the scripts do today

**Goal:** the cut: what `confluence-sync.sh` and `jira-sync.sh` do today, behind the tool's commands.

- The sync is two scripts and a Makefile of `data-contracts-poc`, and nothing else of that repository calls them:
  `docs/atlassian/confluence/confluence-sync.sh`, `docs/atlassian/jira/jira-sync.sh`, `docs/atlassian/Makefile`.
  They call `bash`, `curl`, `jq`, `awk`, `sed`, `date`, and `sha256sum` or `shasum`, and keep no state on the
  machine. They mirror 38 pages, with 8 drawings and 2 images, and 116 issues.
- What `confluence-sync.sh` does, `confluence-sync.sh:5` to `:13`: the plan, `--apply`, `--render`, `--show`,
  `--markdown`, `--pull`, `--moved`; and `--force` with `--apply`, `:18`, and `--attachments`, `:549`.
- The plan is a line per page with a sign, `confluence-sync.sh:848`: `=` same, `+` create, `~` update, `>` move,
  `*` status, `!` edited in Confluence, `<` pulled, `?` a page no file names, and `^` an image a page that is
  written gets attached.
- A run keeps its state in Confluence, two properties of each page, `confluence-sync.sh:104`:
  `comms-sync-hash`, the hash of what it wrote, and `comms-sync-version`, the version it wrote. A page is the same
  when its property holds the hash of the file's storage format, the day left empty, and of its images, `:979`
  to `:986` and `:1059`; a page in another version than the one written was edited in Confluence, `:1043`.
- A run writes a page with the version message `mirrored from docs/atlassian/confluence`, and reads that message
  back for a page that has no `comms-sync-version`, `confluence-sync.sh:1040` and `:1074`.
- `--render` gives the storage format before the day is written into it, `confluence-sync.sh:534`: a page
  renders the same on every day.
- `--pull` adds a person a page mentions and `people.tsv` does not name to `people.tsv`,
  `confluence-sync.sh:701`.
- The statuses of a page and their colours are in the script, `confluence-sync.sh:897` to `:903`.
- What `jira-sync.sh` does, `jira-sync.sh:4` to `:20`: the plan, `--apply`, `--render`, `--show`, `--list`,
  `--types`, `--retype`, `--status`, `--append`, `--replace`. It creates and updates issues, and reads none back
  into a file.
- An issue is sent as Jira wiki markup, `jira-sync.sh:54`, and its plan has three signs, `=`, `+`, `~`, `:345`.
  Its state is a property of the issue, `sync-hash`, `:50`: the hash of the summary, the type, the labels, the
  priority, the parent's key, the description, and the assignee, `:383`.
- The key of the Jira project is `JIRA_PROJECT` of the environment, `jira-sync.sh:322`, and the assignee of an
  issue is a name of `confluence/people.tsv`, `:364`.
- The account and its tokens are `CONFLUENCE_USER`, `CONFLUENCE_API_TOKEN`, `JIRA_USER`, and `JIRA_API_TOKEN` of
  the environment, `confluence-sync.sh:557` and `jira-sync.sh:139`; `CONFLUENCE_CLOUD_ID` and `JIRA_CLOUD_ID`
  name the cloud id, which the host is asked for without them, `confluence-sync.sh:670`.
- The scripts have no test.

**Story:** Archie wants to run the tool where she ran the scripts, and sees her pages and her issues mirrored as
before, so that the cut changes what does the sync and nothing of what it does.

### Rule: The tool gives each page as the script of today does

- `archie atlassian confluence render <file>`, for every page of `docs/atlassian/confluence`: the storage
  format the tool gives is the one the script gives today, to the byte
- `archie atlassian confluence status`, on the tree as it stands: it names the same pages as the script's plan
- `archie atlassian jira render <file>`, for every issue of `docs/atlassian/jira`: the Jira wiki markup the
  script gives today, to the byte

### Rule: A page the script wrote is the same to the tool

- `archie atlassian confluence status`, on a tree the script synced last, no file changed: every page is `=`
- `archie atlassian jira status`, the same way: every issue is `=`
- a page the script wrote, edited in Confluence since: `!`, as the script says it

### Rule: A status prints the plan and writes nothing

- `archie atlassian confluence status`: a line per page with its sign, `=`, `+`, `~`, `>`, `*`, `!`, `?`,
  `^`, as a run of the script without `--apply` prints it; no page is written
- `archie atlassian confluence status <file>`: the line of that page only
- `archie atlassian jira status`: a line per issue, `=`, `+`, `~`

### Rule: A push carries out the plan

- `archie atlassian confluence push`: each page of the plan is created, updated, moved, or retitled, its
  images and drawings attached, its status set, as a run of the script with `--apply`; a page that is created
  gets `confluence-id` in the header of its file
- a second push with no file changed: every page is `=`, and no page is written
- a page edited in Confluence, `!`: it stays as it is, and the others are written
- `archie atlassian confluence push --force`: the file is written over the edited page, as today

### Rule: A page carries its pictures

Handed over from `data-contracts-poc`, 2026-12-12, where the script got it that day,
`confluence-sync.sh:131`. There the render is played, and the upload, the hash, and the pull are not: the tool's
tests are the first to play them.

- a page that names a picture, `![the trench](trench.png)`, rendered: the page shows the picture as an attachment
  of the page
- a push of that page: the picture is attached to the page, `^`, and shown there
- a second push with no picture changed: the page is `=`, and no picture is put again
- a picture that changes, pushed: the picture is attached again, and the page is `~`
- a pull of that page: the line of the picture stays in the file, as it was written
- a token without `write:attachment:confluence` or `read:content-details:confluence`: the command names the
  scope, and ends red

### Rule: A pull writes a page edited in Confluence into its file

- `archie atlassian confluence pull`, with a page in another version than the one last written: `<`, the page
  is in its file as Markdown under the header the file had, and the next `status` says `~` or `=` for it
- a pull of a page that mentions a person `people.tsv` does not name: the person gets a line in `people.tsv`

### Rule: A push of Jira creates and updates the issues

- `archie atlassian jira push`: an issue no file names yet is created, with its parent the issue of its
  folder, and its file gets `jira-key` in its header; an issue whose file changed is updated; no issue is read
  back

**Questions**

1. The commands of the cut: `render`, `status`, `push`, with `--force`, and `pull` of Confluence, and `render`,
   `status`, and `push` of Jira, with the signs of the script, and the workflow brings git's letters, the
   refusal, and `diff`, as drawn; or the cut speaks git's letters from its first release?
2. What the scripts do beside the sync, `--moved`, `--markdown <page id>`, `--show`, `--attachments`, and for Jira
   `--retype`, `--status`, `--append`, `--replace`, `--list`, `--types`: each a command of the tool, as drawn, or
   left behind?
3. The names of the state in Atlassian, `comms-sync-hash`, `comms-sync-version`, and `sync-hash`: the tool keeps
   them, so a page the script wrote is the same to the tool, as drawn; or the tool has names of its own, and the
   first push after the cut writes every page once?
4. The version message of a page, `mirrored from docs/atlassian/confluence` today: a setting of
   `archie.yaml`, as drawn, or a text of the tool?
5. The key of the Jira project, `JIRA_PROJECT` today: a setting of `archie.yaml` that a variable of the
   environment overrides, as drawn, or of the environment only?
6. The statuses of a page and their colours: in the tool, as they are in the script, as drawn, or a setting?
7. The names of the account and the tokens stay `CONFLUENCE_USER`, `CONFLUENCE_API_TOKEN`, `JIRA_USER`, and
   `JIRA_API_TOKEN`, as drawn, or get names of the tool?
8. The tests of `status`, `push`, and `pull` need an Atlassian that answers: a stand-in over HTTP in the test,
   built on the JDK's `com.sun.net.httpserver`, no external, as drawn; or an external such as WireMock; or these
   three are proven on the site only, by hand?

## data-contracts-poc takes archie as a dependency

**Goal:** the sync is cut out of `data-contracts-poc`, and the repository pulls it in as a dependency that is a
command line.

- The scripts hold the site: its host, the id of the root page, the id of the Jira server, the key of the draw.io
  macro, the default status, `confluence-sync.sh:95` to `:105` and `jira-sync.sh:48`.
- `docs/atlassian/confluence/people.tsv`, beside the script, names colleagues with their account ids; both
  scripts read it.
- The Confluence script reads the clients of the seed, `data-contracts/clients`, `confluence-sync.sh:109`, for a
  file a page mirrors.
- The repository takes a tool as a dependency already, `architecture-discovery`: Gradle resolves it from GitHub
  Packages, its version named once, and make runs it, `platform.gradle:150`.

**Story:** Archie wants to mirror her pages and her issues with a tool she takes as a dependency, at a version she
names, and sees the sync kept in one place, so that her repository holds her content and the settings of her site.

### Rule: The repository holds its content and its settings, and no code of the sync

- `docs/atlassian` after the cut: the pages, the issues, the company's `people.tsv`, and `archie.yaml`, with
  the host, the id of the root page, the id of the Jira server, the key of the draw.io macro, the default status,
  and the folder of the clients a page mirrors
- `confluence-sync.sh` and `jira-sync.sh` are out of the repository
- the account and its tokens move from `.env.private` to `.archie`; the guard of `data-contracts-poc` on
  `.env*` gets a line for `.archie`, themathmagician's to write

### Rule: The tool comes as a dependency, its version named once

- A fresh checkout, `make confluence-status` in `docs/atlassian`: `archie` is resolved from the GitHub Packages
  of `solution-architecture-tools` at the version the build names, and make runs it; nothing is installed by hand
- A newer version of the tool is one changed line

**Questions**

1. `data-contracts-poc` takes the tool as the jar from GitHub Packages, which Gradle resolves, as drawn, or as the
   download of the release?

## archie atlassian, the push and pull workflow

**Goal:** the Atlassian sync has a push and pull workflow, as git has one: a push breaks when Confluence was not
pulled first, and the difference is shown as git shows it, with the same signs.

- What the sync does today is the list under
  [archie atlassian, what the scripts do today](#archie-atlassian-what-the-scripts-do-today).

**Story:** Archie wants to keep her pages as Markdown in her repository and push them to Confluence with the
commands she knows from git, and sees the plan in signs before anything is written, so that she never writes over
what a colleague edited there.

### Rule: A push is refused when Confluence holds a change that was not pulled

- `archie atlassian confluence push`, with a page a colleague edited in Confluence since the last pull: the
  command names the page as rejected, says to pull first, writes nothing, and ends red
- `archie atlassian confluence pull`, then `push`: the push is carried out

### Rule: A pull reads everything the file controls

Decided 2026-12-12.

- `archie atlassian confluence pull`: each page edited in Confluence is written into its file as Markdown, and
  the command lists the files it wrote; the change is the diff of the file in git
- What a push writes from a file, a pull reads back into it, for a page and for an issue; what the file does not
  hold stays Atlassian's

### Rule: The status and the diff read as git's

- `archie atlassian confluence status`: a line per page that differs, with git's letters: `A` a page to create,
  `M` a page to update, `R` a page to move or retitle, `??` a page in Confluence no file names; and the pages
  changed in Confluence, to pull
- `archie atlassian confluence diff <file>`: what a push would change on that page, as a unified diff, `-` for
  a line that goes, `+` for a line that comes

### Rule: The workflow is one for Confluence and for Jira: pull first, then push

Decided 2026-12-12.

- `archie atlassian jira status`: `A` an issue to create, `M` an issue to update, and the issues changed in
  Jira, to pull
- `archie atlassian jira pull`: each issue edited in Jira is written into its file as Markdown. Today's script
  reads no issue back, so the pull of Jira is new work
- `archie atlassian jira push`, with an issue edited in Jira since the last pull: refused, as a push of pages
  is
- `archie atlassian jira diff <file>`: what a push would change on that issue

### Rule: Only --force writes over a change that was not pulled

Decided 2026-12-12.

- `archie atlassian confluence push --force`, and the same for `jira`: the file is written over the page or
  the issue edited there, and the command names each one it wrote over
- no setting and no variable of the environment stands in for `--force`

**Questions**

1. One page is rejected: the whole push is refused, as git refuses a push, as drawn, or the other pages are pushed
   and the command ends red?
2. A page edited in Confluence and in its file since the last pull: the pull stops and names it, as drawn, or
   writes both into the file with git's conflict marks?
3. A page whose file is gone: a push removes nothing, as today, as drawn, or removes it, `D`?

## What themathmagician decided, 2026-12-12

- The tool is `archie`: the command, `archie.yaml`, `.archie`, and the download.
- The issues of Jira go the same way as the pages: `status`, `pull`, `push`. An issue edited in Jira stays as it
  is until it is pulled, or `push --force` writes over it.
- The first run of the commands of `atlassian` against a site is a dry run from `data-contracts-poc`: `status`,
  which writes nothing, on its pages and its issues, beside its scripts. The merge follows that run.
- A user is told which scopes a token needs: in `example/.archie.sample`, in the help of `archie atlassian`, and
  in the refusal when the site answers that a token may not do what was asked.

- The download is standalone: it brings the Java it runs on, cut by `jlink` to the modules the tool uses, and
  never a full distribution of Java. A machine that builds the tool is set up as the README's requirements say.

## archie slides

**Goal:** a talk is a deck of Markdown in the repository, and the tool presents it and exports it. Drafted
2026-12-12, from the Slidev setup of `data-contracts-poc`.

- Today a deck is `slides/<deck>.md`, played by Slidev in a container: the image of `slides/Dockerfile`, the
  service `slides` of `compose.slides.yaml`, and three targets of `slides/Makefile`, `present`, `export`, and
  `build`. Docker is all the machine needs.
- `present` plays a deck with live reload and presenter notes, each deck on a port of its own, `slides/Makefile:28`.
- `export` writes a deck as a PDF and as a PowerPoint whose text is editable, `slides/Makefile:37`.
- `build` writes every deck as a static site with a page that lists them, `slides/Makefile:47`.
- Slidev draws a fence of Mermaid by itself, and shows a picture of its folder `public`.

**Story:** Archie wants to write a talk as Markdown beside her pages, and sees it presented or handed over as a
PowerPoint with one command, so that management and the developers read the same architecture.

### Rule: A deck is presented, exported, and built by the tool

- `archie slidev up <deck>`: the deck in the browser, with live reload and presenter notes
- the port: the setting `slidev.port`, else 3333, for the first deck by name, and the next port for the next
  deck; a value that is no port is refused with the name of the setting, themathmagician, 2026-12-12
- `archie slidev check`: a line per deck that is up, with its address, or one line that none is; never red
- `archie slidev down`: the decks that are up are stopped
- What runs in Docker has `up`, `check`, and `down`, always, themathmagician, 2026-12-12
- `archie slidev export`: every deck as `<deck>.pdf` and `<deck>.pptx` in the folder the setting
  `slidev.exports` names, else `docs/generated/slides`
- The decks are documentation: a deck is a `.md` file of `docs/slides`, or of the folder the setting
  `slidev.decks` names, themathmagician, 2026-12-12. Ours are there, with their Dockerfile
- What is generated to keep lands under `docs/generated`, a folder per kind, and is committed, as in
  `data-contracts-poc`, themathmagician, 2026-12-12. What is generated on the way, the deck with its nuggets in
  place and the site, stays under `build`
- The command is `slidev` and its subcommands `up`, `check`, `down`, `export`, and `build`, themathmagician,
  2026-12-12
- without Docker on the machine: the command says so, and ends red

### Rule: A deck is built as a site that plays under a path

Asked for 2026-12-12 by `data-contract-hub`, which publishes its documentation and its deck on GitHub Pages, at
`https://<owner>.github.io/<repository>/<deck>/`. Decided, themathmagician, 2026-12-12: the static site is a
command, another part of the architect's job.

- `archie slidev build --base /<repository>/`: every deck as a static site in `<site>/<deck>/`, its assets and
  its links under `<base><deck>/`
- `archie slidev build <deck> --base /<repository>/`: that deck only; the folder of another deck stays as it is
- no `--base` named: the setting `slidev.base`, else `/`, the root of a host
- the folder `<site>`: the setting `slidev.site`, else `build/slides`; what else is in it stays, so a workflow
  hands the folder to Pages beside other content of the same site

**Questions**

1. Where the image of Slidev comes from. Answered 2026-12-12, themathmagician: the tool pulls its own image,
   published with a release; the setting `slidev.dockerfile` names a Dockerfile of the user's instead, and the
   tool builds and plays that one. The help of `archie slidev` says that Docker is needed.
2. The settings: the folder of the decks and the folder of the exports, in `archie.yaml`, as drawn?
3. Slidev and its theme are externals of the image, each proposed with its security review before it enters.
5. The static site of the decks. Answered, themathmagician, 2026-12-12: `archie slidev build`. The site
   only: no PDF and no PowerPoint is put beside it, a reader takes a deck from the repository, themathmagician,
   2026-12-12. Open: the release it lands in?
4. The architecture decision records: they are pages today, mirrored with the others, as drawn; or the tool
   helps with them by a command of their own, a new record from a template, its number the next?

## archie nugget, on a page of Confluence

**Goal:** a file that names a nugget is a page of Confluence too, and the page reads as it did before the nugget
was named. The scripts of today know no nugget, so this is new to the page they give.

**Story:** Archie wants to name a nugget in a record that is also a page of Confluence, and sees the page as her
colleagues read it, the text there and no marker, so that a slide and a page share one text and neither shows
how.

### Rule: A page shows the text of a nugget, and no marker

themathmagician, 2026-12-12: the pages of Confluence look as they should.

- a file with `<!-- nugget: the-decision -->` and `<!-- /nugget -->` around a paragraph, rendered: the page has
  the paragraph, and neither line
- the same file without the two lines, rendered: the same page, so naming a nugget changes no page and its
  checksum stays
- a pull of that page: the two lines stay in the file, where they were

**Questions**

1. A line that embeds a nugget, `<!-- nugget: <file>#<nugget> -->`, in a page: the page gets the nugget in its
   place, as a deck does, as drawn; or a page embeds none?

## archie adr export

**Goal:** what the tool generates is exportable: a decision record comes as a PDF, as a deck does, to send to a
board that reads no repository.

**Story:** Archie wants a decision record as a PDF, so that a steering committee reads the decision, its impact
at a glance, and its drawing, as the repository has them.

### Rule: A record is exported as a PDF, into the folder of what is generated

themathmagician, 2026-12-12: everything archie generates is exportable, and the records come as a PDF.

- `archie adr export 1`: the record is `docs/generated/adr/adr001-<title>.pdf`, and the command prints the file
- `archie adr export`: every record, a PDF each
- the PDF has the title, the table of the status, the impact at a glance, the text, and a drawing as a picture
- a nugget's two lines: the PDF has the text, and neither line
- a record that changes, exported again: the PDF is written again, and the record stays as it is
- no Docker on the machine: the command is refused, and says what it needs
- a number no record has: the command is refused, and names the records there are

**Questions**

1. What prints the PDF. The tool writes the record as a deck, a slide per `## ` heading, and Slidev in Docker
   exports it, with the image and the Chromium a deck is exported with, as drawn: nothing new enters, a drawing
   is drawn, and a long section is cut at the edge of its slide. Or the record is a page of HTML that Chromium
   prints: it reads as a document, and it needs a converter from Markdown to HTML, an external or one of our own.
2. The other things the tool gives, a page as Confluence gets it, an issue, a nugget: are they exported as a PDF
   too, or are the records and the decks all?

## archie diagrams

**Goal:** a drawing has one source, in the format its author draws in, and every other format is generated from
it into a folder `generated`.

- The source formats: Mermaid, draw.io, Excalidraw, PlantUML.
- Today a page of Confluence names a draw.io file beside it, with the Mermaid text of the drawing in a fence,
  `confluence-sync.sh:47`; the two are kept in line by hand.
- The drawings of the architecture of `data-contracts-poc` come from the code, by `architecture-discovery`,
  PlantUML inside, into its `docs/generated/architecture`.

- What converts a drawing today, looked up 2026-12-12, none of it played:
  - draw.io Desktop, jgraph, Apache-2.0, has a command line that takes a Mermaid file: `drawio -x -f xml -o
    flow.drawio flow.mmd` gives the drawing as native shapes of draw.io, every diagram type of Mermaid, and
    `-f svg` gives a `.drawio` as a picture. It is an application on the machine, and 31.5.2 is the first version
    with the fixes of CVE-2026-114606 and CVE-2026-119333.
  - draw.io in Confluence takes Mermaid in its editor, by hand: Insert, then Mermaid.
  - Kroki, yuzutech, one HTTP service for Mermaid, PlantUML, and more than 25 other libraries, gives a picture,
    SVG or PNG, and converts no drawing into another language.
  - The tool writes no converter and no renderer of its own: it calls the one the settings name.

**Story:** Archie wants to draw in the format she likes, and sees the drawing in every format a page, a deck, or a
colleague needs, so that no drawing is kept by hand twice.

### Rule: The folder of the drawings and the formats are settings

Drafted 2026-12-12, from themathmagician's words: anything in the folder structure is generated from its
original into `generated`, in all the diagram languages the user configures in the yaml.

- `archie.yaml`, under `diagrams`: the folder of the drawings, and the formats to generate, each one of the
  formats the tool supports
- `archie diagrams generate`, with the formats `drawio` and `svg`: a source gets `generated/<name>.drawio`
  and `generated/<name>.svg`, and no other file
- a format the tool does not support, named in `archie.yaml`: the lint of the settings names it, and the
  command ends red before it writes a file

### Rule: Every source under the folder is generated into the folder generated beside it

- `archie diagrams generate`, with `flow.mmd` in the folder of the drawings and `deploy.puml` two folders
  below it: `generated/flow.<format>` beside the first and `generated/deploy.<format>` beside the second, a file
  per format of the settings
- a file in a folder `generated` is never read as a source
- a second run with no source changed: nothing is written
- a source the tool cannot read: the command names the file and the line, writes the others, and ends red

### Rule: A drawing is converted from one source format to another

- `archie diagrams convert flow.mmd --to drawio`: `flow.drawio`, with the same boxes, arrows, and labels

**Questions**

1. Which formats are generated: SVG and PNG, and each of the other three source formats too? Answered
   2026-12-12: the formats the user names in `archie.yaml`, of those the tool supports.
2. Which conversions come first? Each pair is its own work, and a layout drawn by hand has no place in Mermaid or
   PlantUML: as drawn, Mermaid to draw.io first, the pair the pages use today.
3. `architecture-discovery` moves into `solution-architecture-tools` and becomes `archie architecture`, or
   stays where it is, as drawn?
4. The renderers the tool brings, PlantUML's, Mermaid's, draw.io's: each is an external, proposed with its
   security review before it enters.
5. A generated file in a source format, `generated/flow.drawio` from `flow.mmd`: it is laid out by the tool, since
   Mermaid and PlantUML hold no layout. A drawing somebody then moves by hand in the generated file is written
   over by the next run, as drawn, or the run refuses to write over a generated file that was edited?
6. Mermaid is drawn by a JavaScript library and draw.io by its own application; of the four, PlantUML alone is
   Java. A picture, SVG or PNG, of a Mermaid or a draw.io source needs a renderer the tool brings or the machine
   has: which pictures come first, and from which sources?
