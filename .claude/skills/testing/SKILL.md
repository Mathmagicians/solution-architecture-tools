---
name: testing
description: No code before its test. Every test has a reason, and a behaviour is proven once, at the lowest level that can prove it - lint, unit, component, e2e. Use before writing code that adds or changes a behaviour, before writing, reviewing, moving, or deleting a test, a step, or a scenario, and when deciding at which level a behaviour is proven.
---

# Testing

Every test has a reason, and a behaviour is proven once, at the lowest level that can prove it.

## Test first

No code before its test. A behaviour starts as a test that fails for the reason the behaviour is missing, and the
code that follows is what turns it green.

- The red run is shown before the code is written, the green run after it.
- A refactor changes no behaviour and runs on the tests that are there. A behaviour it adds on the way, a refusal,
  a new answer, a changed default, is a behaviour: its test comes first, in its own step.
- A report names each behaviour a change added with the test that proves it. A behaviour without a test is not
  done.
- A row of the plan that says `no test` is a row that is not done, whatever the command does at a terminal. A
  play at a terminal shows a behaviour once; only a test keeps it.
- Code that was written without its test gets the test before anything else is built on it. A test that is red
  on it is a finding, with the run.
- A ground rule of the design, `CLAUDE.md`, The ground rules of the design, is a behaviour of every feature it
  reaches, and has its test there: the round trip and the file of the release before in `RoundTripTest`,
  `KeptTest`, and `PlanTest`, a form of a command, its refusal, and its help in `ArchieTest`. A test of the
  release before that a change has to edit to stay green is a file of the release before that breaks.

## The levels

| Level | Proves | Runs in |
|---|---|---|
| lint | what the source states: a reference resolves, the format | the compiler, Spotless, in `make check` |
| unit | what a class does with its input, its neighbours faked | `make check` |
| component | the command line as a user runs it, Atlassian a stand-in | not built: no target runs it |
| e2e | the tool against Atlassian itself, the features played on the test site | not built: no target runs it |

The release's `test-plan.md` holds the levels of a release in full, the parity with the scripts included, and
says which level is built. A level that is not built has no run to report.

## Every test has a reason

The reason is the behaviour that breaks unseen when the test is gone. The test's name states it, in the domain's
words. A test without a reason is deleted:

- a constant compared with a constant, or with its own literal
- a record, a getter, or a default read back as it was built
- the language, or a library, doing what it documents

## Dry and parameterized

- A behaviour with several inputs is one parameterized test. A case is a line of its source: the rule it proves
  first, in the domain's words, then its input and what is expected.
- Each case proves something new: a branch, a refusal, an edge no other case reaches. A case that passes for the
  reason another one does is deleted.
- What tests share has one home: a fixture, a helper, a constant of the code. The state a class of tests starts
  from is written once, and a case says only what differs from it.
- What a test needs, it takes in this order: a builder or a value of the source code, where the code has one;
  else a builder or a factory of the tests, a fixture, written where it is missing. A text typed by hand in a
  test is the last of the three, and it is a defect.
- A test names nothing the code names. A path, a key of a header, a message, a format, a colour is the constant
  of the code, opened to the package where it was private: `Issues.NO_TYPE.formatted(...)`, never its words
  typed again.
- A value a test invents, a title, a text, a name of a file, a person, comes from a fixture too, named once
  there. A test class holds no constant of its own.
- Markup is built, never typed: a file by `FileFixtures` and `NuggetFixtures`, the settings by
  `SettingsFixtures`, a person's `.archie` by `AccountFixtures`, the JSON of a site by `JsonFixtures`, the
  storage format by `ConfluenceFixtures` and `StorageFixtures`. A string with a marker, a header, a tag, or an
  escaped quote in a test is a finding.
- The invented team has one home a kind: its people and its two sets in `Gnomes`, its site, its pages, and its
  issues in `Trench`, the record a deck takes a nugget of in `Burrow`. The name of a parameterized case is of
  `Cases`.
- A thing of the team is one object with its parts, built by the builder of its kind: a person a `Gnome` of
  `Gnomes`, a page a `Page` and a drawing a `Drawing` of `Trench`, a record a `Decision` of `AdrFixtures`, an
  issue an `Issue` of `IssueFixtures`, a deck a `Deck` of `Burrow`. A case starts from the object, says what
  differs, `LADDER.atTheTop()`, and reads what it asserts from what it built, `HAT.title()`.
- A line break is `FileFixtures.LINE_BREAK`, and lines are joined by `FileFixtures.file` and `text`: the root
  fixtures' `lines` call them.
- A form a test proves is typed once, as the data of its case, and its comment says so: the comment each kind
  of file marks a nugget with, the lines the two wrapper scripts share, the greeting of the logo.
- What another program gets is typed once, in the fixture of its command: what Docker is asked for the decks in
  `SlidevFixtures`, and for Kroki in `DiagramsFixtures`.
- What the code spells inline, with no constant to refer to, is built in one fixture, and named as a finding.
- A class that talks to a site is proven on `StandInSite`, the site a test stands in for: the test gives the
  answers, and asserts what was asked, sent, and attached. Nothing is called, and no token is read.
- What a seam does not reach is named in the report as unproven, with the reason: a command that builds its
  own site, a wait on a queue.

## The lowest level

- A behaviour is proven once. A level above proves what the level below cannot see: a scenario what needs the
  universe, a unit test what one class does with its input.
- A reference in place of a copy is proven by the compiler and has no test.
- A behaviour several classes share is proven where it lives; the classes that call it carry no test of it.
- A copy across builds is proven at the lowest level where the copy and its source both run: a scenario that
  writes with one and reads with the other.

## In review

The `review-standard` skill checks every change against this skill and ranks what it finds.
