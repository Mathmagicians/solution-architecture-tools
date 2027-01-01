---
name: archie-brief
description: An architecture brief of any area - a command line, a pipeline, a build, the classes of a feature, a format, test infrastructure - of a kind judged from the question, explanatory, exploratory, a choice, or a design, at a size from xs to xxl and a detail from 1 to 5. Use when the one who asks wants to know what something is or why, what is possible, which of two, or how something will be built, when a brief is refined after a steer, and before anything with a design choice is built. Called as /archie-brief [-s|--size xs|s|m|l|xl|xxl] [-d|--detail 1-5] <what is briefed>, and by the command archie brief. This skill holds what a brief says.
---

# Archie brief

A brief answers a question of architecture in facts: what is, what could be, which of two, or how it is built.
It is presented in chat, whole. It is no user manual and no change list: it says what happens to the states of
the area and where in the code. Three things shape it: its kind, its size, and its detail.

## Called as

```
/archie-brief [-s|--size xs|s|m|l|xl|xxl] [-d|--detail 1|2|3|4|5] <what is briefed>
```

- `-s` is `--size` and `-d` is `--detail`: `/archie-brief -s m -d 2 the pages of Confluence`.
- Without `--size`, it is `s`, and without `--detail`, `2`: the settings `brief.size` and `brief.detail` of
  `archie.yaml` name others.
- The command `archie brief` of the tool asks with the same words, without the slash:
  `archie-brief --size s --detail 2 the pages of Confluence`.
- The size says how much is said, the detail how deep. They are set apart: `--size xs --detail 5` is a tweet
  about a call of a library, `--size xl --detail 1` the model of every area the change touches, without a class
  name.
- A brief opens with its kind in one word, and its last line is `size: <size>, detail: <detail>`, so a steer
  names another: "a choice", "size l", "detail 4".

## The kind, judged from the question

No option names the kind: the question says it.

| Kind | The question | Heard as | Holds | Ends with |
|---|---|---|---|---|
| explanatory | what is, and why | "what is", "how does", "why", "what is the relation", "exactly what does it show" | the essence, the table of the area, how it works led by snippets, a run | nothing to decide; a defect found on the way is a finding in one line |
| exploratory | what could be | "what is possible", "let's talk about options", "can we", "how could" | the area as it is, the directions it can take, each with the fact that opens it, what was checked and what was not | the questions it opens |
| choice | which of them | "a or b", "which", "what is the difference", "does it belong", "should it" | the drivers, the alternatives weighed by the measures, what the choice blocks | the decision, which is the one's who asks |
| design | how it is built | "how will it be built", "brief it", "refine" | every part of a brief | the yes that is the go |

- A question is checked to be one before it is briefed. What the README, the plan, or a decision answers is
  given as the answer, with its source, and no alternative is drawn.
- An explanation opens with its verdict and its effect: whether the part stays, and what happens without it.
  What a source says stands under the answer, as its source, and never in its place.
- A choice opens with its drivers, on one example of the area: what each alternative builds, what it can break,
  and what it gives up.
- A choice that is not understood is told again as one case, step by step: who does what, on which machine,
  and what each alternative has them do there.
- An answer that is asked for names the option the one who uses the tool does least for, and says how a
  project beside this one solves the same, read in its files.
- A driver is a fact that bears on the choice, with its source: a standard of the README, a rule of the plan, what
  a library documents, what a user of the tool does. The measure it weighs on and its weight stand beside it.
- An alternative is named in the words of the area and stands as a whole: what it is, what it changes in the
  table of the area, its marks.
- A question that holds two kinds gets the one it needs first, and the brief says the other is not in it.
- A kind changes when the talk does: an explanation that ends in "so which" is followed by a choice.

What a size holds, by kind:

| Size | explanatory | exploratory | choice | design |
|---|---|---|---|---|
| `xs` | the answer, with its source | what is possible, and the one unknown | the choice, the driver that weighs most, what it blocks | what changes, where, the one question |
| `s` | the essence, and one table or one snippet | the directions, a line each | the drivers on one example, and the alternatives, a line each, with the measure they differ on | the essence, and the table or the snippet that carries it |
| `m` | the table of the area, and the snippets | the area as it is, the directions with their facts | the weight of each driver, and the table of the weighing | the table of the area, the snippets, the decisions |
| `l` | a run, end to end, and every source | what was checked for each direction, and what was not | what each alternative changes in the area | every part |
| `xl` | each area it touches | each area it touches | each area it touches, a weighing per area | every part, for each area, and a run for each case |
| `xxl` | an explainer artifact | an explainer artifact | an explainer artifact, the weighing drawn | an explainer artifact |

