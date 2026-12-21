# Discovery, release 0.2.0

The maps of the features in [the catalog](release-0.2.0.md): the rules that are open. A rule that is built is a
line of [the archive of 0.1.2](../archived/release-0.1.2/release-0.1.2.md), with the decisions taken while it
was built.

A path under `docs/atlassian` is a file of `data-contracts-poc`.

## The decision records are mirrored from a pipeline, with the status of the change

**Goal:** a GitOps repository runs the tool in its pipeline: on a pull request the architecture decision records
of the change are mirrored to Confluence and show that they are in review, and a push to `main` shows them as
decided. themathmagician, 2026-12-12.

- A page carries a status, the one of Confluence at its top: what the row `| Status | <status> |` of its file
  says, and the default status of the settings where the file has no such row.
- The statuses the tool knows, with their colours: Draft, Ready for review, In review, In progress, Approved,
  Decided.
- A variable of the environment wins over `.archie`, so a pipeline needs no file of tokens.
- A command ends red when it does not do what it was asked, so a job fails with it.

**Story:** Archie Diagnome wants to change a decision record in a pull request, and sees her colleagues read it in
Confluence as in review before it is merged and as decided after, so that the page never says more than the
repository has agreed.

### Rule: The status of a page follows the change it comes from

- a push from a developer's machine, no status named: the page shows what its file says, Draft where it says
  nothing
- the pipeline of a pull request: the decision records of the pull request show In review
- the pipeline of a push to `main`: the decision records show Decided

### Rule: The author commits the status, and an approval is a commit by the one who approves

In [release 0.1.1](../archived/release-0.1.1/release-0.1.1.md): `archie adr review` and `decide`, who approved,
and the three make targets a pipeline calls. Open: an approval by a second person has not been played.

Parked for a later release, themathmagician, 2026-12-12: one person works on the repository, so `main` asks for
no approving review, and the approving team is no named team of GitHub. With a team: `main` requires one
approving review, and a `CODEOWNERS` file names who approves `docs/adr`.

### Rule: The tool runs in a pipeline without a file of tokens

- a job with the account and its tokens as variables of the environment, `archie confluence push`:
  the pages are mirrored, and the job's log holds no token
- a page a colleague edited in Confluence: the job ends red and names the page

**Questions**

1. Where the status of the change comes from. Answered, themathmagician, 2026-12-12: the pipeline calls the
   tool, `archie adr review` and `archie adr decide`. The row `| Status |` of the file is committed: by the
   author for In review, and by the pipeline in the name of the one who approves for Decided, themathmagician,
   2026-12-12.
2. A pull request writes the page that is live: its text is on the page before the merge, marked In review, as
   drawn; or a pull request writes a copy of the page, and the page that is live changes at the merge?
3. Which pages a run of the pipeline takes: the folder of the decision records, as drawn; or the files the
   change touched; or every page?
4. Two pull requests that change the same decision record: the last run of a pipeline wins, as drawn?
5. A pull request that is closed without a merge: the page goes back to what `main` says, by a run on the close,
   as drawn; or it stays?
6. How a pipeline gets the tool: the download of the release, as drawn; or an action of GitHub of its own?
7. The words of the statuses, Draft, In review, Decided. Answered, themathmagician, 2026-12-12: the tool's
   defaults, and `archie.yaml` names another word with `adr.draft`, `adr.in-review`, `adr.decided`.

## archie confluence, the round trip and the history of a page

**Goal:** themathmagician, 2026-12-17: "we shouldnt break what exists on a roundtrip". The pull that changes
what was edited and nothing else, `archie confluence log`, and `archie confluence diff <version>` are built.
What is open is the draft: themathmagician, 2026-12-18: "i just want to know that there is a draft, so we dont
overwrite in doubles".

- Confluence merges a page that is updated through its API into the draft a colleague has of it: "the provided
  body content is considered as the latest version", it "will be attempted to be merged into the draft version
  through a content reconciliation algorithm", and where the two diverged "the latest provided content may
  entirely override what was previously in the draft": `PUT /pages/{id}`,
  https://dac-static.atlassian.com/cloud/confluence/openapi-v2.v3.json, read 2026-12-18.
- `GET /pages/{id}` takes `get-draft`, "Retrieve the draft version of this page.", and
  `include-collaborators`, "Includes collaborators on the page."; a version names its `authorId`. No field says
  that a page has a draft, and what `get-draft` answers for a page without one is not in the specification:
  the same file, read 2026-12-18. Not played on a site.
