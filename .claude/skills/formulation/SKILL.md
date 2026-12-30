---
name: formulation
description: The Formulation phase of the spec-driven method. An agreed feature's examples become Gherkin scenarios and architecture rules, with step skeletons throwing PendingException, listed per feature in a release's formulation.md, and the gate Spec signed moves the feature on to Automation. Use when scenarios or architecture rules are written for an agreed feature, when step skeletons are generated, and before presenting a feature for Spec signed.
---

# Formulation

Formulation turns a feature's examples into executable spec: Gherkin scenarios and architecture rules. Its file is
the release folder's `*formulation.md`. The gate that closes it is **Spec signed**, one feature at a time. The
method, the folders, and the other phases are in `plan-and-supervise`.

## The spec

- Scenarios follow these rules: one capability per feature, in domain language, as the `voice` skill says;
  `Given` sets up state, `When` is one action, `Then` asserts an observable outcome; up to three `And`
  per keyword; `Scenario Outline` for variations of one behaviour. An existing step is found before a new one is
  written.
- An architecture rule is a test that holds the sources to a decision record or a standard, as `DryTest` holds
  them to one home per fact by playing `archie lint` on the repository. The plan names the rule beside the
  record it holds.
- themathmagician writes the scenarios and the rules; Claude reviews them for language and structure and writes the
  step skeletons, each throwing `PendingException` (CLAUDE.md, Roles).
- A check played by hand is a scenario tagged `@manual` and gets no step skeletons; a scenario that is being
  written is tagged `@wip`, which the test line of `CLAUDE.md` counts. The feature files live in
  `src/test/resources/features/`, a folder that comes with the first feature: the level that plays them is not
  built, the release's `test-plan.md`, The levels.
- `*formulation.md` opens each feature's section with the link to its feature file, `@manual` or with its steps
  pending, so the card carries it, then lists the tasks: the architecture rules, the skeletons, each with its owner
  and done-when. The scenarios live in the feature files, linked by file and line.

## Gate: Spec signed

The gate closes Formulation for one feature, in three steps: Claude runs the checks, presents the evidence in chat,
and themathmagician signs off.

| Check | How |
|---|---|
| The spec is a feature file, linked from the feature's section | the file exists, `@manual` or with its steps' skeletons, and `*formulation.md` opens the section with its link, so the card carries it |
| Each example of the map is a scenario | the feature file read against the map |
| Each ground rule of the design the feature reaches has its scenario or its test | `CLAUDE.md`, The ground rules of the design, read against the spec: the round trip, the file of the release before, each form of a command, and its help |
| Each new step is defined, a skeleton throwing `PendingException` | the run of the features finds every step defined; it is not built, the release's `test-plan.md` |
| The new scenarios and architecture rules run red for the reason they name; the existing ones stay green | the output of `make check` for a rule that is a test of the build; the run of the features is not built; a `@manual` scenario has no run |
| Each decision record the feature raised has the rule that holds it in the spec, or is marked review | the record in `docs/adr`, and the rule the plan names beside it |
| The features follow the rules of The spec | review against them |

Evidence presented: the scenarios and rules, linked to file and line, and the red run's output. `*formulation.md`
records the evidence under the feature. On the yes, the feature's row records the date in its Spec signed cell,
linked to that evidence, and its State becomes Automation.
