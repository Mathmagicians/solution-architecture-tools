# Discovery, release 0.1.2

The maps of the features in [the catalog](release-0.1.2.md): the rules that are open. A rule that is built is a
line of [the archive](../archived/release-0.1.2/release-0.1.2.md), with the decisions taken while it was built.

A path under `docs/atlassian` is a file of `data-contracts-poc`.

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

### Rule: A section that needs something outside the tool is off until it is turned on

`archie init <section>`, `archie check`, and `archie brief` are built, a line each in the archive. What is
open:

- `archie brief` played with `claude`, and `archie check` played with a site, with Docker, and with `claude`
- a section of the README for the briefs, beside the workflows it has

### Rule: The tool is a package, its version named once

- A release puts the tool on GitHub Packages under its version, so a build takes it as a dependency

### Rule: The README says how to set the tool up and how a page is written

The account, the file of settings, and the workflow are in the README, and so are the conventions of a page and
an issue, under How a page is written: the tree, the header, and the text, each line with what GitHub shows and
what Confluence gets. What is open:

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
2. The tests of `status`, `push`, and `pull` need an Atlassian that answers: a stand-in over HTTP in the test,
   built on the JDK's `com.sun.net.httpserver`, no external, as drawn; or an external such as WireMock; or these
   three are proven on the site only, by hand?

## data-contracts-poc takes archie as a dependency

**Goal:** the sync is cut out of `data-contracts-poc`, and the repository pulls it in as a dependency that is a
command line.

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

A push of pages, as the rule has it:

- `archie confluence push`, with a page edited in Confluence since the last push: nothing is pushed, no other
  page either, and the refusal names the page and the two ways on, `pull` and `push --force`
- `archie confluence push --force`: the page is written over, also where its file is as the last push left it
- `archie confluence status --force`: answered with the usage, since only a push is forced
- `archie jira push --force`, and `archie adr list --all`: refused as a flag the tool does not know, since a
  flag is of its command, and another command does not take it
- `archie confluence status -- -ladder.md`: a file whose name starts with a dash is the file, after `--`

**Questions**

1. A page edited in Confluence and in its file since the last pull: the pull stops and names it, as drawn, or
   writes both into the file with git's conflict marks?

## archie slides

**Goal:** a talk is a deck of Markdown in the repository, and the tool presents it and exports it. What is open
is the image.

### Rule: The tool brings an image of Slidev

themathmagician, 2026-12-12: the tool pulls its own image, published with a release; the setting
`slidev.dockerfile` names a Dockerfile of the user's instead, and the tool builds and plays that one.

- `archie slidev up <deck>`, no `slidev.dockerfile` named: the image of the tool's release is pulled and plays
  the deck
- Today the command is refused without the setting, and says to name a Dockerfile

### Rule: What an area keeps is listed by `list`

themathmagician, 2026-12-14: the commands are consistent. `archie adr list` and `archie jira list` are there, and
the decks follow.

- `archie slidev list` prints the decks of the folder, a line each, its name and its title, by name, and asks
  Docker nothing
- The title of a deck is the `title` of its first lines, between the two `---`, or else its first `# ` line
- A folder without a deck says so, as `archie slidev up` does

**Questions**

1. Slidev and its theme are externals of the image, each proposed with its security review before it enters.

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
- a pull of a page whose text between the two lines was edited in Confluence: the two lines stay around the
  new text, and a line added before or after them stays outside
- a pull keeps every comment of the file, since a page never holds one: a comment within a line stays in the
  line the page still has, and stands on a line of its own after the text where that line was edited
- a comment of any kind, `<!-- a note -->`, on a line of its own, within a line, or over several lines: no
  text of the page, as a reader of the Markdown sees none
- a comment in a fence or in `code` is an example, and stays
- an issue of Jira the same: its description holds no comment

**Questions**

1. A line that embeds a nugget, `<!-- nugget: <file>#<nugget> -->`, in a page: the page gets the nugget in its
   place, as a deck does, as drawn; or a page embeds none?

