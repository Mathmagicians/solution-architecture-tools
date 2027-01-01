---
name: software-factory
description: The line a change moves down, from a rule of the plan to a release that runs, and the gate it passes at each station - Examples agreed, Spec signed, Spec green, In production, and the done gate every piece of work passes before it is reported. Use before the word done, fixed, ready, works, or green is written, in a reply, a plan file, or a message to a peer, when a task, a fix, a refactor, a plumbing step, a document, or a skill is finished, when a defect is found, before a finding is listed, before a sweep starts, when a gate is presented, signed, moved, or skipped, when a peer or a subagent reports done, when a run turns red, when a change touches what a file of a page or an issue holds, what a pull reads, or what a push writes, and when a change adds or changes a command, an argument, a flag, a line a command prints, or its help. The plan-and-supervise skill holds the method, each phase skill the checks of its gate, the review-standard skill the review; this skill holds that nothing passes a gate without the evidence of a run, and how a change is held to the four ground rules of the design, the round trip, break nothing, the grammar, and the help.
---

# Software factory

A change moves down one line, from a rule of the plan to a release that runs. Each station ends in a gate, and a
gate is passed with the evidence of a run, or it is not passed. Work is reported as done after its gate, never
before it: a done that is not done is found by themathmagician, later, and costs a second round.

## The line

| Station | Takes | Its gate | The checks of the gate | Signs |
|---|---|---|---|---|
| Discovery | a feature of the catalog | **Examples agreed** | the `discovery` skill | themathmagician |
| Formulation | the examples that are agreed | **Spec signed** | the `formulation` skill | themathmagician |
| Automation | the spec that is signed | **Spec green** | the `automation` skill | a green build |
| Verification | the features that are Spec green | **In production** | the `verification` skill | themathmagician |
| any piece of work, at every station | a go, the `sign-off` skill | **Done** | this skill, The done gate | the one who built it, with the evidence |

- A station takes what passed the gate before it, and nothing else: no code for a rule the plan does not hold, no
  scenario for an example that is not agreed, no release with a row that is not Spec green.
- The order inside a station is the plan's: the rule in the plan, then the test that is red, then the code, then
  the documents that name what changed.
- A gate is moved, skipped, or waived by themathmagician only, in their words. The waiver is written where the
  evidence of the gate would stand, with its date, and in the description of the pull request.
- A gate is passed for the tree it was run on. A change after the run makes its evidence stale, and the checks
  the change reaches run again.

## A gate of the spec

- A gate is presented whole: every check of its phase skill, a line each, with its evidence, passed or failed. A
  check without evidence is failed.
- The evidence is of now: the output of a command that was run on the tree as it stands, by its commit. What a
  peer said, what an earlier session saw, and what the code looks like it does are pointers to run, never
  evidence.
- A failed check is a finding, and the gate stays closed. There is no gate passed with remarks.
- The yes is themathmagician's, in chat, on the evidence presented. The catalog gets its date once, linked to
  the evidence, in the turn of the yes. Spec green has no yes: a green build signs it, as the `automation` skill
  says, and the catalog gets its date in the turn of that run.
- A change to what a gate covered, a rule after Examples agreed, a scenario after Spec signed, is presented
  again at that gate for the part that changed.

## The done gate

Every piece of work passes it before it is reported: a task of a feature, a fix, a refactor, a plumbing step, a
document, a skill. A check that does not apply is named as such in the report, never left out.

