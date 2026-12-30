---
name: plan-and-supervise
description: Use when writing or updating a release plan in docs/releases, when asked to "assess and plan the work left", when a feature enters a release's catalog or moves between the phases Discovery, Formulation, Automation, and Verification, when a decision is settled with themathmagician round by round, when an architecture brief of a feature is asked for or refined, or when supervising subagents that implement a release's tasks. Holds the spec-driven method, where plans live, how the plan stays current, how decisions and sign-offs run in chat, and how a subagent is briefed and checked. The archie-brief skill holds what a brief says.
---

# Plan and Supervise

themathmagician is the architect of record. Plans are read line by line, every decision is theirs, and a change
starts behind an explicit go. The plan in `docs/releases/` is the deliverable and the source-controlled state of the
project; the dialogue is how it gets right. CLAUDE.md holds the working agreement, the README what we build and how;
this skill holds how a release is planned and supervised.

## The method: spec driven, in Cucumber's BDD vocabulary

The method is Cucumber's three BDD practices (cucumber.io, Rose and Nagy's *The BDD Books*) and a verification,
over an executable spec: the tests that prove a feature's rules, at the levels of the release's `test-plan.md`,
which says which level is built. The Gherkin features are the spec of the levels that are not. A release groups
the features it releases, as many as themathmagician decides. Each phase has its skill and its file:

| Phase | Skill | File | Gate that closes it | Applies to |
|---|---|---|---|---|
| **Discovery** | `discovery` | `*discovery.md` | **Examples agreed** | one feature |
| **Formulation** | `formulation` | `*formulation.md` | **Spec signed** | one feature |
| **Automation** | `automation` | `*automation.md` | **Spec green** | one feature |
| **Verification** | `verification` | `*verification.md` | **In production** | the release |

- Each phase skill holds its quality checks. A gate runs in three steps: Claude runs the checks, presents the
  evidence in chat, and themathmagician signs off. Spec green alone is signed by a green build, as the `automation`
  skill says. A gate opens when every check passes; a failed check is presented as a finding.
- A feature moves through the phases on its own, so a release holds features in different phases. It ships its
  rows that are Spec green; the others move to the next release's catalog in their state, with their gate dates and
  their sections of the phase files, and the sync moves their cards to that release's milestone.
- Every task carries its phase and its owner. Owners follow CLAUDE.md: themathmagician writes the features, step
  bodies, drivers, unit tests, and production code; Claude writes the plumbing and the step skeletons, and reviews.
  In the plan, Claude's tasks carry the owner `pair`.
- A sign-off is themathmagician's yes in chat on the presented evidence. The dates in a plan are facts: the day a
  gate was signed, the day a file was written or updated.
- Each gate's evidence lives in the phase file the gate closes; the feature's row in the overview records the
  gate's date and links to it. Spec signed's evidence is the feature file, linked at the top of the feature's
  section in `*formulation.md`.
- A task names the test, the scenario, or the rule it turns green, linked to its file and line. The results are
  the runs of the branch's `cicd`, and the test line of `make check` on a machine. A report of the features comes
  with the level that plays them.
- A decision that shapes the architecture is a record of `docs/adr`, written with `archie adr add <title>` from the
  template of the folder and decided in a pull request, as the README says under Decision records. The plan refers
  to it as its heading has it, `ADR003: <title>`, see "ADR numbers are taken at write time".

## Where the plan lives

- `docs/releases/`, a folder per release, versions monotonic:

      release-<version>/              a release that is planned, and the current one, whose overview names its branch
      archived/release-<version>/     a release in production, trimmed to pointers

  Each folder holds the overview, `release-<version>.md`, headed `# Release <version>`, its `test-plan.md`, and a
  file per phase a feature of it has reached, `discovery.md`, `formulation.md`, `automation.md`, `verification.md`.
- The overview is the catalog, `| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |`: each
  feature with its state, Discovery, Formulation, Automation, Spec green, or Parked, and the date of each gate it
  passed, linked to its evidence; a feature's rules live in its map. Its header: **Version** | **Date** |
  **Updated** | **Branch**, the branch's one home; everything else says "the release's branch".