A size holds what the sizes under it hold. The detail means the same for every kind: what the brief speaks of,
from the model at 1 to the library at 5.

## The size, by the gravity of the task

| Size | Holds | As long as | The task |
|---|---|---|---|
| `xs` | all the information that drives the decision: what changes, where, and the one question | a tweet, about 280 characters | one part changes, and no choice is in it |
| `s` | the essence, and the one table or the one snippet that carries it | about ten lines | one part changes, with one choice |
| `m` | the essence, the table of the area, the snippets, the questions | a screen | a part is added to an area that is there |
| `l` | every part of a brief | its parts | the model of an area changes, or an area is new |
| `xl` | every part, for each area the change touches, and a run for each case | its parts | a change across areas: the command line, the pipeline, and a format at once |
| `xxl` | an explainer artifact: a page of its own, the area drawn, every part, kept and shared by its link | a page | a design people outside the pair read |

- Gravity is what a change can break and how hard it is to take back: the number of areas, a change of the
  model, a name that is released, a format that is kept in files, a release.
- Every size is complete at its size: `xs` leaves out parts, never a fact the decision needs. A larger size adds
  parts, never words.
- The parts a size leaves out are named in its last line, "not in this size: the run, the proof", so a steer asks
  for them.

## The detail, from the model to the library

| Detail | Speaks of | Names | For the pages of Confluence |
|---|---|---|---|
| 1 | the model: the states and what moves between them | no name of the code | a page has two sides, its file and Confluence; a pull brings, a push sends |
| 2 | the parts a caller sees: commands, subcommands, arguments, settings, jobs, targets | the grammar | `pull page <page id> [<file>]` |
| 3 | the classes and the files: what each knows, and who calls whom | classes, files | `Confluence` dispatches, `Pull` reads a page, `Plan` compares |
| 4 | the code: the signatures and the lines that carry the design | methods, constants, `file:line` | `Pull.markdown(String id, Path file)`, `Pull.java:50` |
| 5 | the library underneath: its API, what its documentation says it does, its version | the types of the library, the endpoints, the fields | `GET /wiki/api/v2/pages/{id}/attachments`, `HttpClient.Redirect.NORMAL` |

- A detail holds the ones above it only as far as it takes to place what it says: at 4, the model is one line,
  then the code.

## Every claim has its source

| A claim about | Carries its source at detail | The source |
|---|---|---|
| the internals: our code, the Makefile, a workflow, a setting, the plan | 3, 4, 5 | `file:line`, or the command that was run and what it printed |
| an external: a library, an API, a tool, a service, a standard | 1, 2, 3, 4, 5 | its documentation, by its address and the day it was read, or a run |

- At 1 and 2 a claim about the internals is read in the code before it is said, and stands without its
  reference.
- A claim about an external never stands on memory, at any detail and any size: an `xs` carries the address too.
- What was not read is marked "not checked", and what the documentation leaves out "not documented". Neither is
  written as a fact.

## Close to the code

- A brief covers what is specific to this project. Git, make, Gradle, and Java basics are known, and are not
  explained.
- The names are the names of the code, the Makefile, the workflow, and the API. No metaphor, no paraphrase, no
  picture from another domain.
- The words are the domain's and the area's own: a page is pulled or pushed, by its direction.
- A claim is read before it is said; where its source stands in the brief is the section Every claim has its
  source.

## The parts, in this order

A design holds every part. The other kinds hold the parts their row of the kinds names, in this order.

1. **The steer**, when the brief follows one: the steer in one line, and what it changed in the design.
2. **The essence**, in two or three sentences: the states the area has, what moves between them, and what the
   change adds to that. A reader who stops here knows the design.
3. **The whole area in one table**: every part of it, the ones that are there and the new, a row each, in the
   words of the area: what it takes, what it changes, what it does. What is new or changed is marked.
4. **How it is built**, led by snippets: the few lines that carry the design, in the names of the code, the
   Makefile, or the workflow, then what is reused, what changes in a part that is there, and the rule that
   changes with it.
5. **A run, end to end**: the area in use from its first step to its last, in order, each step with what it
   gives.
6. **The proof**: the tests, red first, with the seam they play on; for plumbing the target or the run that
   shows it; and what stays unproven.
7. **The decisions**, each with its options weighed, as the section Weighing a decision says, and the option the
   snippets are drawn with marked "as drawn".
