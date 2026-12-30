# Discovery, release 0.4.0

The maps of the features in [the catalog](release-0.4.0.md): the rules that are open, and the questions of each.
What is built is a row of release 0.3.0 or of [the archive of 0.2.0](../archived/release-0.2.0/release-0.2.0.md),
and a line of the README. A path under `docs/atlassian` is a file of `data-contracts-poc`.

## The decision records are mirrored with the status of the change

**Goal:** the decision records of a change are mirrored to Confluence with its status: pushed from the branch of
a pull request they show In review, and pushed from `main` Decided. themathmagician, 2026-12-12. A person
pushes, and "later a pipeline can get the responsibility", 2026-12-29.

**Story:** Archie Diagnome wants to change a decision record in a pull request, and sees her colleagues read it in
Confluence as in review before it is merged and as decided after, so that the page never says more than the
repository has agreed.

### Rule: The status of a page follows the change it comes from

- a push from a developer's machine, no status named: the page shows what its file says, Draft where it says
  nothing
- `archie confluence push --pages <name>` on the branch of a pull request, `<name>` the set of the decision
  records: the records the pull request changed show In review, on the page that is live
- the same push on `main`, after the merge: the decision records show Decided
- two pull requests that change one record: the page shows what the last push wrote
- a pull request closed without a merge: the same push on `main` shows the record as `main` has it

### Rule: The author commits the status, and an approval is a commit by the one who approves

- the pipeline calls `archie adr review` and `archie adr decide`, and the three make targets, built in
  [release 0.1.1](../archived/release-0.1.1/release-0.1.1.md); an approval by a second person is not played
- with a team: `main` requires one approving review, and a `CODEOWNERS` file names who approves `docs/adr`.
  Parked, 2026-12-12: one person works on the repository

### Rule: A push needs no file of tokens

- the account and its tokens as variables of the environment, and no `.archie`, `archie confluence push`: the
  pages are mirrored, and what the command prints holds no token
- a page a colleague edited in Confluence: the push ends red and names the page

**Questions**

1. A pull request writes the page that is live, marked In review, as drawn; or a copy of the page, and the
   page that is live changes at the merge? Answered, themathmagician, 2026-12-29: the page that is live. "if we
   push someting from pr to conflu it is pushed. later a pipeline can get the responsibility."
2. Which pages a run of the pipeline takes: the folder of the decision records, as drawn; or the files the
   change touched; or every page? Answered, themathmagician, 2026-12-29: the folder of the decision records, the
   set a push takes with `--pages`.
3. Two pull requests that change the same decision record: the last run of a pipeline wins, as drawn? Answered,
   themathmagician, 2026-12-29: the last push wins, as a push does.
4. A pull request that is closed without a merge: the page goes back to what `main` says, by a run on the
   close, as drawn; or it stays? Answered, themathmagician, 2026-12-29: it goes back, by a push from `main`: by
   the one who closes it, until a pipeline has the push.
