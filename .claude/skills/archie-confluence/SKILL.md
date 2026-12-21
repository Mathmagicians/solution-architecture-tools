---
name: archie-confluence
description: How pages of Confluence that live as Markdown in a repository are kept with archie - the rules no change breaks, the process pull, fix, push, check, and the patterns a change to the pages follows. Use before any archie confluence command, when a page was edited in Confluence, when a page is written or changed, when a term or a fact changes across pages, when a sync is asked for, and before a sync is reported as done.
---

# Confluence

A page has two sides, its file in the repository and the page in Confluence, and people edit both. The pages have
an owner, the one who asks: the content and every decision on it are theirs. This skill holds the rules no change
breaks, the process a page travels by, and the patterns a change follows.

## The rules

1. **A page that works is never broken.** A push changes what was asked for, and nothing else a reader sees.
   `archie confluence diff` shows what a push changes: a change nobody asked for is shown to the owner, and is
   not pushed.
2. **A colleague's work is never broken or deleted.** What a colleague wrote, drew, or laid out stays as they
   made it, whether it came in by a pull or stands on a page of theirs. A page of theirs is never written, and
   nothing is deleted in Confluence. A change to their work is theirs to make: we bring them what we have.
3. **No push without its pull.** The other side is read before it is written, for one page and for a tree. That
   a file changed says nothing about its page: only the pull does.
4. **A round trip gives the file back character by character.** A file goes into its pull as git holds it, its
   own changes committed or kept aside, so the diff of the file in git is what the pull changed. Every
   character of that diff is an edit made in Confluence, or a loss: what the file held and the page does not
   give back. A loss is shown to the owner before anything is pushed.
5. **`push` is the push of a run, and `push --force` is the owner's.** Force writes the file over an edit made
   in Confluence. It is run on the owner's word, for one page, after they saw what it writes over. It is no way
   around a merge, and no way past a page marked `U`.

## The process: pull, fix, push, check

For every page, every time, in this order. It holds for one page and for a whole tree.

1. **Pull.** `archie confluence pull`, by rule 3 and rule 4.
2. **Fix.** Where the page was edited in Confluence, the pull merged: what was written there stays as written,
   and what the file changed stays beside it. A file the pull names holds a block edited in both places,
   between the marks `<<<<<<< files` and `>>>>>>> confluence`: the owner says which edit stays, by rule 2, and
   the marks go out. Then `archie lint` and `archie confluence render`.
3. **Push.** `archie confluence push`, by rule 1 and rule 5.
4. **Check.** `archie confluence status` has no line for the page: it is as its file.

A run over many pages does the four steps page by page, one run at a time. A page that came back edited, or that
could not be read, is held back and the others go on. The report of a run is read from the state at its end: what
was pushed, what came in, what was held back, what was left out.

## The patterns

**The state is the proof.** What is said to be done was looked at after it was done: a command that returned
without an error is no proof. What was not looked at, a page not opened, a drawing not seen, is said to be not
looked at.

**A fact has one home.** It stands once, and every other page names the home and links to it. A page that needs
to stand alone may repeat a little, and still links to the home.

**Move, never drop.** Information that is in the wrong place goes to the right one in the same change.

**Settled once, applied everywhere.** A word, a name, or a decision the owner has settled is applied on every page
in one change, and reported.

**An explicit instruction is the go.** It is done, then reported. A question goes to the owner only when the
answer changes what is written, and never about what they already said.

**Show before you spread.** A block that would land on many pages is shown first on one, as a reader meets it,
with what it repeats and one remedy. One job on a page is done by one block.

**Say what is, and mark what is not.** A page states what holds. What is not built is not written as if it were:
it is a proposal, a page of its own, and every place that names it is marked as not implemented and links to the
proposal.

**A gap is named as a gap.** Where the pages say nothing, a comparison says so. It does not hold a document
against a proposal, or against what we wish were there.

**The source that wins is named.** Where another document is the authority, it is named once, a difference is
aligned to it without asking, and what we have for its owner is handed over as a list.

**A steer is not the text.** A steer says what to change, in the working words of the one who gives it, and how
it should sound. The page says it in the voice of the pages. Neither the casual words of a steer nor its
instruction on tone is printed.

**Nothing invented.** A value we do not know is a placeholder that says what goes there. What exists only in an
experiment stays off the pages.

**The owner's attention is for decisions.** A trivial difference is merged and mentioned in a line. What is open
is a numbered list, so it is answered by number. A reply is short unless more is asked for.

**A page is left out on a word.** A page the owner leaves out of the sync is neither pulled nor pushed until they
say so, and a new page is created on their word.

## What a page reads like

- It opens with what it is for, whom it is for, and the few pages a reader needs next. That is the one reading
  aid of a page.
- A page it names is a link that works. Children are listed by the page, never typed by hand.
- A step, a section, or a page it refers to is a link to it: "step 4" alone sends a reader searching.
- A page of a procedure gives each task its input, its output, how it is seen to be done, and the role that
  permits or approves it.
- Its status says where it stands, and changes when the owner signs it off, a page at a time.
- A drawing is a drawing on the page, never its source as code. It follows one notation on every page, and its
  labels say what a thing is.
- Detail few readers need is folded.
- Plain statements, in the vocabulary of the domain, one word for one thing.

How each of these is written in Markdown is in the manual, `archie man`, under How a page is written.

## In this repository

What is this repository's own: its vocabulary, the sources that win, the homes of its facts, the pages left out.