- Two pages of a repository that takes the tool show blocks twice. On both, the first version with a block
  twice is a colleague's, the one right after a version a push wrote, a day later; the version of the push adds
  no block twice, and no later version does. Read there with `archie confluence log` and `diff <version>`,
  2026-12-18, as its session reports. Not checked: whether the colleague had a draft before the push.

**Story:** Archie pushes a page a colleague has open in the editor, and is told so before anything is written,
so that no block stands twice after the colleague publishes.

### Rule: A push says that a page has a draft, and writes it only forced

- `archie confluence status`: a page that has a draft has a line that says so
- `archie confluence push`: nothing is pushed, and the refusal names the page
- `archie confluence push --force`: the page is written

**Questions**

1. A draft: themathmagician, 2026-12-18: "archie should throw a warning if it detects it, refuse - only if
   by force, should print who has the draft as well". The same day it is parked for this release, and that
   there is a draft is what is needed.
2. How the tool knows of a draft, where the specification does not say: read on a site first, with a command
   that writes nothing, as drawn; or built on what `get-draft` is expected to answer?

## archie confluence, a pull keeps what the file holds

**Goal:** a page edited in its file and in Confluence since the last push is pulled as git merges: both edits
are in the file, and a conflict is marked where they meet. themathmagician, 2026-12-16.

- A pull keeps each block of the file that says what the page says, and takes the block of the page where the
  two differ: `Markdown.withTheBlocksOf`, `RoundTripTest`. The file is not compared with what the last push
  sent, so a block only the file changed, on a page edited elsewhere, is the page's, with no conflict mark and
  no line that says it.
- The property `comms-sync-version` of a page holds the version the last push wrote, `Plan.WRITTEN`, and
  `Pull.markdown(id, file, version)` reads a version of a page as Markdown.

**Story:** Archie wants to pull a colleague's edit into a file she changed herself, and sees both edits in the
file, so that a pull never costs her a line.

### Rule: A pull of a page edited in both places keeps both edits

- a page marked `U`, its file as the last push left it: the file is the page, as before
- a page marked `U`, its file changed in other lines than the page was: the file holds both edits, and its line
  of `pull` starts with `<`
- a page marked `U`, the same line changed in its file and in Confluence: the file holds both between git's
  conflict marks, and the command names the file and ends red
- `archie confluence push` of a file with a conflict mark: refused, and the refusal names the file

**Questions**

1. The same line edited in both places: git's conflict marks in the file, as drawn; or the pull stops, names
   the page, and the file stays as it is?
2. What a merge takes as what the two edits started from: the version of the page the last push wrote, read
   from Confluence; or the file as git holds it at the commit of the last push; or a copy the tool keeps of
   what it pushed? Not designed.

## archie confluence, a diff after a push is empty

**Goal:** `status` and `diff` say the same of a page: one that a push leaves as it is has no line in either.

- After `archie confluence push -- <file>`, `archie confluence status -- <file>` says the pages are as the
  files, and `archie confluence diff -- <file>` prints 85 to 201 lines for that page. Found on the first push of
  the pages of a repository that takes the tool, with the build of 2026-12-16.
- `diff` reads the page as a pull does, so a block of the file that says what the page says is the file's on
  both sides since 2026-12-18, `Pull.sideBySide`. No test plays a diff after a push, and it is not played on a
  site since.

**Story:** Archie wants to read `archie confluence diff` after a push and see nothing, so that a line it prints
is a change she made.

### Rule: A page that a push leaves as it is has no line in a diff

- a paragraph that wraps at another column in its file than in what a pull gives: no line
- a mention, `@Greta.Gnome` in the file: no line. Found: the name on the side of Confluence, and the account
  id on the side of the file
- a link whose address is a placeholder, `[the board](<URL of the board>)`: no line. Found: the link on the
  side of the file, and its text alone on the side of Confluence
- a page whose file changed: the lines that changed, and no other

**Questions**

1. The link with a placeholder for its address: is it the push that writes its text alone, or the diff that
   shows it so? Not checked.

## archie confluence and jira, the help says what a command takes

**Goal:** what `--help` says of a command is what the command takes.

- The help says `[--] [<file>...]`, `archie help confluence`, run 2026-12-18. A command takes one file, and two
  files are answered with its usage.
