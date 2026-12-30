---
name: archie-dry
description: Every fact has one home, and everything else refers to it by name - a value, a string, a path, a rule, a step, a document. Use before adding, reviewing, or documenting anything, when a string, a number, or a path is typed a second time, when a test names what the code names, and when deciding where a fact belongs.
---

# DRY, one place to rule them all

Every fact has one home. Everything else refers to it by name, never by copy. A second copy of the same knowledge
is the trigger to extract, and the question before writing anything is: where does this already live?

A fact that is someone else's has its home with them: we refer to it by a pinned version and never copy it.

## A string has a name

A string, a number, and a path are facts. One typed inline is a copy waiting to drift: it is a defect, fixed
in the change that finds it, and never an open question.

- What stands in the code and in its test is a constant of the code, and the test refers to it: a test never
  retypes a name, a path, a message, or a line the code prints.
- A copy in a fixture is a copy. Where a test needs what the code keeps to itself, the constant is opened to
  the test.
- What stands more than twice is a constant, with a name that says what it is.
- A word that is two facts has two names: the folder `build` and the command `build` are not one constant.
- What repeats with one part that changes is a format with a name, `"docs/%s/README.md"`, and each place fills
  it in.
- A value a test invents, a title, a text, a name of a file, is named once, in a factory of the tests. A test
  class holds no constant of its own.
- An annotation takes the constant too: a list of cases names what the code names.
- A test builds what it needs with a builder or a factory, in the words the code reads it by: a file, an
  answer of a site, a line a command prints. It takes the builder and the value of the code where the code has
  one, and a factory of the tests where it has none. A text typed by hand in a test is a factory that is
  missing.
- What a test proves stays typed, once, on the side of the test: the text another program gets, a format, a
  command line, stands in a fixture, and is never built by the code it proves.
- A file that is touched is fixed as a whole: every literal in it that breaks these rules, in the same
  change.

## The homes

A repository lists the homes of its facts in one table, where its team reads first: the fact, its one home, and
who refers to it. A fact without a row gets one when its home is decided.

## Unavoidable copies

Across languages and tools a copy cannot be a reference. The copy names its source in a comment, and a test
proves it has not drifted.

## DRY reads before it writes

- Search for the pattern before declaring it new.
- Search for a step, a fixture, or a helper that is there before writing one.
- The constant that prints a line before a test retypes it: the pattern is built from the message, and read by
  the first and the last group, so a placeholder added in the middle changes nothing.
- A rule in the README before a rule in a comment, a comment before a rule in the chat.

## The documents follow the code, unasked

A change that makes a document say what is no longer so changes the document in the same change: the README's
commands and tables, a command's help, the comments of the build, the plan, a skill. It is never an open
question and never a task handed back; the report names the lines that changed.

## DRY shapes the architecture

A rule lives in one class, and a command calls it. Duplication across two commands is a missing class they
share.
