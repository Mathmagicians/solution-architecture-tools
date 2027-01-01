---
name: slides
description: How a deck is built, worded, and drawn. Use when writing or changing a deck of the example, a slide, a drawing on one, a stamp, a stat box, a table on a slide, and when a deck is checked or exported. The voice skill holds how the team's files read; this skill holds what a slide says and how it looks.
---

# Slides

A deck tells a story to an audience that reads a slide in seconds. Every line on a slide is a fact the audience
needs. themathmagician owns the story and the wording; Claude draws, lays out, checks, and exports. A title and
a line of a slide are proposed in chat, and written into the deck after the ack.

`archie slides` is on the roadmap: its map is `archie slides` in the release's `discovery.md`. Until it is
built, this skill holds what a slide says and how it looks.

## The structure of a deck

- The first slides are for management, the approval meeting of an IT board: two or three messages, the
  principles, the decision. The appendix is for the specialists and opens with a contents page.
- A decision names its options and who decides, as its architecture decision record does.
- A slide says what is so. Release numbers, plan state, and priorities stay in `docs/releases`.

## The words on a slide

- State the claim. The contrast "X, not Y", "not Y but X", "X rather than Y" is never written.
- A title says what the picture under it does not: why it matters to the one who looks. It never retells the
  drawing, and never says that something is drawn.
- A slide that asks for something has one call to action, a button or a line, and it leads to where the reader
  can do it without asking.
- One fact per cell or label: a name, an owner, a number. A subtitle stays when it adds a second fact. A caption
  that repeats the picture goes.
- A technology is named, with its owner.
- A number where a number exists: "0 lines", "9 of 9". A count is a stat box.
- A label is the plain name. A metaphor lives in the icon.
- A pro or a con that needs an explanation is removed.
- A term of the domain is written as the vocabulary of the `documentar` skill has it, on every slide of every
  deck.
- A slide of terms shows the few its audience needs. It is no index.
- A customer's system is never named: the example stands for it.
- A demo is marked DEMO.

## The look

- A thing that comes back is shown the same way every time, on every slide and in every drawing of every deck:
  the same arrow or shape, the same colours, the same words.
- One aligned table per comparison: the same rows for every column, the icon and the name in the header.
- Pros and cons in two columns, Pro and Con, a bullet where an item starts.
- Stats are boxes of one size, lined up as on a monitor: a small label, a large value. The qualities of an
  architecture decision record are such boxes: the change, `+2`, `-1`, `=`, above its score before and after, on
  1 to 5. The colour is on the value only: green for better, red for worse.
- Icons are line drawings in black on white. A new colour needs a reason.
- A logo where a technology is named, the owner's own file, its origin named when it enters the repository.
- An emoji is the author's to decide, deck by deck: one that is there stays, and none is added or removed
  without the author's word.
- A cross is for what is impossible, and for nothing else. A tick is for what a test shows; what is claimed and
  reached by no test is marked as to check.
- A stamp marks a state: Draft, In review, Decided.
- The core of the slide gets the width. Air between a diagram and the panel beside it.
- A drawing reads in dark mode: an image sits on a white, rounded ground.
- Every image carries an alt text that says what the drawing says, and follows the drawing when it changes.

## How a slide is made

- A deck is a `.md` file, and its drawings are SVG beside it, named by what they show.
- A drawing is checked alone first, rendered in the scratchpad. A slide is checked as the deck shows it, read,
  and corrected before it is shown.
- A claim on a slide is in the code, in a test, or in a decision record. What is not shown is marked as to show,
  or left out. An estimate is said to be one.
