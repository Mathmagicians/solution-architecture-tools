# Discovery, release 0.2.0

The maps of the features in [the catalog](release-0.2.0.md).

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

## archie confluence, two columns, the picture beside its text

**Goal:** a section of a page shows its picture in the right column, and in the left its text with the snippet
under it. themathmagician, 2026-12-16.

- The header takes one word, `confluence-columns: code-right`, and another word refuses the page:
  `Storage.java:43`, `Storage.java:190`. What the word does is the map `archie confluence, two columns` of 0.1.2.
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

## archie confluence, a diff after a push is empty

**Goal:** `status` and `diff` say the same of a page: one that a push leaves as it is has no line in either.

- After `archie confluence push -- <file>`, `archie confluence status -- <file>` says the pages are as the
  files, and `archie confluence diff -- <file>` prints 85 to 201 lines for that page. Found on the first push of
  the pages of a repository that takes the tool, with the build of 2026-12-16. Not played here: it needs a site.
- `diff` writes the two sides of a page and shows them as git shows a difference: `Plan.java:150`.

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

- The help says `[--] [<file>...]`: `Archie.java:115`, `Confluence.java:21`, `Jira.java:20`. A command takes
  one file: its usage says `[--] [<file>]`, `Confluence.java:45`, `Jira.java:60`, and two files are answered
  with it.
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

- `archie confluence --help`: a line per letter, `A`, `M`, `R`, `T`, `U`, `+`, and `<`, as the README has them
- `archie jira --help`: `A` and `M`

### Rule: Two dashes with no file after them name no page

- `archie confluence push --`: answered with the usage, and nothing is pushed
- `archie confluence push`: every page, as before

**Questions**

1. Two dashes with no file after them: answered with the usage, as drawn; or every page, as it is?
2. More than one file for a command: one, as drawn; or as many as are named, as the help says?

## archie confluence, a pull keeps what the file holds

**Goal:** a page edited in its file and in Confluence since the last push is pulled as git merges: both edits
are in the file, and a conflict is marked where they meet. themathmagician, 2026-12-16.

- `archie confluence pull` writes the page over the text of its file, under its header: `Pull.java:102`, called
  for a page marked `U` at `Plan.java:337`. The file is not compared with what the last push sent, so an edit
  of the file is gone, with no conflict mark and no line that says it. Found on a repository that takes the
  tool, 2026-12-16.