5. How a pipeline gets the tool: the download of the release, as drawn; or an action of GitHub of its own?
   Answered, themathmagician, 2026-12-29: `./archiew`, the jar of a release, as decided 2026-12-12 for
   [data-contracts-poc](#data-contracts-poc-takes-archie-as-a-dependency).

## archie confluence, a push knows of a draft

**Goal:** themathmagician, 2026-12-18: "i just want to know that there is a draft, so we dont overwrite in
doubles".

- Confluence merges a page that is updated through its API into the draft a colleague has of it: the body "will
  be attempted to be merged into the draft version through a content reconciliation algorithm",
  `PUT /pages/{id}`, https://dac-static.atlassian.com/cloud/confluence/openapi-v2.v3.json, read 2026-12-18.
- `GET /pages/{id}` takes `get-draft`, "Retrieve the draft version of this page.", and `include-collaborators`.
  No field says that a page has a draft, and what `get-draft` answers for a page without one is not in the
  specification: the same file. Not played on a site.
- Two pages of a repository that takes the tool show blocks twice. On both, the first version with a block
  twice is a colleague's, the one right after a version a push wrote: `archie confluence log` and
  `diff <version>`, 2026-12-18, as its session reports. Whether the colleague had a draft before the push is
  not checked.

**Story:** Archie pushes a page a colleague has open in the editor, and is told so before anything is written,
so that no block stands twice after the colleague publishes.

### Rule: A push says that a page has a draft, and writes it only forced

- `archie confluence status`: a page that has a draft has a line that says so
- `archie confluence push`: nothing is pushed, and the refusal names the page
- `archie confluence push --force`: the page is written

**Questions**

1. How the tool knows of a draft, where the specification does not say: read on a site first, with a command
   that writes nothing, as drawn; or built on what `get-draft` is expected to answer?
2. Who has the draft: named in the line, as themathmagician first asked, 2026-12-18; or left out, as drawn?

## archie confluence, a pull keeps what the file holds

**Goal:** a page edited in its file and in Confluence since the last push is pulled as git merges: both edits
are in the file, and a conflict is marked where they meet. themathmagician, 2026-12-16.

The merge is built, 2026-12-21: the row `A pull merges as git merges` of
[the archive of 0.2.0](../archived/release-0.2.0/release-0.2.0.md). It compares the file as the worktree has
it, committed or not, with the page as it is, and takes as what the two started from the version of the page
the last push or pull kept, read from Confluence. themathmagician, 2026-12-21.

- The merge is of blocks, `Markdown.merged`: two edits in one paragraph stand between the marks.
- The number of the version a file last held is a property of the page, `Plan.WRITTEN`, one for every checkout:
  a pull in one checkout moves it for the others, whose files then show no `U`. Another branch is such a copy,
  and so is a pulled file that git puts back as it was. Read in the code, not played.
- A file that still holds a mark is merged again where its page was edited again: a pull of it is not refused.
- The merge is not played on a site.
- A push writes an element whose words the file changed as the file renders it, `Kept.of`: what the file does
  not hold of the element it replaces is gone, but for what a push carries to the element written in its place,
  `Kept.carried`. A comment and a link to an anchor are carried on their words, where those hold no tag, and an
  anchor after the words it stood after, or else after the last words written there. No test holds a loss.
- A pull reads no macro the tool does not know, `FromStorage.macro`: its file never holds one.
- An anchor and a link to an anchor that a file does not hold stay on the page through `status`, `diff`,
  `pull`, and `push`: built, a row of release 0.3.0. The tool does not know whether a file never held an anchor
  or had it taken out: both leave the anchor on the page, and it leaves with the element it stands in, or in
  Confluence.

### Rule: A push loses nothing of a page

themathmagician, 2026-12-29: "losing content bec its not known to archie s a total no go", and "the ids dont
matter": the ids the editor puts on an element, `local-id`, `ac:local-id`, `ac:macro-id`, `ri:version-at-save`,
are written again by the editor, and a push leaves them out. themathmagician, 2026-12-30: "a roundtrip pull
push doesnt change the page".

- a paragraph that holds a macro the tool does not know, its words changed in the file: `push` is refused, and
  names the file, the paragraph, and the macro
- `push --force` of that page: the page is written, and a line names each thing lost, the file, the element,
  and what it held
- `archie confluence status`: the page has the letter `!`, a push loses what its file does not hold
- a comment on words of a paragraph that changes, its words still there: the comment stays on them
- a comment on words that hold bold, a link, or code, in a paragraph that changes: the comment stays on them,
  or `push` is refused and names it

**Questions**

1. Where the number of the version a file last held is kept: on the page, as built; or per checkout, in
   `.archie.cache.yaml`, as git keeps `origin/main` in `.git`?

## archie confluence, a diff after a push is empty

**Goal:** `status` and `diff` say the same of a page: one that a push leaves as it is has no line in either.

- After a push of a page, `status` says the pages are as the files, and `diff` prints 85 to 201 lines for it:
  found on a site with the build of 2026-12-16. Since 2026-12-18 `diff` reads the page as a pull does,
  `Pull.sideBySide`; no test plays a diff after a push, and it is not played on a site since.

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

- The help says `[--] [<file>...]`, and a command takes one file: `archie help confluence`, run 2026-12-18.
- The letters of a line of `status` are explained in the README, and in no help.
- `archie confluence push --`, with no file after the two dashes, takes every page: a variable of a shell that
  is empty makes that line of `archie confluence push -- $file`. Found on a site, 2026-12-16.

**Story:** Archie wants to read the help of a command and type what it says, so that a command does what she
read, and a push never sends more pages than she named.

### Rule: The help names the files a command takes as its usage does

- `archie --help`, `archie confluence --help`, and `archie jira --help`: `[--] [<file>]`
- `archie confluence status one.md two.md`: answered with the usage, as before

### Rule: The help says what the letters of a line of `status` mean

- `archie confluence --help`: a line per letter, as the README has them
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

- The header takes one word, `confluence-columns: code-right`: the README, Two columns. With it an image
  stands in the left column with the text, and the code is the right.
- A cell of a table takes one line: `<br>` in a cell is rendered as the text `&lt;br&gt;`, run on a site,
  2026-12-16.

**Story:** Archie wants to show a drawing beside the text that explains it, with the snippet under that text, on
the page her colleagues read, so that they see the three at once, and she writes a heading, an image, a
paragraph, and a code block, top to bottom.

### Rule: A word of the header puts the pictures of a section right, and what else it holds left

- the line `confluence-columns: picture-right`, and a section with a heading, an image, a paragraph, and a
  code block: a layout, `ac:layout`, with the heading as wide as the page, and under it two cells, the
  paragraph with the code block under it left, and the image right
- a section with an image and text, and no code block: the text left, the image right
- a section with two images, each with its paragraph, and one code block: the two paragraphs and the code
  block left, in the order they are written, and the two images right, one under the other
- the text after the last code block of a section is left, under the code
- a section without an image is as wide as the page, and a page with the line and no image has no layout
- a page with `code-right` is written as before, and a page without the line too
- a word the header does not take refuses the page, and the refusal names the words there are
- a pull of a page in a layout gives the Markdown top to bottom, as it was written

**Questions**

1. The word the header takes: `picture-right`, as drawn; or another?
2. A section with two images, each with its paragraph: one row, the images under each other in the right cell,
   as drawn; or a row per image, its paragraph beside it?
3. A line break in a cell of a table, `<br>`: left out, since the word of the header gives the page, as drawn;
   or built beside it?
4. What a site shows for an image in a cell of a layout, beside a code block, is not checked: it is seen on the
   first push.

## archie confluence and jira, the people are a cache the tool keeps

**Goal:** The people a page mentions are a cache the tool keeps, `.archie.cache.yaml`, starting with
`people:`, git ignored: nobody writes a file of people by hand, and the tool has one reader less.
themathmagician, 2026-12-17. The cache is the one file of the people, 2026-12-21: no setting names another.

- A name the cache does not know stays as its text on the page, `Storage.mentions`, until a pull or a push
  learns it from a page that mentions the person. `GET /wiki/rest/api/search/user` finds a person by a name,
  read 2026-12-17; whether the token may search people is not played.

**Questions**

1. A name the cache does not know, on a push or as an `assignee:`: asked of Confluence and kept, as drawn; or
   left as text until a pull learns it, as built?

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

- a command that reads the settings lints them first: with a finding it prints the findings, does nothing else,
  and ends red
- a set of pages whose folder is not there, and a set without its `root-page`: a finding each

### Rule: A section that needs something outside the tool is off until it is turned on

- `archie brief` played with `claude`, and `archie check` played with a site, with Docker, and with `claude`
- a section of the README for the briefs, beside the workflows it has

### Rule: The tool is a package, its version named once

- a release puts the tool on GitHub Packages under its version, so a build takes it as a dependency

### Rule: The README says how to set the tool up and how a page is written

- each scope of a token with the command that needs it

**Questions**

1. A plan in a public repository names `data-contracts-poc` and its files as the tool's first user, as drawn, or
   names no repository?
2. The tool on GitHub Packages: still wanted, now that a repository takes the tool by `archiew`, the jar of a
   release?
3. `architecture-discovery` moves into `solution-architecture-tools` and becomes `archie architecture`, or
   stays where it is, as drawn?

## archie confluence and jira, what the scripts do today

**Goal:** the cut: what `confluence-sync.sh` and `jira-sync.sh` of `data-contracts-poc` do today, behind the
tool's commands. The commands are built; that they do what the scripts do is open.

**Story:** Archie wants to run the tool where she ran the scripts, and sees her pages and her issues mirrored as
before, so that the cut changes what does the sync and nothing of what it does.

### Rule: The tool gives each page as the script of today does

- `archie confluence render <file>`, for every page of `docs/atlassian/confluence`: the storage format the
  script gives today, to the byte
- `archie confluence status`, on the tree as it stands: it names the same pages as the script's plan
- `archie jira render <file>`, for every issue of `docs/atlassian/jira`: the Jira wiki markup the script gives
  today, to the byte

### Rule: A page the script wrote is the same to the tool

- `archie confluence status` and `archie jira status`, on a tree the script synced last, no file changed: no
  page and no issue has a line
- a page the script wrote, edited in Confluence since: `U`

### Rule: The first run against a site is a dry run

- the first run of the commands against a site is from `data-contracts-poc`: `status`, which writes nothing, on
  its pages and its issues, beside its scripts. The merge follows that run. themathmagician, 2026-12-12

### Rule: What the Confluence script does beside the sync is a command each

themathmagician, 2026-12-13: the baseline is what the scripts do, so the workflow of today goes on with the tool.

- `archie confluence show <page id>`, any page of the site: its title, its parent's id, and its storage format
- `archie confluence markdown <page id>`: that page as Markdown, nothing changed
- `archie confluence attachments <page id>`: the attachments of the page, a line each, id, media type,
  version, title; with the title of one, the content of that one
- `archie confluence moved <page id> <file>`: the line the page gets at its top, the status CONTENT MOVED and a
  link to the page of the file, which holds its content now; nothing written

**Questions**

1. `moved` writes to a page no file names. The script shows the line and writes it with `--apply`: the tool
   writes it with `moved --apply`, as drawn, or with a word of its own?

## data-contracts-poc takes archie as a dependency

**Goal:** the sync is cut out of `data-contracts-poc`, and the repository pulls it in as a dependency that is a
command line.

**Story:** Archie wants to mirror her pages and her issues with a tool she takes as a dependency, at a version she
names, and sees the sync kept in one place, so that her repository holds her content and the settings of her site.

### Rule: The repository holds its content and its settings, and no code of the sync

- `docs/atlassian` after the cut: the pages, the issues, the company's people in the cache of the tool, git
  ignored, and `archie.yaml`, with the values the scripts hold today
- `confluence-sync.sh` and `jira-sync.sh` are out of the repository, and the targets of
  `docs/atlassian/Makefile` call the tool
- the account and its tokens move from `.env.private` to `.archie`; the guard of `data-contracts-poc` on
  `.env*` gets a line for `.archie`, themathmagician's to write

### Rule: The tool comes as a dependency, its version named once

Decided 2026-12-12: the dependency is `archiew`, the jar of a release.

- a fresh checkout, `make confluence-status` in `docs/atlassian`: `./archiew` takes the jar of the version
  `archiew.properties` names, checks its SHA-256, and runs it; nothing is installed by hand
- a newer version of the tool is a change of the two lines of `archiew.properties`

## archie jira, the push and pull workflow

**Goal:** the workflow is one for Confluence and for Jira: pull first, then push. Decided 2026-12-12. It is
built for Confluence, and `jira status` and `jira push` are built.

### Rule: An issue edited in Jira is pulled before it is pushed

- `archie jira status`: the issues changed in Jira, to pull
- `archie jira pull`: each issue edited in Jira is written into its file as Markdown
- `archie jira push`, with an issue edited in Jira since the last pull: refused, as a push of pages is, and
  `--force` writes over it
- `archie jira diff <file>`: what a push would change on that issue

### Rule: A pull reads back what the header of an issue names

A push sets the components, the parent, and the links a header names: built 2026-12-30, the row of release
0.3.0, and the lines are the README's, The header.

- an issue of Jira with components: a pull writes the line `components`, a comma between their names
- an issue with a parent no folder gives it: a pull writes the line `parent`
- an issue with links: a pull writes a line per kind of link, by the words the site shows it with, the issues
  with a space between them

## archie nugget, list and show

**Goal:** themathmagician, 2026-12-28: "archie should be consistent". A command of a section reads
`archie <section> <verb> [<argument>...]`, as `archie adr list` and `archie jira show <key>` do, and a nugget is
marked in a repository of code and taken into a page and a record, as a deck takes it.

- `archie nugget <file>[#<nugget>]` has no verb: one form names the nuggets of a file and gives one,
  `Nugget.java:79`, `Nugget.java:96`. `Nugget.run` takes one word, the file, `Nugget.java:145`.
- A deck names a nugget by its address in a comment, `<!-- nugget: <file>#<nugget> -->`, and only
  `archie slidev` puts it in place: the README, Slideware.

**Story:** Archie wants to type `archie nugget` as she types `archie adr`, and to take the lines of code a
decision is about into its record and its page, so that the code and the text about it have one home.

### Rule: `list` names the nuggets of a file, and `show` gives one

- `archie nugget list docs/adr/adr001-the-tool-and-its-stack.md`: the names of its nuggets, a line each
- `archie nugget show docs/adr/adr001-the-tool-and-its-stack.md#the-decision`: the lines of that nugget
- `archie nugget docs/adr/adr001-the-tool-and-its-stack.md`: refused, with the usage of `list` and `show`
- the markers in a file and the lines of a deck stay as they are

### Rule: A nugget of another repository is addressed by its repository

- `archie nugget show burrow:src/main/java/Ladder.java#the-rung`: that nugget, of the repository `burrow` the
  setting `code.repositories` names
- `<!-- nugget: burrow:src/main/java/Ladder.java#the-rung -->` in a deck: the deck takes it

### Rule: A page and a record take a nugget, as a deck does

- the line `<!-- nugget: burrow:src/main/java/Ladder.java#the-rung -->` in a page: `archie confluence render`
  and `push` give the nugget in its place, as code
- a nugget that is not there: `render` and `push` are refused, and name the file and the nugget

**Questions**

1. Where a nugget of another repository is read: from a clone on the machine, a folder `code.repositories` names
   beside the repository, as drawn, which needs no network and is as fresh as its last pull; or from the site
   through `az` or `gh`, at the default branch, which needs the login?
2. What a record shows on GitHub, where a comment shows nothing: the marker line alone, as drawn, so the nugget is
   on the page and in the deck only; or its lines written into the file between two markers by a command, so
   GitHub shows them too?

## archie code, the repositories and their activity

**Goal:** themathmagician, 2026-12-28: a section that deals "with analyzing code repos": which repositories are
live, and a review of each, for "azure devops or github code bases". The tool reads them as its user is logged
in, "with az in the shell to read from az devops, or gh from github".

- `az repos list` lists the repositories of a project, with `--organization` and `--project`. It is of the
  extension `azure-devops`, which "will automatically install the first time you run an az repos command"; that
  its output says a repository is disabled is not documented:
  https://learn.microsoft.com/en-us/cli/azure/repos?view=azure-cli-latest, read 2026-12-28.
- "If you already signed in interactively with `az login`, you don't need to provide a PAT":
  https://learn.microsoft.com/en-us/azure/devops/cli/log-in-via-pat?view=azure-devops, read 2026-12-28.
- The commits of a branch are read by REST with `searchCriteria.itemVersion.version`, `searchCriteria.fromDate`,
  and `searchCriteria.$top`, each with the name, the email, and the date of its author:
  https://learn.microsoft.com/en-us/rest/api/azure/devops/git/commits/get-commits?view=azure-devops-rest-7.1,
  read 2026-12-28.
- `az devops invoke` "will invoke request for any DevOps area and resource"; with which login is not documented:
  https://learn.microsoft.com/en-us/cli/azure/devops?view=azure-cli-latest, read 2026-12-28.
- `gh api` "makes an authenticated HTTP request to the GitHub API", with `--paginate` and `--jq`:
  https://cli.github.com/manual/gh_api, read 2026-12-28.
- `archie adr decide` takes the name of the approver from `gh api user`, `Archie.java:122`: `.archie` holds no
  token of GitHub.
- A section names its sets in `archie.yaml`, `adr.records` and `confluence.pages`, and `--records <name>` and
  `--pages <name>` take one.

**Story:** Archie wants a line for every repository of her teams, with the last commit a person made, so that a
page per repository misses none, and a repository nobody works on is seen as such.

### Rule: A list of repositories names its provider, its organization, and the repositories it follows

themathmagician, 2026-12-28: `init` helps set where the code is, `code:` "with some organizations, and repos to
follow, and what provider is used for each of the lists".

```yaml
code:
  enabled: true
  repositories:
    burrow:
      provider: azure-devops
      organization: gnomes          # dev.azure.com/<organization>
      project: burrow               # azure-devops only
      follow: [ladder, trench-api]
    guild:
      provider: github
      organization: Mathmagicians   # github.com/<organization>
      follow: [solution-architecture-tools]
  automation: '^(build|dependabot)' # the authors whose commits are no person's
```

- a list of `azure-devops` runs `az`, a list of `github` runs `gh`, and the tool runs nothing else
- `archie lint`: red on a list without a provider or an organization, on `project` under `github`, and on a
  provider it does not know

### Rule: `init` helps with the provider, and installs nothing

themathmagician, 2026-12-28: init "should help with gh or az"; the extension `azure-devops` "SHOULDNT install
itself, user should be told what to do instead".

- `archie init code`: the section on, and `code:` with a comment per key that says where its value is found
- `archie init code` with a provider: a list of that provider to fill, and a check that its program is there and
  logged in; a missing step is printed as its command, `gh auth login`, `az login`,
  `az extension add --name azure-devops`
- a second run: a list that is there stays as it is, and the check runs again
- `archie check` with `code` on: the same check, for the providers the lists name and no other
- the tool runs `az` with `AZURE_EXTENSION_USE_DYNAMIC_INSTALL=no`; a command of an extension that is not there
  is refused, and names `az extension add --name azure-devops`. The setting takes `no`, `yes_prompt`, and
  `yes_without_prompt`, and a variable `AZURE_{section}_{name}` wins over the file of the settings:
  https://learn.microsoft.com/en-us/cli/azure/azure-cli-configuration, read 2026-12-28. Its default is `no` on that
  page and on since 2.12.0 on https://learn.microsoft.com/en-us/cli/azure/azure-cli-extensions-overview

### Rule: `list` gives a line per repository the provider has

- `archie code list`: under each list, `burrow:`, a line per repository with its name, its last commit, its last
  commit by a person, the commits by people in 12 months and in 90 days, and `active` or `presumed dead`
- an empty repository and a disabled one: each has its line
- `archie code list --repositories guild`: the list `guild` only
- a last commit by an author `code.automation` matches: the line has the last commit by a person, or `none`
- fewer lines than the provider has repositories: the command ends red
- `az` or `gh` not logged in: refused, and names `az login` or `gh auth login`

### Rule: `review` gives one page per repository

- `archie code review burrow:ladder`: one page for the repository `ladder` of the list `burrow`: what it takes and
  gives, the formats it reads and writes, the checks on its input, and the services it calls, each with its file
  and line at the commit it was read at
- the same page gives its stats: its lines of code, its known vulnerabilities as a scanner reports them, its three
  top committers, and its last commit by a person
- the pages are committed, as the drawings are: themathmagician, 2026-12-29, "i dont gitignore research"
- the same page names its main branch, the branch the provider names as its default, and the latest run of its
  pipeline that succeeded on that branch
- the same page lists its open branches, each with commits the main branch does not have, and marks a branch
  stale when it has no commit in 90 days

- `az pipelines runs list` takes `--branch`, `--result succeeded`, and `--top`:
  https://learn.microsoft.com/en-us/cli/azure/pipelines/runs?view=azure-cli-latest, read 2026-12-29.
- `gh run list` takes `--branch`, `--status success`, and `--limit`, and gives `conclusion`, `createdAt`, and
  `url`: https://cli.github.com/manual/gh_run_list, read 2026-12-29.
- The branch stats of Azure DevOps give per branch its commit, with the date of its author and its committer, and
  `aheadCount` and `behindCount` against a base version:
  https://learn.microsoft.com/en-us/rest/api/azure/devops/git/stats/list?view=azure-devops-rest-7.1, read
  2026-12-29.
- That `az repos show` gives the default branch is not documented: the page lists no fields of its answer, and
  `az repos update --default-branch` sets it: https://learn.microsoft.com/en-us/cli/azure/repos?view=azure-cli-latest,
  read 2026-12-29. `gh repo view --json defaultBranchRef`, and how GitHub gives a branch's last commit and calls a
  branch stale, are not checked.

### Rule: One page gives the synthesis of every repository followed

themathmagician, 2026-12-29: "one page overviews with stats - loc / cves (looked up from tool)/ top 3 committers,
last human commit", "i want a global stat", "makes sense to have them on the pages, but there is also a need for a
global synthesis".

- the page of the synthesis: the stats of the pages, over every repository the lists follow

**Questions**

1. How the tool reaches a provider: a) it runs `az` and `gh`, as `archie adr decide` runs `gh api user`, as
   drawn; or b) it takes a token from `az` or `gh` and calls the API itself, where a token of Azure DevOps from
   `az` is not documented? The extension `azure-devops` is an external: its security review comes with the
   proposal.