## archie nugget, in every technology

**Goal:** a nugget lives where its text lives, whatever the file: a recipe of a Makefile, a method of a class,
a rule of a style sheet, a part of a diagram. The command says which files it works with.

**Story:** Archie wants to show the recipe of a make target on a slide, and marks it in the Makefile with the
comment a Makefile has, so that the slide and the Makefile never say two things.

### Rule: A nugget is marked with the comment of its file

themathmagician, 2026-12-14: in each of the technologies we make a nugget by using comment lines, and
`archie nugget` lists what technologies it works with.

- a Makefile with `# nugget: the-check` and `# /nugget` around a recipe, and `archie nugget
  Makefile#the-check`: the lines of the recipe, as they stand
- the same with `// nugget:` in a class, `/* nugget: */` in a style sheet, `' nugget:` in PlantUML,
  `%% nugget:` in Mermaid, `-- nugget:` in SQL, and `<!-- nugget: -->` in Markdown, HTML, SVG, and XML, as
  before
- a marker is read by its comment, in any file: a technology the tool does not list works where its comment
  is one of these
- a nugget that is not closed: the refusal names the line that closes it, in the comment it was opened with
- a deck takes a nugget of a Makefile as it takes one of a record, `<!-- nugget: Makefile#the-check -->`, and
  writes the fence around that line itself
- `archie nugget --help` lists the comments and their technologies, and says that `archie slidev` is what puts
  a nugget in place
- `archie man` prints the manual as a reader of the README sees it: without the comments that mark its
  nuggets, which Markdown hides, and with a marker that stands in a fence, where it is an example

**Questions**

1. A heading of Markdown, `# nugget: the-decision`, reads as a marker, since `#` is a comment elsewhere, as
   drawn. Or is the comment taken from the name of the file?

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

## archie adr, several folders of records

**Goal:** a repository keeps more than one set of decision records, and they never mix: the records of a team
beside the records of the guild it belongs to, each in its own folder, with its own numbers.

**Story:** Archie wants to keep the records of her burrow and the records of the guild in one repository, and
to say which set a command works on, so that a record she adds lands in her own set, and the guild's stay as
the guild decided them.

### Rule: The settings name the folders of the records, and a command works on the first, or on the one named

themathmagician, 2026-12-14: archie works with a list in place of one folder, a parameter names the one, and
without it the first of the list is taken.

- `adr.records` with two entries, `burrow: docs/adr` and `guild: docs/guild/adr`, and `archie adr add <title>`:
  the record is written into `docs/adr`, the first
- `archie adr add <title> --records guild`: the record is written into `docs/guild/adr`, with the number after
  the last one of that folder, whatever the numbers of the first
- `archie adr list`: the records of the first, a line each as today; `archie adr list --records guild`: the
  records of the guild
- `review`, `decide`, `update`, and `diff` with `--records guild` and a number: the record of that number in
  the guild's folder, and the one of the same number in the first stays as it is
- `--records gnomes`, a name the settings do not hold: the command is refused, and names the entries there are
- `adr.records: docs/adr`, one folder as it is written today: every command works as today, and `--records`
  with a name is refused, since the folder has none
- a new record of an entry is written from `adr-template.md.sample` of its own folder, else from the tool's
- `archie init adr` writes the template into the folder of each entry, and leaves one that is there
  (themathmagician, 2026-12-14: consistency)

### Rule: A set of records says its status in words of its own, in its entry

themathmagician, 2026-12-14: the words are per entry, since otherwise the words of a set have no home.

- an entry is a name and a folder, `guild: docs/guild/adr`, or a name with its `folder` and the words of its
  own, `draft`, `in-review`, and `decided`
- `guild` with `in-review: PROPOSED` and `decided: ACCEPTED`: `archie adr review 1 --records guild` writes
  PROPOSED, and `decide` ACCEPTED; `update` and `diff` read ACCEPTED as the decision
- a word an entry leaves out is the repository's, `adr.draft`, `adr.in-review`, `adr.decided`, and the tool's
  where the repository names none