- What a file holds and a page does not comes back changed, found there: a link with a placeholder for its
  address, `[the board](<URL of the board>)`, as `[the board](#)`; a fence that mirrors a file,
  `` ```yaml ladder.yaml ``, as a heading and a plain fence; and a paragraph wrapped at another column.
- The map `archie confluence and jira, the push and pull workflow` of 0.1.2 asks it as its question: the pull
  stops and names the page, or writes both into the file with git's conflict marks.
- `archie confluence push` of a page marked `U` is refused in the code, `Confluence.java:116`, and no test
  plays the refusal. Found there, with the tool installed that day: nothing is written, and the command ends
  with `0`.

**Story:** Archie wants to pull a colleague's edit into a file she changed herself, and sees both edits in the
file, so that a pull never costs her a line.

### Rule: A pull of a page edited in both places keeps both edits

- a page marked `U`, its file as the last push left it: the file is the page, as before
- a page marked `U`, its file changed in other lines than the page was: the file holds both edits, and its line
  of `pull` starts with `<`
- a page marked `U`, the same line changed in its file and in Confluence: the file holds both between git's
  conflict marks, and the command names the file and ends red
- `archie confluence push` of a file with a conflict mark: refused, and the refusal names the file

### Rule: A pull changes the lines that were edited in Confluence, and no other

- a link with a placeholder for its address, a fence that mirrors a file, and a paragraph, on a page where
  another line was edited: each is in the file after the pull as it was before

### Rule: A push that writes nothing because a page was edited in Confluence ends red

- `archie confluence push -- ladder.md`, the page marked `U`: the line `U` of the page on the error stream,
  nothing written, and the command ends red

**Questions**

1. The same line edited in both places: git's conflict marks in the file, as drawn; or the pull stops, names
   the page, and the file stays as it is?
2. What a merge takes as what the two edits started from: the file as git holds it at the commit of the last
   push; or a copy the tool keeps of what it pushed? Not designed.

## archie init, a skill for the pages of Confluence

**Goal:** a repository that keeps its pages with `claude` gets the skill for it from the tool: where the
sections `brief` and `confluence` are on, `archie init` writes `.claude/skills/archie-confluence/SKILL.md`, to
change as your own. themathmagician, 2026-12-16.

- `archie init` writes a skill where its section is on, and prints the file it wrote:
  `.claude/skills/archie-brief/SKILL.md` for `brief`, `Init.java:237`, and
  `.claude/skills/archie-adr-summary/SKILL.md` with `archie init adr`, `Init.java:246`. A file that is there
  stays as it is, `Init.java:384`.
- `brief` is the section that needs `claude`: the README, Set up with archie.
- A skill the tool writes is named `archie-<what it is for>`, as those two are.
- The text is written and in use on a repository that takes the tool, 2026-12-16: the process pull, fix, push,
  check, the patterns a change to the pages follows, what a page reads like, and a last section
  `In this repository`. It names no page, no system, and no person; the one who asks is the owner.
- `push --force` is the one push that writes a page marked `U`: `Plan.java:321`.
- A pull changes more of a file than was edited in Confluence: the map
  `archie confluence, a pull keeps what the file holds`.

**Story:** Archie wants `claude` to keep her pages by the rules she keeps them by, so that a page that works
and an edit of a colleague are safe in every repository that takes the tool.

### Rule: The skill is written where the sections brief and confluence are on

- `archie init confluence`, with `brief` on: writes `.claude/skills/archie-confluence/SKILL.md`, and prints
  its name
- `archie init brief`, with `confluence` on: the same
- `archie init confluence`, with `brief` off: no skill is written
- `archie init`, the skill there and changed by hand: the file stays as it is, and no line names it

### Rule: The skill opens with its rules, before its process

The text has its one home, `.claude/skills/archie-confluence/SKILL.md` of this repository, which the build
packs into the tool.

- the file `archie init` writes holds, under its title, the section `The rules`, five of them: a page that
  works is never broken; a colleague's work is never broken or deleted; no push without its pull; a round trip
  gives the file back character by character, and a loss is shown to the owner before a push; `push` is the
  push of a run, and `push --force` is the owner's
- a step of the process names its rule by number, and no pattern says what a rule says

### Rule: The skill names nothing of a repository

- the file `archie init` writes ends with the section `In this repository`, one line that says what a
  repository puts there: its vocabulary, the sources that win, the homes of its facts, the pages left out
- the file names `archie`, its commands, and its manual, and no page, no folder, and no person

**Questions**

1. A rule and a pattern that say one thing: the rule stands, and the pattern goes. themathmagician, 2026-12-16:
   the text is kept generic, consistent, and with each fact once.
2. A repository that has the skill of an earlier release: it stays as it is, and a newer version of the tool
   never writes over it. themathmagician, 2026-12-16.

## archie init, a skill for one home per fact

**Goal:** a repository that works with `claude` gets the rule every fact has one home from the tool:
`archie init brief` writes `.claude/skills/archie-dry/SKILL.md`, to change as your own. themathmagician,
2026-12-16.

- `archie init` writes the skill of the briefs where `brief` is on, `Init.java:239`, and a skill the tool
  writes is named `archie-<what it is for>`.
- The rule is this repository's skill `dry`, with the homes of this repository's facts in it.
- A string typed again is where the rule broke here: the name of a section in a test, the path of a skill in
  three places. themathmagician, 2026-12-16: no inline string that stands more than twice, or in the code and
  in its test.

**Story:** Archie wants `claude` to write code and documents where a fact stands once, in every repository
that takes the tool.

### Rule: The skill is written where the section brief is on

- `archie init brief`: writes `.claude/skills/archie-dry/SKILL.md` beside the skill of the briefs, and prints
  its name
- `archie init`, with `brief` off: no skill is written
- `archie init`, the skill there and changed by hand: the file stays as it is, and no line names it

### Rule: The skill names nothing of a repository

The text has its one home, `.claude/skills/archie-dry/SKILL.md` of this repository, which the build packs
into the tool.

- the rules stand in it once: a fact has one home, a string has a name, the search before the writing, the
  documents that follow the code
- the homes of a repository's facts are that repository's: here they stand in the skill `dry`, which names
  `archie-dry` for the rules and repeats none

**Questions**

1. The rules of this repository's `dry`: moved into `archie-dry`, as drawn, so they stand once; or `dry` whole
   and `archie-dry` a text of its own? themathmagician, 2026-12-17: moved, the rules are in the skill the
   tool writes, sharp and universal.

## archie jira, a comment on an issue

**Goal:** a comment is written on an issue of Jira from a file of Markdown, and nothing else of the issue is
touched. A mention of a person in it is nice to have, and waits. themathmagician, 2026-12-16.

- `archie jira append` and `replace` write the description of an issue, `Issues.java:332` and `:338`, and no
  command writes a comment, `Jira.java:72`.
- An issue of a colleague has no file, and its description is theirs. Found on a repository that takes the
  tool, 2026-12-16.
- A description is the Markdown of a file as Jira wiki markup, without its header and its `# ` line:
  `Wiki.java:14`.