| Check | Passed when | Its evidence | Its home |
|---|---|---|---|
| The go | the change was asked for, in themathmagician's words | their words | the `sign-off` skill |
| The shape | a part that gets a new shape, a class, a fixture, a format, a target, has its brief and its yes before it is built | the brief, and the yes | the `archie-brief` skill |
| The rule | a behaviour stands in the plan before its code | the entry of the plan | the `plan-and-supervise` and `orchestrator` skills |
| Test first | each behaviour has a test that was red for the reason the behaviour was missing, and is green | the test, by its name | the `testing` skill |
| The ground rules | the change holds each of the four rules of the design it reaches: every row of The round trip, every row of The command line, and the tests of the release before, green and unchanged | the test of each row, by its name, and for a rule the change does not reach, the line that says so | `CLAUDE.md`, The ground rules of the design; this skill, The round trip and The command line |
| The decision records | each record of `docs/adr` the change reaches was read before the change was drawn, and the change holds its decision: a job, a step, or a release target ADR003, The pipeline; an external, a version, an image ADR003; what starts Docker ADR003 and ADR004; a command, a flag, a help ADR002; the stack and make ADR001. A change that cannot hold a record stops: the record is changed first, on its own go, and decided again | per record, the line of its decision the change holds, with the file that holds it; for a record the change does not reach, the line that says so | `docs/adr`, listed by `archie adr list`; the constitution, ADR000 |
| The build | `make check` on the tree as it is: the format, a compile without a warning, the unit tests, the jar | the test line | `CLAUDE.md`, The test line |
| The standards | every file the change touches holds the `archie-dry`, `testing`, `code-comments`, and `voice` skills, as a whole, and the diff has no finding above Minor | "no findings", or each finding with its fix | the `review-standard` skill |
| The kind | the defect the work fixes is gone from the whole tree, and so is each defect a check found on the way | the search, as the command that was run, and what it printed | this skill, A defect and its kind |
| The documents | the README, the help of a command, the `##` of the Makefile, the plan, and the skills say what the code does, searched for the words the change replaced | the lines that changed | the `archie-dry` and `documentar` skills |
| The plumbing ran | a make target by its run, a workflow by its run on a pushed branch | the run | `CLAUDE.md`, Pairing protocol |
| The externals | each entered on a go on its name, with its review | the go, and the review | `CLAUDE.md`, Pairing protocol |
| Nothing of a company | the diff holds none | the diff, read | `CLAUDE.md`, Nothing of a company |

- The checks run in this order, and a failed one stops the rest: a build that is red is not reviewed.
- The standards are checked by reading every changed file in full, and by the search the `review-standard` skill
  names. A look at the diff alone misses the copy in the file next to it.
- What a check found is fixed before the gate, unasked, in the change and beside it: A defect and its kind.
- A record is a decision that was taken, so it is read first and never rediscovered: a design that a record
  already left behind, one job that builds and releases, a container that plays as root, is a defect of the
  change that drew it. Work that breaks a record is reported as written, with the record it breaks, and never as
  done.

## The round trip

`archie confluence` and `archie jira` keep a page and an issue in two places, and their design is the first
two ground rules of `CLAUDE.md`, The ground rules of the design: a round trip changes nothing, and nothing
breaks and nothing is lost. Every change to what a file holds, what a pull reads, or what a push writes is held
to the rows below, in its map before it is built and by a test before it is reported. The README, Confluence,
says the rule as its user reads it.

| The file | Its page | Holds |
|---|---|---|
| holds what the change brings | holds it too, and nobody edited | a pull gives the file back character by character, and a push writes no version |
| is of the release before, and holds none of it | holds it | `status` and `diff` have no line, a pull leaves no mark, and a push takes nothing off the page |
| is of the release before, another line changed | holds it | a push writes that line, and the rest stays as Confluence holds it |
| is of the release before, the words around it changed | holds it | it stays in the element written in its place, or the push is refused and names it |
| is of the release before | was edited by a colleague where it stands | a pull brings the edit with it, and leaves no mark |
| had it taken out | holds it | what the map says, as a rule with its example |

- The file of the release before is the case a change breaks: a pull that reads more reads from the page what no
  file holds yet. Its rows are examples of the map, the `discovery` skill, and cases of `RoundTripTest`,
  `KeptTest`, and `PlanTest`, red before the code.
- The rows are played through each command that reads both places: `status`, `diff`, `pull`, and `push`.
- What a file cannot hold stays on the page. Where its element is written, it is carried to the element written
  in its place, as a comment is, `Kept.carried`, or the push is refused. It is never dropped without a line.
- A row that does not hold is a defect, fixed as its kind. A row that cannot hold is a question of the map, with
  its facts, before the code is written.

## The command line

A command is held to the last two ground rules of `CLAUDE.md`, The ground rules of the design: it reads as
`git` and `gh` read, and its help says what it takes. The record `docs/adr/adr002-a-full-command-line-unix-style.md`
holds the grammar; the rows below are what a change is played against, each by a test that was red.