- The letters of a line of `status` are explained in the README, and in no help.
- `archie confluence diff --`, with no file after the two dashes, takes every page, and so does a push. A
  variable of a shell that is empty makes that line of `archie confluence push -- $file`.
- Found on the first push of the pages of a repository that takes the tool, 2026-12-16.

**Story:** Archie wants to read the help of a command and type what it says, so that a command does what she
read, and a push never sends more pages than she named.

### Rule: The help names the files a command takes as its usage does

- `archie --help`, `archie confluence --help`, and `archie jira --help`: `[--] [<file>]`
- `archie confluence status one.md two.md`: answered with the usage, as before

### Rule: The help says what the letters of a line of `status` mean

- `archie confluence --help`: a line per letter, `A`, `M`, `R`, `T`, `U`, `+`, `<`, and `?`, as the README has
  them
- `archie jira --help`: `A` and `M`

### Rule: Two dashes with no file after them name no page

- `archie confluence push --`: answered with the usage, and nothing is pushed
- `archie confluence push`: every page, as before

**Questions**

1. Two dashes with no file after them: answered with the usage, as drawn; or every page, as it is?
2. More than one file for a command: one, as drawn; or as many as are named, as the help says?

## archie confluence, two columns, the picture beside its text

**Goal:** a section of a page shows its picture in the right column, and in the left its text with the snippet
under it. themathmagician, 2026-12-16.

- The header takes one word, `confluence-columns: code-right`, and another word refuses the page. What the word
  does is in the README, Two columns.
- With `code-right` an image stands in the left column with the text, and the code is the right.
- A cell of a table takes one line, so a snippet of several lines does not stand in it: `<br>` in a cell is
  rendered as the text `&lt;br&gt;`. Run on a repository that takes the tool, 2026-12-16.

**Story:** Archie wants to show a drawing beside the text that explains it, with the snippet under that text, on
the page her colleagues read, so that they see the three at once, and she writes a heading, an image, a
paragraph, and a code block, top to bottom.

### Rule: A word of the header puts the pictures of a section right, and what else it holds left

- the line `confluence-columns: picture-right` in the header of a page, and a section with a heading, an image,
  a paragraph, and a code block: Confluence gets a layout, `ac:layout`, with the heading as wide as the page, and
  under it a section of two cells, the paragraph with the code block under it left, and the image right
- a section with an image and text, and no code block: the text left, the image right
- a section with two images, each with its paragraph, and one code block: the two paragraphs and the code
  block left, in the order they are written, and the two images right, one under the other
- the text after the last code block of a section is left, under the code
- a section without an image is as wide as the page
- a page with the line and no image is written as without the line, with no layout
- a page with `code-right` is written as before, and a page without the line too
- a word the header does not take refuses the page, and the refusal names the words there are
- a pull of a page in a layout gives the Markdown top to bottom, as it was written

**Questions**

1. The word the header takes: `picture-right`, as drawn; or another?
2. A section with two images, each with its paragraph: one row, the images under each other in the right cell,
   as drawn; or a row per image, its paragraph beside it?
3. A line break in a cell of a table, `<br>`, so a table of the file carries a text and a snippet under it:
   left out, since the word of the header gives the page, as drawn; or built beside it?
4. What does a site show for an image in a cell of a layout, beside a code block? Not checked: it is seen on
   the first push.

## archie confluence, more than one set of pages

**Goal:** a repository keeps its pages in more than one folder, each under a page of its own in Confluence.
The sets, and `--pages <name>`, are built. What is open is a title that two sets share.

- A set has titles of its own: a name in a text is a link to a page of its set, the README, Confluence. No test
  holds a title that stands in two sets.

**Questions**

1. A title that stands in two sets: two pages, and a name in a text links to the page of its own set, as
   built; or refused, as a title that stands twice in one set is?

## archie confluence and jira, the people are a cache the tool keeps

**Goal:** The people a page mentions are a cache the tool keeps, `.archie.cache.yaml`, starting with
`people:`, git ignored: nobody writes a file of people by hand, and the tool has one reader less.
themathmagician, 2026-12-17. The cache is built. What is open is a name it does not know, and what is left of
the file of people.

- A name the cache does not know stays as its text on the page, `Storage.mentions`, until a pull or a push
  learns it from a page that mentions the person.
- `GET /wiki/rest/api/search/user` finds a person by a name, read 2026-12-17. Not played: whether the token may
  search people.
- The setting `confluence.people` names a file of the same form to commit, and a `people.tsv` is refused with
  the form the file takes, `People.BEFORE`. The example names neither.
