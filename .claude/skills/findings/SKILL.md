---
name: findings
description: How a finding is written, in a reply, a report, and a message to a peer - what is a finding and what is a question, a task, a fix, or evidence, the four facts a finding states, and when it leaves the list. Use before a finding is listed or numbered, when a check is reported, before a reply closes with its lists, and when themathmagician says a finding is unclear.
---

# Findings

A finding is one thing that is wrong or at risk and that no standard decides. It is written for a reader who saw
nothing of the session: after one read they know what it is, whether it matters, and what happens next.

## What it is, before it gets a number

| It is | It becomes | Written as |
|---|---|---|
| wrong or at risk, and no standard decides it | a finding | `F<n>` |
| a defect against a standard | a fix, the `software-factory` skill, A defect and its kind | a line of the report |
| a choice that is themathmagician's | an open question | `O<n>` |
| a step only themathmagician can take | a task | `M<n>` |
| a check that passed | evidence | a line of the report, without a number |
| a guess | nothing, until a command or a file shows it | |

## The four facts, in this order

1. **Where**: the file, the page, the slide, the job, by the name a reader sees on it.
2. **What is seen, and what should be**: as a command or a file showed it, and which one.
3. **Who it hurts**: who loses what, doing what. Or: nobody today, and what would make it hurt.
4. **What happens next**: what is done about it and by whom, or what is decided.

- A word the session made up is written out: "the scores" is the table of the five qualities on the first slide.
- One finding is one problem, in one or two sentences.
- A finding that hurts nobody and asks nothing is said once, and is not carried in the list.
- A finding leaves the list in the reply that closes it, with what closed it.

## One, before and after

> F79: The PDF of the deck in the repository shows the scores without the rows After and Score, and no button.

> F79: The first page of `docs/generated/slides/archies-journey.pdf` is cut at its foot: the table of the five
> qualities ends after the row Before, and the button I want Archie is not on the page. Whoever gets the PDF
> sees no way to get archie. The next `archie slidev export` shows whether the new slide fits its page.
