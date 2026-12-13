---
name: archie-adr-summary
description: One sentence that says what changed in an architecture decision record, read from the git diff of the record. Use when a record that was decided is updated and its changelog needs the summary, and by the command archie adr update --ai-summary. This skill holds what the summary says.
---

# Archie ADR summary

The summary of a change to an architecture decision record: one sentence for the changelog of the record, read
from the diff of its file.

## Called as

```
/archie-adr-summary <the diff of the record, as git prints it>
```

- The command `archie adr update <number> --ai-summary` calls it with the diff of the record against the commit
  where it was last decided, and writes the answer into the line of the changelog.

## What the summary says

- One sentence, of twenty words at most, in the present tense.
- It states the decision as it is now, and what it was where the diff shows it: `a release candidate passes four
  stages, where it passed three`.
- It is read from the Context, the Decision, and the Consequences. The table of the header and the changelog
  are kept by the tool, and are left out of the summary.
- The words are the record's own: a name of the record stays as the record spells it.
- A diff that changes the wording and leaves the decision as it was: `the wording, and the decision stands`.

## The answer

The sentence alone, on one line, starting with a small letter and ending without a full stop: the tool sets it
into a line of its own. No heading, no list, no quotation marks, and no word before or after it.