- Jira takes a comment as a string, on `POST /rest/api/2/issue/{key}/comment`:
  [the reference of Data Center](https://developer.atlassian.com/server/jira/platform/rest/v10002/api-group-issue),
  read 2026-12-16;
  [the one of Cloud](https://developer.atlassian.com/cloud/jira/platform/rest/v2/api-group-issue-comments/)
  names the resource. Not played on the test site.

**Story:** Archie wants to answer on an issue of a colleague from her repository, in the Markdown she writes,
and leaves the issue as they wrote it.

### Rule: A comment is the Markdown of a file, sent as a comment of the issue

- `archie jira comment TRENCH-2 -- answer.md`: one comment with the text of the file, rendered as a
  description is; the description of the issue is not written
- `archie jira comment TRENCH-2`: answered with the usage, before the site is asked
- `archie jira comment TRENCH-2 -- no-such.md`: refused, the refusal names the file, and nothing is sent
- `@Greta.Gnome` in the file: sent as it is written

### Rule: A comment is a text of the command line, sent as it is written

- `archie jira comment TRENCH-2 "Mind the water."`: one comment, `Mind the water.`, Jira wiki markup as
  `append` takes it
- after `--` a word is a file, as for every command, and without it the word is the text: a mistyped name of
  a file after `--` is refused, and never sent as the comment

### Rule: A comment prints the line of its issue, with its link

- `archie jira comment TRENCH-2 -- answer.md`: the line
  `M TRENCH-2 https://<your-site>.atlassian.net/browse/TRENCH-2`

**Questions**

1. A text on the command line, as `append` takes one: left out, or taken? themathmagician, 2026-12-16: taken,
   as `append` takes one.
2. A mention: the name is asked of the site and narrowed by the people already on the issue, with no file of
   the people. themathmagician, 2026-12-16: nice to have, it waits. Not checked: whether the token may search
   people, and whether a mention sent as text tells the person.
3. What is printed after: the line `M <key>`, as `append` prints it, or the link of the issue?
   themathmagician, 2026-12-16: the line, and the link.
4. What tells a file from a text: its name ending in `.md`, or a file that is there? themathmagician,
   2026-12-17: neither, the pattern `--`: the word after it is a file.

## archie confluence, more than one set of pages

**Goal:** a repository keeps its pages in more than one folder, each under a page of its own in Confluence,
and says so in `archie.yaml`, as a list under `confluence.pages`. A flag names one set for `status`, `diff`,
and `pull`. The records and the pages are two concerns, and neither says anything of the other.
themathmagician, 2026-12-17.

- The pages are one folder under one page, the settings `confluence.pages` and `confluence.root-page`,
  `Confluence.java:149`, and the one `.md` file at the top of the folder is that page, `Pages.java:58`.
- A folder at the top hangs on another page by its header, `confluence-id` and `confluence-sync: children`,
  and that page is another's and stays as it is, `Pages.java:69`. A page of our own beside the one at the top
  has no place where it is said.
- `adr.records` is one folder, or sets by name, each a folder or its `folder:` beside what else it says,
  `Settings.java:183`, and `--records <name>` names the set a command works on.
- No class of `atlassian` reads a setting of `adr`, and `Adr` reads none of `confluence`. The template of
  `archie.yaml` speaks of Confluence under `adr.records`, in one comment.

**Story:** Archie keeps the pages of her burrow and the pages of her guild in one repository, each under its
own page of Confluence, and looks at one of them at a time.

### Rule: The setting `confluence.pages` names one folder, or sets of pages by name

- `pages: docs/pages` beside `root-page: 1001`: one set, as it was
- under `pages:` the entries `burrow` and `guild`, each with its `folder:` and its `root-page:`: two sets, each
  the tree of its folder under its own page
- an entry without `root-page:`: refused, and the refusal names `confluence.pages.guild.root-page`
- entries, and `confluence.root-page` beside them: refused, since a set names its own page

### Rule: A command takes every set, in the order of the file

- `archie confluence status`, two sets: the lines of `burrow`, then the lines of `guild`
- `archie confluence push`, a page of `guild` edited in Confluence: nothing is pushed, in `burrow` neither
- `archie confluence status -- docs/guild/guild.md`: that page, in the set whose folder holds the file
- `archie confluence render docs/guild/guild.md`: the page with the names and the images of its own set
- `archie check`: a line per set, with the title of its page

### Rule: The flag `--pages` names one set, for `status`, `list`, `diff`, and `pull`

- `archie confluence status --pages guild`: the lines of `guild`, and none of `burrow`
- `archie confluence pull --pages guild`: a page of `burrow` edited in Confluence stays as its file has it
- `archie confluence status --pages moles`: refused, and the refusal names the sets there are
- `--pages guild` where `confluence.pages` names one folder: refused, as `--records` is for one folder
- `archie confluence status --pages guild -- docs/guild/guild.md`: answered with the usage, since the file
  says its set

### Rule: The records and the pages say nothing of each other

- a record in the folder of a set of pages: a page, as every `.md` file there, and its row `Status` is the
  status of the page
- no entry of `confluence.pages` names a set of records, and no set of records names a page
- the template of `archie.yaml`: the comment of `adr.records` says nothing of Confluence

**Questions**

1. The name of the setting: `page-roots`, `pages-trees`, or `confluence.pages` taking the entries?
   themathmagician, 2026-12-17: `confluence.pages`, and it is called pages, never roots.
2. `archie confluence push --pages guild`: answered with the usage, as drawn, since `status`, `list`, `diff`,
   and `pull` are the ones named; or taken, as a push takes a `<file>`?
3. The file of the people, where `confluence.people` is left out: `people.tsv` in the folder of the first
   set, as drawn, as `archie adr` takes the first set; or refused until the setting names it?
4. A title that stands in two sets: two pages, and a name in a text links to the page of its own set, as
   drawn; or refused, as a title that stands twice in one set is?

## archie confluence, a list of the tree below

**Goal:** `archie confluence list` lists the tree Confluence has below our pages, and shows what is not in
our tree: we do not want to have everything. It reads, and writes nothing: nothing is done that can break a
page of a colleague. themathmagician, 2026-12-17.

- A plan reads the pages under the root page and under each page a folder hangs on, `Plan.java:210`, and
  prints a line only for a page a file names.
- `list` is the subcommand that prints a line per thing: `archie adr list`, `archie jira list`, and
  `archie slidev list`. A `status` says what differs, as one of git does.
- The README: "A page of Confluence that no file names is not ours: it is left as it is, and no line says
  it."
- A page of a colleague that is read through a file of ours is one `pull`, or one `push --force`, from a
  write.

**Story:** Archie wants to see what her colleagues keep under her pages before she links to it, and leaves it
as they wrote it.

### Rule: `archie confluence list` lists the tree Confluence has, a line per page

- `archie confluence list`: every page under the root page, and under each page a folder hangs on, with its
  id and its title, under its parent
- a page no file names: its line has the sign `?`
- `archie confluence list -- pages/ladder/ladder.md`: the page of that file, and the tree below it
- with sets of pages: the tree of each set under its name, and of one set with `--pages guild`

### Rule: The list reads, and writes nothing

- `archie confluence list`: the site is asked for the pages and their children, and nothing is sent
- `archie confluence list --force`, and `list one.md two.md`: answered with the usage
- `archie confluence status --read-children`: a flag the tool does not know

**Questions**

1. The name: a flag of `status`, `--read-children`, a subcommand `list`, or a `status` that shows the pages
   no file names always? themathmagician, 2026-12-17: `archie confluence list`, the most consistent.
2. A line of the list: `? <id> <title>`, a child two spaces deeper than its parent, as drawn; or its cells
   apart by a tab, as the other lists print them, with the id of the parent as a cell?