8. **What it blocks, and what it depends on**, each with its source. At every size, the `xs` included.

## Weighing a decision

A decision is weighed in facts and weights, and it is the one's who asks. The option the drivers point to is
named, in one line under them, when the one who asks asks for an answer. A brief holds no other opinion: no
"I would", no "better", and no word on when a thing is done.

| Measure | Asks |
|---|---|
| availability | does it run when it is needed: without the network, without a site, without a program that may be missing |
| reliability | does a run give the same result twice, and does a failure leave the states whole |
| security | what it reads, what it sends, and to whom; what a token may do |
| consistency | one word and one shape for one thing, across the areas |
| testability | is there a seam, and at which level is it proven |
| modifiability | how many parts know of it, and what a change of it touches |
| operability | what a user sees when it fails, and what the pipeline shows |
| portability | the machines and the shells it runs on, and what it needs installed |
| performance | the calls to a site, the builds, the time of a run |

- A brief weighs by the measures the decision bears on, three to five, and names the ones it leaves out.
- Each measure has its weight in the area, high, medium, or low, from a fact that is cited: a standard of the
  README, a rule of the plan, what the area is used for.
- Each option has its mark per measure, `++`, `+`, `0`, `-`, `--`, with the fact behind it in the cell. A mark
  without a fact is left out.
- What a change costs, the lines, the hours, the files, is no measure and stands nowhere in a brief.

```
| Measure, weight        | a) <option>             | b) <option>, as drawn    |
|---|---|---|
| availability, high     | -  needs the site       | ++ reads the files only  |
| testability, medium    | 0  on the site only     | +  a stand-in of `Site`  |
```

## Blocks and depends on

- **Blocks**: what cannot go on until this is decided or built: a task, a gate, a release, a repository that
  waits. Each with its source, a row of the plan, a rule, a run.
- **Depends on**: what has to be there before this can be built or proven.
- Something important that is blocked stands in the first lines of the brief, under the essence.
- That is all a brief says of order. When a thing is done is for the one who asks to say.

## An area and its parts

The same parts hold for every area. What they are made of differs:

| Area | Its states | What moves between them | A row of the table | The run, end to end |
|---|---|---|---|---|
| a command line | the files, the site, what the last run kept | the verbs | a command: reads, writes, does | the commands a user types, each with what it prints |
| a pipeline | the commit, the tag, the build, the release, the site | the jobs and their steps | a job or a target: takes, produces, publishes | one commit from the push to what is published |
| a build | the sources, what is generated, the artifacts | the targets and the tasks | a target: from, to, when it runs | `make` from a clean checkout to the artifact |
| the classes of a feature | what each class knows | the calls | a class: knows, does, called by | one call through the classes |
| a format: settings, a header, a file kept | the keys | who writes and who reads | a key: written by, read by, its default | a file from written to read |
| test infrastructure | the fixture, the stand-in, the report | the runner | a level: proves, plays on, runs in | a test from red to the test line |

## What makes a brief right

- **The model of the area comes first.** A change is fitted to the model the area has before it adds to it: a
  verb that is there, a job that is there, a state that lives in a file. A new part, a command, a flag, a job, a
  class, a setting, is the last choice, and the brief says why no part that is there carries it.
- **Complete.** The table lists every part and every form it is called in, a row per form, and nothing is left
  to "and so on". For a command line that is the whole grammar: each verb, each subcommand of it, and each
  pattern of its arguments and options. A form the table leaves out is a form the design did not think about.
- **Simple and consistent.** One way to do one thing, one word for one thing. The parts at one level are of one
  kind, and two areas that do the same read alike: the same word, the same shape, the same order.
- **Every case of the pattern.** A brief covers each place its change touches, found by a search, and an area
  that does the same follows in the same brief.
- **The one who calls comes before the insides.** What a call, a push, or a run does is said before the classes
  and the steps that do it.
- **A baseline is a capability.** What is taken over from a script or another repository is what its workflow
  can do, never its parts one for one.
- **One thing is pushed through.** Where a brief has a flow, it names what passes through it, a page, a build,
  a record, and each step takes that from the step before. A step that makes its own is a finding.

## How it runs

- A steer gets the brief again, whole at its size, opened by the steer. A part the steer did not touch stays
  word for word.
- A brief is a proposal. The yes on it is the go; until then nothing is written.
- After the yes: the rule in the plan first, then the test that is red, then the code, then the documents that
  name what changed.
- What is open, the questions and the tasks, stands under the brief, and the line of the size and the detail
  is the last.