- the first set of the same file, a name and a folder, keeps the words of the repository
- an entry with words and no `folder` is refused, by `adr.records.<name>.folder`

### Rule: A new record says the word for a draft, and the pipeline looks for that word

themathmagician, 2026-12-14: nobody thinks of the words unless they change ours, and one who does changes
them in one place for the command line.

- `adr.draft: Proposed`, and `archie adr add <title>`: the record says Proposed, whatever its template says,
  and `archie adr review` moves it
- a set with a `draft` of its own, and `archie adr add <title> --records guild`: the word of the set
- without the setting: Draft, as the template of the tool says
- `make adr-check ADR_DRAFT=Proposed`: red on a record of the pull request that says Proposed; without the
  variable it looks for Draft

**Answered**

- The make targets of the pipeline name the folder of the records once, by the variable `ADR_RECORDS`
  (themathmagician, 2026-12-14).

## archie adr decide, who approved

**Goal:** one command writes who approved a record, `archie adr decide`: the first name, a name beside it,
and the right name in place of a wrong one. `archie adr edit` is no command of the tool.

**Story:** Archie wants to put the right name where a wrong one stands in a decided record, with the command
that wrote the name, so that the record says who approved it and its changelog says what stood there before.

### Rule: A wrong name is fixed by `decide`, and the changelog says what stood there

themathmagician, 2026-12-14: a flag of `decide` fixes the approver, and `edit` goes: it reads illogical beside
`update`.

- a record decided by `@Digby.Spade`, and `archie adr decide 1 --fix-approver @Greta.Gnome`: the row
  `Approved by` says `@Greta.Gnome`, the status stays Decided, and the command prints the file
- its changelog gets `- <day>, <who ran it>: approved by @Greta.Gnome, in place of @Digby.Spade`, under the
  lines that are there
- `--fix-approver` twice: both names, in the order they are given
- the names the record has already: the record stays as it is, and a line says it is decided already
- a record that says Draft or In review: the command is refused, since no approval stands in it, and names
  `archie adr decide`
- no number, or `--approver` beside it: refused with the usage
- `archie adr edit 1 --approver @Greta.Gnome`: refused with the usage, as any word that is no subcommand

## archie confluence, the size of an image

**Goal:** a page says how large it shows an image, by a name, and one drawing serves a section and a thumbnail.

**Story:** Archie wants to show a drawing small in a table of terms and large under a heading, from the one
file, so that no copy of a drawing is kept for its size.

### Rule: An image names its size, and the settings say how wide the name is

themathmagician, 2026-12-14: the size is said in the Markdown of the page and the renderer writes it, with no
extra copy of an SVG; no values of a size all over the pages; no size that does not keep the ratio of the
picture.

- `![a booking](drawings/booking.svg "sm")`: Confluence gets the image with `ac:width="48"`, the width the
  setting `confluence.sizes` gives `sm`
- the tool brings `sm`, `md`, and `lg`, 48, 320, and 640; `archie.yaml` gives a name another width, or adds a
  name, and the others stay
- only the width is written, never a height: Confluence keeps the ratio of the picture
- an image without a title gets no width, as it is shown today
- a title that is no name of a size, a number among them, refuses the page, and the refusal names the sizes
  there are
- a width of the settings that is no whole number refuses the page, and names the setting
- the file is attached once, however many sizes a page shows it at
- an image named by its URL takes a size the same way
- a pull writes the name whose width is nearest to the one the image has in Confluence, the smaller of two
  that are as near: 47 is `sm`, and 400 is `md`. themathmagician, 2026-12-14: the pull takes the nearest name.
- an image of Confluence without a width, or with one that is no whole number, is pulled without a size
- `archie lint` leaves the names under `confluence.sizes` alone: they are the repository's own

### Rule: A page is named in double brackets by its whole title, or by its last part

- a page titled `Trench | Decision Log`, and a text with `[[Decision Log]]`: a link to the page, named
  `Decision Log`