- `archie init` writes the line `.archie.cache.yaml` into `.gitignore` where `archie.yaml` has a section of the
  site on, `Init.java:256`. Where the section is on by a line of the person, no run writes it:
  `archie init confluence --global` returns before it, `Init.java:228`. Found on a repository that takes the
  tool, 2026-12-18: the cache was not git ignored.

### Rule: The cache is git ignored wherever a section of the site is on

- `archie init confluence --local`, and `--global`: the line `.archie.cache.yaml` in `.gitignore` of the folder
- `archie init`, the section on by a line of the person in `.archie`: the same

**Questions**

1. A name the cache does not know, on a push or as an `assignee:`: asked of Confluence and kept, as drawn; or
   left as text until a pull learns it, as built?
2. The setting `confluence.people` and the refusal of a `people.tsv`: kept, as built; or out of the tool, once
   no repository names either?

## archie

**Goal:** one command line for a solution architect, `archie`, in the repository `solution-architecture-tools`.
Its commands read as git's: an area, then what it does. The README lists them.

**Story:** Archie wants one command line to download, and sees it tell what it does and what it needs from her, so
that she mirrors her first page without reading its sources.

### Rule: Nothing of a company is in the tool

Decided 2026-12-12: absolutely nothing company specific goes with the tool.

- The tool's sources, its tests, its examples, its README, and its history hold no host, no id of a page, a
  server, or a macro, no key of a project, no name of a person, a client, or a system, and no page or issue of a
  company
- The repository starts on a history of its own: no commit of `data-contracts-poc` is carried over
- The carve out is reviewed for it once, by themathmagician, before the repository is public

### Rule: The settings are linted, and a command comes back red when one fails

`archie lint` is built. What is open:

- a command that reads the settings lints them first: with a finding it prints the findings, does nothing else,
  and ends red
- a set of pages whose folder is not there, and a set without its `root-page`: a finding each

### Rule: A section that needs something outside the tool is off until it is turned on

`archie init <section>`, `archie check`, and `archie brief` are built. What is open:

- `archie brief` played with `claude`, and `archie check` played with a site, with Docker, and with `claude`
- a section of the README for the briefs, beside the workflows it has

### Rule: The tool is a package, its version named once

- A release puts the tool on GitHub Packages under its version, so a build takes it as a dependency

### Rule: The README says how to set the tool up and how a page is written

The account, the file of settings, the workflow, and the conventions of a page and an issue are in the README.
What is open:

- Each scope of a token with the command that needs it

**Questions**

1. A plan in a public repository names `data-contracts-poc` and its files as the tool's first user, as drawn, or
   names no repository?
2. The tool on GitHub Packages: still wanted, now that a repository takes the tool by `archiew`, the jar of a
   release?

## archie confluence and jira, what the scripts do today

**Goal:** the cut: what `confluence-sync.sh` and `jira-sync.sh` of `data-contracts-poc` do today, behind the
tool's commands. The commands are built; that they do what the scripts do is open.

**Story:** Archie wants to run the tool where she ran the scripts, and sees her pages and her issues mirrored as
before, so that the cut changes what does the sync and nothing of what it does.

### Rule: The tool gives each page as the script of today does

- `archie confluence render <file>`, for every page of `docs/atlassian/confluence`: the storage
  format the tool gives is the one the script gives today, to the byte
- `archie confluence status`, on the tree as it stands: it names the same pages as the script's plan
- `archie jira render <file>`, for every issue of `docs/atlassian/jira`: the Jira wiki markup the
  script gives today, to the byte

### Rule: A page the script wrote is the same to the tool

- `archie confluence status`, on a tree the script synced last, no file changed: no page has a line
- `archie jira status`, the same way: no issue has a line
- a page the script wrote, edited in Confluence since: `U`

### Rule: The first run against a site is a dry run

themathmagician, 2026-12-12.

- The first run of the commands of `atlassian` against a site is from `data-contracts-poc`: `status`, which
  writes nothing, on its pages and its issues, beside its scripts. The merge follows that run.

### Rule: What the Confluence script does beside the sync is a command each

themathmagician, 2026-12-13: the baseline is what the scripts do, so the workflow of today goes on with the tool.
A command is refined after it.

- `archie confluence show <page id>`, any page of the site: its title, its parent's id, and its storage
  format
- `archie confluence markdown <page id>`: that page as Markdown, nothing changed
- `archie confluence attachments <page id>`: the attachments of the page, a line each, id, media type,
  version, title; with the title of one, the content of that one