2. Where the pages go: themathmagician, 2026-12-29, "should be an output into generated somewhere". The folder of
   what is generated, as `archie slidev export` writes `docs/generated/slides` and `archie diagrams generate`
   `docs/generated/diagrams`: `docs/generated/code/burrow/ladder.md` for a repository and
   `docs/generated/code/code.md` for the synthesis, as drawn, under a setting `code.pages`?
3. The people on a line: the three who commit most, as `@First.Last` as the cache of people names them, as
   initials, or none?
4. When a repository is `presumed dead`, and when a branch is stale: no commit by a person in 12 months, and no
   commit in 90 days, as drawn, or each a setting of the section `code`, with those as their defaults?
5. How `init` takes the provider: `archie init code --provider github`, as drawn, a flag with its word as
   `--records <name>` and `--pages <name>` are; or a plain word, `archie init code github`, where a plain word
   after `init` is a section today, `archie init confluence jira`?
6. How `follow` is filled: a) by hand, from the comments `init` writes; b) `init` asks the provider and writes
   every repository of the organization, once; or c) `archie code list` adds the repositories `follow` leaves out,
   marked `?`, as `archie confluence list` marks a page no file names, as drawn, which also shows a repository
   that comes later?
7. A list without `follow`: allowed, and `list` shows every repository as `?` and reads its name only, as drawn;
   refused by `archie lint`; or every repository of the organization followed, each read for its commits?