- the same page, and `[[Trench | Decision Log]]`: the same link, named `Decision Log`, and no `Trench | `
  before it
- a title in brackets no page has stays text, without the brackets

### Questions

- What does a site show for an SVG with a width, in a cell of a table? Not checked: it is seen on the first
  push.

## archie confluence, two columns

**Goal:** a page of Confluence shows an explanation and its code side by side, and its Markdown reads as plain
Markdown, top to bottom, on GitHub and in an editor.

**Story:** Archie wants to show a drawing with its caption beside the code it explains, on the page her
colleagues read, so that they see both at once, and she writes nothing into the text for it.

### Rule: The header of a page asks for two columns, and the text says nothing of them

themathmagician, 2026-12-14: the Markdown reads natural and pretty, unaware of a render to Confluence; and
`o181 y` on the form.

- the line `confluence-columns: code-right` in the header of a page, and a section with a paragraph and a
  code block: Confluence gets a layout, `ac:layout`, with the heading as wide as the page, and under it a
  section of two equal cells, the paragraph left and the code right
- what stands before a code block is the left column: a paragraph, a list, a table, an image, as many as there
  are since the heading or the code block before
- code blocks that follow each other are the right column together; a fence that mirrors a file is code, with
  its panel
- what no code block follows is as wide as the page: a heading, a section without code, the text after the
  last code block, and a code block right under a heading
- a page with the line and no such pair is written as without the line, with no layout
- a page without the line is written as today
- another word than `code-right` refuses the page, and the refusal names the word there is
- a push writes the day into the first cell of the layout: the row of the table the page opens with, or else
  its first line
- a pull of a page in a layout gives the Markdown top to bottom, as it was written

### Questions

- What does a site show for a code block in a cell of a layout? Not documented: the page of the storage
  format names `<p>` and `<table>` as what a cell takes, and is written for Data Center. It is seen on the
  first push.

## archie diagrams

**Goal:** a drawing has one source, written as text, and the picture is generated from it. `archie diagrams` is
built: PlantUML and Mermaid, drawn as an SVG by Kroki.

**Story:** Archie wants to draw in the format she likes, and sees the drawing in every format a page, a deck, or a
colleague needs, so that no drawing is kept by hand twice.

### Rule: Every source under the folder is generated

- A drawing carries the mark of what drew it, on its last line: the SHA-256 of its source and the images of
  Kroki that drew it, under Archie's glasses, `[0]-[0]`.
- `archie diagrams generate` draws a source whose drawing does not carry its mark, and leaves the others: a
  second run with no source changed writes nothing and asks Kroki nothing.
- `archie diagrams generate` prints the drawings it drew on stdout, a line each, and nothing else: the line
  that says Kroki was started goes to stderr, so `archie diagrams generate | xargs ls -l` takes files only.
- `archie diagrams status` says what a `generate` changes, a line per drawing, `A` not drawn and `M` its source
  or Kroki changed, with nothing written and without Docker.
- `archie confluence push` refuses a page that names a drawing whose mark is not its source's, and
  `push --force` sends it.
- A drawing takes the style of the repository: `archie diagrams generate` writes the file the setting
  `diagrams.style` names, `docs/diagrams/diagrams.css`, into each SVG as its `<style>`, and the mark names the
  SHA-256 of that file, so a change of the style makes every drawing `M`. Without the file a drawing is as Kroki
  drew it.
- `archie init diagrams` writes the style the tool brings, to change as your own: paper under a drawing, so its
  lines show on a dark page. One that is there stays as it is.

What is open:

- a source that cannot be drawn: the command names the file and the line, writes the others, and ends red

**Questions**

1. A fence of Mermaid or PlantUML in a page: a push draws it and attaches the SVG, or a page names a drawing as
   an image only, as today? A page names a drawing as an image, 2026-12-14: a drawing is reused between a deck,
   a page of Confluence, and a file on GitHub.
2. `architecture-discovery` moves into `solution-architecture-tools` and becomes `archie architecture`, or
   stays where it is, as drawn?