- A row's issue, where it has one, is linked in the Issue cell.
- The overview of a release names its branch when the branch starts. Once the release is in production, its folder
  moves to `archived/release-<version>/`, plain `mv`, themathmagician stages; `main` takes changes by pull request,
  so the move rides in the next release's first one. The order of that bookkeeping is the `verification` skill's. A feature the release does not ship moves
  to the next release's catalog first, in its state, with its gate dates and its sections of the phase files.
- A link into another release's folder is a link only when that folder is `archived/`, which never moves. A live
  release is named, `0.3.0, archie adr export`.
- A question in a map carries its facts and options, the drafted choice marked "as drawn"; its answer goes into the
  map with its date.
- A reference to a decided record is its heading, `ADR003: <title>`. A new record is proposed in the map by its
  title only; it gets its number when `archie adr add` writes it.
- Prose in the plan follows the `voice` skill; questions are the one place alternatives are written down.

## Naming and placement

- A feature, a rule, a task, and a brief are named by what they are: "archie confluence and jira, the push and pull workflow",
  "The tokens, read from `.archie`". The release version is the one number in a name.
- Work goes where themathmagician puts it, in their words: a feature, its release, and its version come from them. A
  split, a new release, or a new feature is theirs to name; a question in a map is the place to raise one.

## Keeping the plan current

- A change updates every document it makes stale, in the same change: the plan, the skills, `make help`, and the
  README lines, written in word for word once themathmagician agrees them.
- An implemented task shrinks to pointers: the files, classes, and tests that carry it, and its gate date. Snippets
  and run output leave the plan; git holds them.
- Open work keeps its detail: the questions with their facts, the findings still standing, the notes a later task
  needs.
- Detail that belongs to another feature moves to that feature's section in full, and the first place points there.

What a plan file reads like, and how it stays true to the code, is the `documentar` skill.

## Investigate before you claim

- Trace the code path and cite `file:line` for every statement about behaviour. Check every caller before saying
  something is or is not handled (`grep -rn`).
- Answer the question that was asked. When asked whether the existing design covers something, explain what it
  does, with the README section or ADR that designed it, and whether a gap exists; new guards or semantics are
  options themathmagician asks for.
- A fact from the docs is fetched, a fact from the code is read, a fact from a run is shown. A claim from memory or
  an earlier session is checked before it is presented.

## Tests

The levels of a test and their rules are the `testing` skill's, and the release's `test-plan.md` says which level
is built. A task names the scenario or test that proves it, and a new class comes with its `<Class>Test`.

## Architecture brief, presented for sign-off before anything with a design choice is built

What a brief holds, in which order, and for which areas is the `archie-brief` skill's, at a size and a detail. The yes on a
brief is the go; the rule in the map follows it, then the red test, then the code.

## Subagent brief, posted for approval before any agent starts

```
Task: <name, as automation.md names it>
Feature and rule: <links into its map and the overview>
Goal: <one sentence>
Files: create / modify / delete
Red first: <the scenario or test that fails before and passes after>
Ground rules: <each of the four of CLAUDE.md the task reaches, with the test that holds it>
Questions: <none | list>
Agent: <agent type>
themathmagician's actions: <a secret to set, a command to run, none>
```

Wait for the yes. Launch one agent per task with the brief, the phase skill, and the README sections it touches.

- The brief covers the ask: the smallest change that does what themathmagician asked. A wider idea is one optional
  line after the brief.
- A rule outside the brief, an ADR line, or a test asserting a new behaviour stops the agent: it goes to
  themathmagician as a decision, and the closing report names it. A record of `docs/adr` holds themathmagician's
  text, written after the yes on it.
- Source comments say what the code does, per the voice skill; dates, decisions, and sign-offs live in the plan.
- The report that closes a task assesses what was built against the brief and the spec, and names each deviation
  with the decision behind it.

## Supervising a task

1. The red run's output shown. 2. The green run's output shown. 3. `make build` green. 4. The diff reviewed against
the brief, the ground rules of the design, and the README standards, CLAUDE.md, Review protocol. 5. The plan
updated: the task to pointers, the evidence under its feature. 6. themathmagician stages and commits.

A finding in themathmagician's review reopens the same task, and is fixed and reported there.

## Hard rules

- CLAUDE.md, Security settings, holds for every agent: git is read-only, credentials stay with `make`, and
  themathmagician runs git writes. Agents prepare files and command lines.