8. Which scanner gives the known vulnerabilities, and the lines of code: each is an external, security reviewed
   before it is proposed.
9. The page of the synthesis: which command writes it, `archie code list` as a page or a verb of its own; and what
   it holds beyond the stats: a row per repository with the sums under them, as drawn, and what else, such as the
   repositories presumed dead, the stacks and their versions, the vulnerabilities by severity?
10. Where the branches are read: a) from the provider, a call per repository and no clone, as drawn, where the
    call of GitHub is not checked; or b) from a clone that fetches every branch, `git for-each-ref`, the same for
    both providers?
11. How the main branch of a repository of Azure DevOps is read, where `az repos show` documents no field of its
    answer: the field `defaultBranch` of its answer, once a run shows it, as drawn, or the REST call of the
    repository?

## archie adr export

**Goal:** what the tool generates is exportable: a decision record comes as a PDF, as a deck does, to send to a
board that reads no repository. themathmagician, 2026-12-12.

**Story:** Archie wants a decision record as a PDF, so that a steering committee reads the decision, its impact
at a glance, and its drawing, as the repository has them.

### Rule: A record is exported as a PDF, into the folder of what is generated

- `archie adr export 1`: the record is `docs/generated/adr/adr001-<title>.pdf`, and the command prints the file
- `archie adr export`: every record, a PDF each
- the PDF has the title, the table of the status, the impact at a glance, the text, and a drawing as a picture
- a nugget's two lines: the PDF has the text, and neither line
- a record that changes, exported again: the PDF is written again, and the record stays as it is
- no Docker on the machine: the command is refused, and says what it needs
- a number no record has: the command is refused, and names the records there are

