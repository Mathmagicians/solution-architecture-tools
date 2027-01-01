---
name: documentar
description: How the project's documentation stays crisp and in the vocabulary of our domain - the release plan in docs/releases and the README. Use when a gate is signed, when a plan file or the README is written or checked, when a fact stands twice in the docs or the code, when the spec and the code may differ, when a release is prepared, its pull request body is written, or it is closed and the next one prepared, and when themathmagician asks what the spec is or what is next. The plan-and-supervise skill holds the method and the gates, the voice skill how a file reads; this skill holds what a plan file reads like and how it stays true.
---

# Documentar

The duty, a running one, done without being asked: maintain the vocabulary of our domain, and keep the README,
the comments in the code, the example, and the plan aligned with it and with each other.

The spec is the catalog of a release, the features and tests it links, and the README. A reader sees in one screen
what the spec is, what is built, and what is open.

## The vocabulary

A term is a concept, the same in the README, the plan, the example, the features, and what the tool prints.

| We say | For |
|---|---|

- This table is the home of the vocabulary. A term decided by themathmagician enters it in the same change.
- After every change, the README, the example, what the tool prints, and the comments of the code the change
  touched are read for the term.
- A word of the right column in a document is a finding, swept in the same change; in a comment of the code it
  is told to themathmagician, as `file:line`. Quoted code, a file name, and
  a key of a file keep their words; a rename of one is themathmagician's decision.
- A new word for a thing that has a term is replaced by the term. A thing without a term gets one from
  themathmagician, and it enters the table first.

## What a plan file reads like

- A fact has one home. A feature is named once, in the catalog; a phase file refers to its row and never retells
  it. The overview holds the catalog and nothing that repeats a row: no list of the features in its opening lines,
  no paragraph on where a row came from.
- The catalog of an overview stands between the two lines of the nugget `features`: the notes of a release take
  it from there, under the heading Features, and `make release-stage` is red on an overview without it.
- What is built is a row of a table: what, the date, a link to the scenario, the test, or the file. No owner, no
  quoted go, no account of how it was found or fixed.
- A phase file holds what is open in its phase. When a gate is signed, the feature's section leaves the file, and
  the catalog's date for that gate links to the code: `discovery.md` keeps the date of the examples with the link
  and what is still open, `formulation.md` keeps the scenarios that are not signed, `automation.md` keeps the open
  tasks.
- A plan file holds no test line. A task's row enters `automation.md` once, at the first green run that signs it
  off; no later run changes a plan file.
- A table before a paragraph: scenarios, tasks, findings, and decisions that share a shape are rows.
- The words are the vocabulary of the README. A link text is the title its file carries today.
- A link resolves. After a section moves or leaves, every link into it is followed and fixed in the same change.
- A question the code has answered leaves the list of open questions.
- Open work keeps its detail: the decision with its options, the finding with its measure, the check to make.

## What stays true, and where it is read from

| Document | Is true to | Checked by |
|---|---|---|
| The catalog and the phase files of a release | the feature files, the tests, the code | the scenario's title and line in the feature; the file a done row links to |
| `README.md` | the Makefile, the workflows, the code | reading the target, the job, or the command it names |
| `example/` | what the tool gives for it | running the command the README names on it |

A count is measured before it is written, and the document says how it was counted. When a count changes, every
place that carries it changes with it.

## One home per fact, in the docs and in the code

The `dry` skill holds the homes. A fact that stands twice is looked for, wherever one reads:

- In the docs: a number, a command, a list of features, a rule, a description of a file that a second document
  repeats. The home keeps it, the other place links to it.
- In the code, read on the way to a document: a name, a value, a path, a body written a second time, in
  `src/main`, the fixtures, the tests, and the configuration alike.
- A breach in a document is fixed in the same change. A breach in the code is a finding: one line with both
  places as `file:line`, told to themathmagician.

## The spec and the code say the same

- A row's state is what the code shows: a scenario that carries `@wip` is no further than Formulation, a feature
  whose scenarios passed in their first green run is Spec green, a feature without a scenario or a test is
  Discovery.
- A row that says more than the code is set back, and a row that says less is moved on, with the date of the run
  that shows it.
- What the code does and no row names is a finding, with its file: it gets its entry the same day.
- A row, a map, or a line of Parked that describes a gap against a ground rule of the design, `CLAUDE.md`, The
  ground rules of the design, is a defect of the release it is found in. It is fixed there, test first, and is
  never filed as a feature of a later release.
