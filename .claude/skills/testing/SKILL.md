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

## The levels

| Level | Proves | Runs in |
|---|---|---|
| lint | what the source states: a reference resolves, the format | the compiler, Spotless, in `make check` |
| unit | what a class does with its input, its neighbours faked | `make check` |
| e2e | the tool against Atlassian itself, the features played on the test site | `make e2e` |

The release's `test-plan.md` holds the levels of a release in full, the parity with the scripts included.

## Every test has a reason

The reason is the behaviour that breaks unseen when the test is gone. The test's name states it, in the domain's
words. A test without a reason is deleted:

- a constant compared with a constant, or with its own literal
- a record, a getter, or a default read back as it was built
- the language, or a library, doing what it documents

## The lowest level

- A behaviour is proven once. A level above proves what the level below cannot see: a scenario what needs the
  universe, a unit test what one class does with its input.
- A reference in place of a copy is proven by the compiler and has no test.
- A behaviour several classes share is proven where it lives; the classes that call it carry no test of it.
- A copy across builds is proven at the lowest level where the copy and its source both run: a scenario that
  writes with one and reads with the other.

## In review

The `review-standard` skill checks every change against this skill and ranks what it finds.