- File changes go through Edit and Write; shell text tools read and search. Transient files go to the scratchpad.

## Sign-offs happen in chat

Anything that needs themathmagician's sign-off, a decision, a rule, a brief, a gate's evidence, is presented in the
conversation in full. The plan is the record.

## ADR numbers are taken at write time

A plan refers to a future record by its title. The number is the one `archie adr add` gives it, after the last
record of `docs/adr`, at the moment it is written.

## Settling a decision round by round

A clear instruction is acted on and reported. A round is for what themathmagician has not decided, settled in chat
one round at a time; the plan and the file follow the sign-off. What a ground rule of the design decides is
decided, `CLAUDE.md`, The ground rules of the design: it gets no round, and a gap against one is fixed.

- **One item per round.** One decision per message; a decision the answer raises goes into the next round.
- **Re-present the full change every round**, as themathmagician will read it in the file: a change to a file as the
  block it becomes, a decision as `a) … b) …`, each weighed by the measures of the archie-brief skill, the drafted
  choice marked "as drawn". A mid-round correction is applied to the block and the whole block shown again.
- **"I don't understand" asks for facts**: where the item comes from, why it matters, a concrete example, and a
  suggested solution. A comparison request gets the comparison, without steering. A decision themathmagician may
  have taken in another session or document is checked there first.
- **"Gibberish" falls back to the code.** The next answer quotes the class, the property, or the make target with
  `file:line`, names things by their names in the code, and drops paraphrase and metaphor. A briefing for a decision
  states the problem, the options weighed by the measures of the archie-brief skill, and what it blocks, in that
  order and compactly. What a change costs and when it is done are no part of it.
- **Sign-off semantics.** A briefing ends with the status in three labelled lists: **Running** (agents at work),
  **Next** (signed, waiting its turn), **Needs your decision** (briefed, unsigned). "y" signs the last presented
  block; "prepare", "go on", "continue" bring the next draft. After the yes: the plan, then the file, then a sweep of
  the documents for the words the round replaced.
- **Language.** themathmagician's words, precisely, and the voice skill's; terse chat without glyphs.

## What is open, at the end of a report

A reply is tweet size, about 280 characters, unless themathmagician asks for more. While something is open it
ends with up to three lists, last; an approval question comes after them, in a paragraph of its own, without
links.

| List | Holds | Heading |
|---|---|---|
| `M<n>` | what waits for themathmagician: a fact or a choice they have not given, a command only they run, a commit, a merge | `**M (5 of 12)**` |
| `O<n>` | what is open and nobody acts on | `**O (2 of 2)**` |
| `@O<n>` | what this session is doing | `**@O (1 of 1)**` |

- A list shows five items at most, the most urgent and blocking first; the heading counts what it shows and all
  that is open. The others are held back, not dropped.
- An item is written `- M221. <text>`: never `1. M221:`, a number twice, and never `- 1. <text>`, which renders
  as a nested letter.
- A number only grows. A new item takes the next number after the highest the session used; an item keeps its
  number until it is closed, and a closed number is not used again.
- An item is one decision: no letters under one number.
- An item stands alone: what it is about, what is there today, what it becomes, in plain words, with the
  command written out whole, ready to run. It never points at the text around it: no "see above", "as last
  suggested", "as before", a bare "close it?", or the number of another item in place of what that item says.
- What themathmagician already said is no `M`. An instruction is the go: it is done and reported. A choice their
  rules decide is made and reported in one line. An item answered y is not asked again.
- An item answered or done is said so once, in the reply that closes it, and leaves the list.
- "M3 done" or "M4: y" from themathmagician is the ack. Claude checks what an ack claims where it can, a file
  that is there, a run that is green, and says what it found.
- An item is listed until it is acked, answered, or withdrawn with a reason.
- What a standard decides is no open question: the README, CLAUDE.md, and the skills are read first, and a
  defect against them is fixed and named in the report.
- An item that is carried is read against the code and the log as they are: commits arrive from another
  machine, and what one answered leaves the list. A list is never summed up, as "the six stand".
- The tasks stand in the order they are done: the first is what is needed next, and a task never stands before
  one it depends on. What belongs in a commit, a file to generate, a run that the merge follows, stands before
  the commit and the merge, so no task is done twice.