| A change | Holds |
|---|---|
| adds or changes a form of a command | the help of the command lists the form, and the usage a refusal answers with is the forms of the help, `ArchieTest`; the README's list of commands and its section say it |
| adds a sign or a line a command prints | the help says what it means, `PlanTest`, and so does the README's table of the letters |
| takes an argument, a file, or what stands after `--` | one that names nothing is refused with the usage, before an account is asked and before anything is written: it is never taken as everything |
| adds a command to an area | it reads as the same command of the other areas, the same word, the same order, the same sign: `list` of the records, of the decks, and of the pages |
| is refused | it names the file, the setting, or the argument, and what to do, and it ends as the record says, with 1, or with 2 for what it does not know |
| writes | `status` prints the line first and writes nothing, and what the write set, a command reads back |

- The forms are played from the fresh jar after the tests: `archie <command> --help`, and each form the change
  added, as a user types it.
- A form the help does not list is a form the design did not think about: it is a defect, never a line of a
  later release.

## A defect and its kind

A defect against a standard is never a finding to list: a gap against a ground rule of the design, a text
typed a second time, a value a test types, a behaviour without its test, a document that says what is no longer
so. It is fixed in the change that finds it,
wherever it stands, and the report names what changed in a file themathmagician owns.

- A defect is fixed as its kind. One place of it is a pointer: the search that finds every place is written
  first, and run on the whole tree, the code, the tests, the fixtures, and the documents.
- The search is the test of the fix. Red first: it prints the places, and they are the work. Green after: it
  prints nothing.
- What the search still prints stays by a rule of a standard, and each place is named with its rule: the name
  of a case, a form a test proves, a word that is two facts. A place without its rule is work that is left.
- The report carries the search and what it printed. A kind without its search is not done.
- A check of the build is written in the language of the build, Java, as a test `make check` runs. No script
  of a second language is added for it. A check an architect would run on a code base is a command of the tool,
  and the repository runs it on itself: one home per fact is `archie lint`, which `DryTest` plays on the repository.
- A sweep is sized by its search before the first edit. Where the places need a shape that is not there, a
  builder, a class they share, the shape is briefed first, the done gate, The shape: a home made up place by
  place is a second defect.
- Only a choice of design waits: where no standard says which of two fixes is right, the work is blocked, with
  the options and the fact behind each, and what does not depend on the choice is finished first.
- A place of a kind that turns up after the kind was reported done opens the kind again, under its first
  number, and the search is sharpened until it finds that place.

## The words of a report

| The work | Is reported as |
|---|---|
| passed the done gate | done, with the test line and what each check showed |
| is written, and a check has not run | written, not run: the check, and who runs it |
| has a check that failed | red: the cause in words, and what is done about it |
| has a place of its kind that is left, or a part that is not built | not done: what its search still prints, by file, and what it waits on |
| waits on a command that was refused, or on a decision | blocked: the command with its output, or the decision |
| works, and no test reaches it | unproven: what, and why no seam reaches it |

- The words done, fixed, ready, works, and green stand for a gate that was passed. No "should work", no "should
  pass", no "mostly", no "partly", no "largely": a check ran, or it did not, and a search prints nothing, or it
  prints what is left.
- Done is said of a kind, never of the places that were reached: a number of a finding is closed when its
  search is empty.
- A report that lists a defect against a standard among its findings reports work that is not done.
- A report says what it did not check, in a line of its own.
- A count is from a run and stands in the test line, nowhere else.

## The line stops

A red run, a gap against a ground rule of the design, a finding above Minor, a defect against a standard that
is listed, asked, or parked in place of fixed, a search of a
kind that still prints a place without its rule, a behaviour without its rule or its test, a document that says
what is no longer so, an external without its go, and a command that was refused stop the line.

- The stop is reported first, with its run, before anything else is said.
- Nothing is built on a stopped line: the next work is what starts it again.
- A stop is never worked around: a test is not loosened, skipped, or deleted to turn a run green, a check is not
  left out of a report, and an error is no reason to change the architecture, `CLAUDE.md`, Pairing protocol.

## A peer's done

The done of a peer and of a subagent passes the same gate, held by the session that reports it on.

- The peer is asked for its test line. A count in its prose is never copied.
- Its diff is read against its brief, the `plan-and-supervise` skill, Supervising a task, and the tree is the
  fact, the `orchestrator` skill.
- What the session did not run itself is reported as the peer's, with the peer's name.