- `archie confluence moved <page id> <file>`: the line the page gets at its top, the status CONTENT
  MOVED and a link to the page of the file, which holds its content now; nothing written

**Questions**

1. `moved` writes to a page no file names. The script shows the line and writes it with `--apply`: the tool
   writes it with `moved --apply`, as drawn, or with a word of its own?

## data-contracts-poc takes archie as a dependency

**Goal:** the sync is cut out of `data-contracts-poc`, and the repository pulls it in as a dependency that is a
command line.

**Story:** Archie wants to mirror her pages and her issues with a tool she takes as a dependency, at a version she
names, and sees the sync kept in one place, so that her repository holds her content and the settings of her site.

### Rule: The repository holds its content and its settings, and no code of the sync

- `docs/atlassian` after the cut: the pages, the issues, the company's people in the cache of the tool,
  `.archie.cache.yaml`, git ignored, and `archie.yaml`, with the host, the id of the root page, the id of the
  Jira server, the key of the draw.io macro, the default status, and the folder of the clients a page mirrors
- `confluence-sync.sh` and `jira-sync.sh` are out of the repository
- the account and its tokens move from `.env.private` to `.archie`; the guard of `data-contracts-poc` on
  `.env*` gets a line for `.archie`, themathmagician's to write

### Rule: The tool comes as a dependency, its version named once

Decided 2026-12-12: the dependency is `archiew`, the jar of a release.

- A fresh checkout, `make confluence-status` in `docs/atlassian`: `./archiew` takes the jar of the version
  `archiew.properties` names, checks its SHA-256, and runs it; nothing is installed by hand
- A newer version of the tool is a change of the two lines of `archiew.properties`

## archie confluence and jira, the push and pull workflow

**Goal:** the Atlassian sync has a push and pull workflow, as git has one: a push breaks when Confluence was not
pulled first, and the difference is shown as git shows it, with the same signs. It is built for Confluence; Jira
is open.

**Story:** Archie wants to keep her pages as Markdown in her repository and push them to Confluence with the
commands she knows from git, and sees the plan in signs before anything is written, so that she never writes over
what a colleague edited there.

### Rule: The workflow is one for Confluence and for Jira: pull first, then push

Decided 2026-12-12. `jira status` and `jira push` are built. What is open:

- `archie jira status`: the issues changed in Jira, to pull
- `archie jira pull`: each issue edited in Jira is written into its file as Markdown. The script
  reads no issue back, so the pull of Jira is new work
- `archie jira push`, with an issue edited in Jira since the last pull: refused, as a push of pages
  is, and `--force` writes over it
- `archie jira diff <file>`: what a push would change on that issue

A page edited in Confluence and in its file since the last pull is the map
`archie confluence, a pull keeps what the file holds`.

## archie slides

**Goal:** a talk is a deck of Markdown in the repository, and the tool presents it and exports it. What is open
is the image.

### Rule: The tool brings an image of Slidev

themathmagician, 2026-12-12: the tool pulls its own image, published with a release; the setting
`slidev.dockerfile` names a Dockerfile of the user's instead, and the tool builds and plays that one.

- `archie slidev up <deck>`, no `slidev.dockerfile` named: the image of the tool's release is pulled and plays
  the deck
- Today the command is refused without the setting, and says to name a Dockerfile

**Questions**

1. Slidev and its theme are externals of the image, each proposed with its security review before it enters.

## archie nugget, on a page of Confluence

**Goal:** a file that names a nugget is a page of Confluence too, and the page reads as it did before the nugget
was named. A page shows the text of a nugget and no marker, and a pull keeps the markers: built. What is open
is a nugget a page embeds.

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

**Goal:** a drawing has one source, written as text, and the picture is generated from it. `archie diagrams` is
built: PlantUML and Mermaid, drawn as an SVG by Kroki.

**Story:** Archie wants to draw in the format she likes, and sees the drawing in every format a page, a deck, or a
colleague needs, so that no drawing is kept by hand twice.

### Rule: Every source under the folder is generated

What is open:

- a source that cannot be drawn: the command names the file and the line, writes the others, and ends red
- `archie confluence push` refuses a page that names a drawing whose mark is not its source's, and
  `push --force` sends it

**Questions**

1. `architecture-discovery` moves into `solution-architecture-tools` and becomes `archie architecture`, or
   stays where it is, as drawn?