**Questions**

1. What prints the PDF: the record written as a deck, a slide per `## ` heading, exported by Slidev in Docker,
   as drawn, where a long section is cut at the edge of its slide; or a page of HTML that Chromium prints,
   which needs a converter from Markdown to HTML, an external or one of our own?
2. The other things the tool gives, a page as Confluence gets it, an issue, a nugget: exported as a PDF too, or
   are the records and the decks all?

## archie lint, the pins of a repository

**Goal:** themathmagician, 2026-12-30: "make sure to sharpen our security, like adding the gh workflow, and make
sure that archie eats its own dogfood - also security wise". A repository names what it takes from outside by a
pin, the tool says where one is missing, and a run once a week says where one is behind.

- An image is named by its tag and the digest of that tag, a jar by its version and its SHA-256:
  [ADR003](../../adr/adr003-toolchain-security-and-dependency-management.md).
- The pins of this repository: the base of the decks' image, `docs/slides/Dockerfile:6`, Kroki's two images,
  `defaults.yaml:41`, hadolint, `Makefile:127`, the wrapper of Gradle,
  `gradle/wrapper/gradle-wrapper.properties:3`, and every jar of the build, `gradle/verification-metadata.xml`.
  The actions of the two workflows are named by their major version, `.github/workflows/cicd.yaml:26`, as
  ADR003 says.
