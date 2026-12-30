---
name: automation
description: The Automation phase of the spec-driven method. Step bodies, drivers, unit tests, production code, and plumbing turn a signed feature's spec green, listed as tasks per feature in a release's automation.md, and the gate Spec green, with ADR compliance, moves the feature on to Verification. Use when planning or doing a feature's implementation tasks and before presenting a feature for Spec green.
---

# Automation

Automation makes a signed feature's spec pass. Its file is the release folder's `*automation.md`. The gate that
closes it is **Spec green**, one feature at a time. The method, the folders, and the other phases are in
`plan-and-supervise`.

## The tasks

- A task names its owner, themathmagician or `pair`, and the scenario or rule it turns green.
- Owners follow CLAUDE.md, Roles: themathmagician writes the step bodies, drivers, unit tests, and production code;
  `pair` writes the plumbing: build, make, workflows, test infrastructure.
- Each change starts on a go and goes in as one Edit at a time (CLAUDE.md, Pairing protocol). A new class comes with
  its `<Class>Test`.
- Something external, a dependency, an image, a plugin, an Action, enters on a go on its name and origin.
- `*automation.md` carries a task's core snippets while the task is open. An implemented task shrinks to pointers:
  the files and tests that carry it.

## Gate: Spec green

The gate closes Automation for one feature, and a green build signs it: a feature is Spec green on the day the
checks below pass in one run of `make check`. Claude runs them and reports the test line, and no sign-off is asked.

| Check | How |
|---|---|
| The feature's scenarios pass, and its `@manual` checks are played | the run of the features, which is not built: the release's `test-plan.md`; for `@manual`, what themathmagician saw, with its date |
| The feature's unit tests pass | the output of `make check` |
| The feature holds the four ground rules of the design, `CLAUDE.md` | the done gate of the `software-factory` skill, The ground rules: the test of each row, by its name, red before the code; the tests of the release before are green and unchanged |
| Each decided record the feature touches is complied with | its enforcing rule passes, or review cites `file:line`; the row in `*verification.md`'s ADR compliance table |
| The build is clean | `make build` green: zero warnings under `-Xlint:all -Werror`, `spotlessCheck` |

The evidence is the test line of that run, the `@manual` checks, and the ADR compliance rows. `*automation.md`
records it under the feature. In the turn of the green run, the feature's row records the date in its Spec green
cell, with the tests that prove it, and its State becomes Spec green.
