---
name: review-standard
description: The standard a change in this repository is reviewed against - the dry, testing, and code-comments skills and the README's Architecture, each finding ranked and cited in one format. Use with every review, the built-in /code-review included, when themathmagician says "review", says they finished something, or shares a diff, and when a pull request is reviewed.
---

# Review standard

A review checks a change against the skills that hold our rules and against the README, ranks each finding by
impact, and reports it in one format. The built-in `/code-review` runs a review on this standard; `REVIEW.md`
points the review of a pull request at this skill and the skills it checks.

## Before the review

1. `git status` and `git diff`, or `git diff main...HEAD`, scope what changed. The review covers the diff, and the
   whole repository when asked.
2. `make build`. A red build is finding number one.
3. Every changed file is read in full.

## The checks

| Check | Holds |
|---|---|
| `CLAUDE.md`, The ground rules of the design | a round trip changes nothing; nothing breaks, and nothing is lost; a command reads as `git` and `gh` read; the help says what a command takes. The rows of the `software-factory` skill, The round trip and The command line, are read against the diff, each with the test that holds it |
| `dry` | every fact has one home; a copy is found with `grep` across `src/main`, the test fixtures, the tests, and the configuration before it is called new |
| `testing` | test first; every test has a reason; a behaviour is proven once, at the lowest level |
| `code-comments` | every comment the change adds or touches, by the skill's check |
| README, Use and How a page is written | the commands, the signs of the plan, the conventions of a page |

## Severity

| Severity | Holds |
|---|---|
| Blocker | a gap against a ground rule of the design, cited with the row it breaks and the test that is missing; wrong behaviour, a secret in code, an unkeyed record, an exception that bypasses the error handler |
| Major | a breach of `dry`, cited with both places and the home the knowledge should have; a test without a reason or a proof above its lowest level, cited with the level that proves it; a behaviour without its test, cited with the test that is missing; a breach of a README rule |
| Minor | a comment against `code-comments`, readability, naming, a better Java 25 construct |
| Nit | style Spotless does not catch |

## The report

```
## Review: <branch or short description>

Build: green | red (<task>, <first error line>)

### Blocker
### Major
### Minor
### Nit

- `path/File.java:42` What is wrong. Why, citing the rule. The change, as a 1-5 line snippet.
```

- Every finding cites `file:line` and the rule it breaks, by skill or README section. Where no rule covers it, the
  finding says so and proposes the rule.
- Findings are ranked by impact. Praise is given once when earned, specifically. A review without findings says
  "no findings".
- A finding suggests the change; its author applies it. A rewrite follows "fix it".