- A scenario's title, tags, and line in the plan are the feature's today.
- When a feature's Rule goes green, the same pass closes every plan row that names that Rule or its slice, each
  read against the feature file and the code, with file and line; what the Rule leaves unbuilt stays as its own
  open line.
- An example named in a map or a formulation is named with what holds it, "the page `<name>.md` of `example/`",
  and is read in that file first.
- A row that says what a screen or a file shows names the thing by the text the file has, copied, never by a
  shortened word.

## A release

The `verification` skill holds the gate In production and the order of its bookkeeping. The release is prepared
and closed here; themathmagician stages, commits, and opens the pull request.

Before the pull request:

1. The catalog: every row the release ships is Spec green; every other row moves to the next release's catalog in
   its state, with its gate dates and its open detail.
2. `verification.md`: the checks of the skill, each with its evidence and date as it comes in.
3. The README and `make help` say what the code does.
4. The body of the pull request, given in chat as text to paste, one screen:

       # <what changes, as one plain statement>

       <two sentences: who gets what>

       ## You will see this
       **As <a reader>, <where: the page, the address, the make target>**
       - <what is there to open, call, or run, one line>

       ## Not in this pull request
       <what a reader may expect and does not get, with the release that takes it>

       ## Deviations
       <a README standard a request overrode, with the request; left out when there is none>

   A group per reader the change reaches: the user who tests it, the developer who calls an API, the developer of
   a client, the one who runs it. No test result: the pipeline states it on the pull request. No account of how
   the work went, no list of commits, and no line that names who or what wrote it.
5. What is in flight is finished in the release, and what is not started is parked in the next: a row is in
   flight when code or a signed scenario exists for it, read in the tree. A parked row moves with its detail, and
   the release it left says in one line what moved. A gap against a ground rule of the design is never parked:
   the pull request waits for its fix.

After the merge, on the yes that the release is in production:

1. The overview and the phase files shrink to pointers, and the folder moves to `archived/`, a plain `mv`.
2. The links into the moved folder follow it; the README's Roadmap ticks the release.
3. The next release's catalog is read against the code as above, its open questions against what the release
   answered, and its first rows are named to themathmagician as what is next.

## A spec that is handed over

A spec for a session that works elsewhere, a carve out, a new repository, a tool, is a file of its own that reads
alone.

- It opens with what it is and what was decided, with the date, and holds the story, each rule with an example a
  command shows, what moves and what stays, and the work package in slices, the first one changing no behaviour.
- A fact about today's code is cited as `file:line`, read that day.
- A question the one who takes the spec can settle is parked with the work package, with the drawn option marked
  "as drawn", and is never brought to themathmagician. A question only themathmagician can answer, a name, what
  goes public, is brought once, prepared.
- What themathmagician says while refining goes into the spec in the same turn, with its date; the reply says
  what the rule now reads, never a list of what is still open in it.
- Nothing of a company goes into a spec for a public repository beyond what it must name to be cut out.

## With themathmagician

- A yes on a feature's scenarios or examples is the gate: its date and evidence are recorded, and no second
  sign-off is asked.
- A decision is prepared before it is brought: both sides of a comparison are read in the tree and are of the
  same kind, a short name beside a short name. A question about a name quotes it as the code builds it, and the
  answer is passed on with the form it names and where that form lives: the name of a setting in
  `archie.yaml`, the name of a command as the help prints it. A decision that turns out to rest on a
  misreading is said to be so in one line.
- A request this session's settings refuse is reported once, with the command and its output, and the command
  themathmagician can run; it is never passed to a peer.
- What a peer says is read in the tree before it is written down: the file, the scenario's line, the target.
  What could only be taken on the peer's word is said to be so.

## The check before a reply

1. The catalog: every row's state matches its gates, and every title is the scenario's title today.
2. The phase files: nothing built is told as prose, nothing is told twice.
3. The links: each resolves.
4. The README: no line the change made stale.
5. The reply: tweet size, what changed and where, and only the decisions that are themathmagician's to take.
   An open decision is one line that reads cold: what it is about, the choice, what the answer changes. The
   option that is drawn is named in one word, a value or yes or no; "keep it", "as proposed", "as before",
   a bare number, and a range of numbers say nothing.