- No run says that a pin is behind. Kroki 0.39.0 fixes five advisories against 0.38.0, two of them critical,
  read 2026-12-29: the pin moved after themathmagician asked for a check.
- `data-contracts-poc` holds its pins to their registries: a make target takes every `<tag>@sha256:<digest>` of
  its Dockerfiles, its compose files, and its Makefile, asks the registry of each for the digest its tag has
  that day, with `docker buildx imagetools inspect`, and is red where one differs. A workflow runs it on
  Mondays and by hand. Read 2026-12-30. It names a tag that was pushed again, and no later version: Kroki
  0.39.0 is another tag than 0.38.0.
- A registry says the digest of a tag without Docker: a `HEAD` request to `/v2/<name>/manifests/<tag>`, and "A
  successful response MUST contain the digest of the uploaded blob or manifest in the header
  `Docker-Content-Digest`": https://github.com/opencontainers/distribution-spec/blob/main/spec.md, read
  2026-12-30.
- The registry of Docker Hub hands out a token for it, at the address and with the `service` and the `scope`
  its answer 401 names; that a public image needs no login is not documented:
  https://docs.docker.com/reference/api/registry/auth/, read 2026-12-30.
- GitHub: "Pin references to actions to a commit SHA in your workflow files", since "a tag can be moved or
  deleted if a bad actor gains access to the repository storing the action"; and "Dependabot only creates
  alerts for vulnerable actions that use semantic versioning and will not create alerts for actions pinned to
  SHA values":
  https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions,
  read 2026-12-30.
- The commit a tag of an action stands on is read by `GET /repos/{owner}/{repo}/git/ref/tags/<tag>`; whether an
  annotated tag gives its commit there is not documented: https://docs.github.com/en/rest/git/refs, read
  2026-12-30.
- `archie lint` "reads no token and calls no site": the README, archie lint. `DryTest` plays it on this
  repository in `make check`.

**Story:** Archie wants `archie lint` to name what her repository takes from outside without a pin, and a run
once a week to name a pin that is behind, so that a fix its publisher pushed reaches her build without her
reading the advisories.

### Rule: `archie lint` names what a repository takes from outside without a pin

- an image a Dockerfile, a compose file, or a workflow names by a tag alone:
  `Dockerfile:1: node:24: is named without the digest of its tag`
- an image a setting of `archie.yaml` names by a tag alone, `diagrams.image`: a finding of the same words
- an action a workflow names by a tag or a branch:
  `.github/workflows/build.yaml:12: actions/checkout@v7: is named by a tag, and by no commit SHA`
- a wrapper of Gradle without `distributionSha256Sum`, and a build of Gradle without
  `gradle/verification-metadata.xml`: a finding each
- `archiew.properties` without its `sha256`: a finding
- a pin that holds: no line. The command reads files, no token, and calls no site

### Rule: A pin that is behind is named by a command that asks its registry

- a tag that has another digest on its registry than its pin: a line with the file, the pin, and the digest of
  the day, and the command ends red
- a `FROM` that opens with an `ARG`, `${MCR}playwright:<tag>`: the registry is the default of the `ARG`, or the
  mirror the line `MCR` of `.archie` names
- an action whose tag stands on another commit than its SHA: a line, as for an image
- no network, or a registry that does not answer: the command says which, and ends red

### Rule: The pipeline asks once a week

- a workflow on a schedule and by hand, with `contents: read` and a timeout: it runs the command, and a pin
  that is behind is a red run
- the workflow is ours for GitHub, as `adr.yaml` is, for a repository to take as its own

### Rule: The repository of the tool holds its own pins

- `make check` plays `archie lint` on the repository, as `DryTest` does for one home per fact: a pin that is
  missing is a red build
- the actions of `cicd.yaml` and `adr.yaml` are named by their commit SHA, with the tag in a comment
- the workflow of the week runs on this repository

**Questions**

1. Which files `archie lint` reads for a pin, and what turns it on: a setting, `lint.pins: true`, and the tool
   finds the Dockerfiles, the compose files, the workflows, and the wrapper of Gradle from the folder of
   `archie.yaml`, as drawn; or a list of files the setting names? A Makefile names an image in a variable, as
   ours names hadolint: it is read by the shape `<tag>@sha256:<digest>` alone, which finds a pin, and no image
   without one.
2. The command that asks a registry, where `archie lint` calls no site: a command of its own, `archie pins
   status`, a line per pin that is behind, as `archie diagrams status` names a drawing behind its source, as
   drawn; or a flag of `archie lint`?
3. How the tool asks: itself, with the `HttpClient` of Java, as it calls Atlassian, and without Docker, as
   drawn; or through `docker buildx imagetools inspect`, as `data-contracts-poc` does, with the login Docker
   has?
4. What tells of a later version, and of an advisory against a pin, where a tag that moved tells of neither:
   a) the command lists the tags of the registry and names a later one, not checked; b) Dependabot of GitHub, a
   file `.github/dependabot.yml`, where the files it reads for an image are not checked, and it alerts for no
   action pinned by its SHA; or c) a list of advisories the command asks, an external service, reviewed before
   it is proposed?
5. A scanner of the images a repository builds, as `data-contracts-poc` prints the critical and high
   vulnerabilities with Docker Scout: an external, security reviewed before it is proposed.
6. The alerts and the scanning of secrets GitHub does itself: a setting of `.github/repository.json`, applied
   by `make gh-settings`?

**Decisions for docs/adr, by title**

- An action is named by its commit SHA: ADR003, updated

## archie slides

**Goal:** the tool brings an image of Slidev. Parked.

### Rule: The tool brings an image of Slidev

themathmagician, 2026-12-12: the tool pulls its own image, published with a release; the setting
`slidev.dockerfile` names a Dockerfile of the user's instead, and the tool builds and plays that one.

- `archie slidev up <deck>`, no `slidev.dockerfile` named: the image of the tool's release is pulled and plays
  the deck. Today the command is refused without the setting, and says to name a Dockerfile

**Questions**

1. Slidev and its theme are externals of the image, each proposed with its security review before it enters.
