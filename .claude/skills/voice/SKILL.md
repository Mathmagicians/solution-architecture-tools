---
name: voice
description: How the team's files read and the words they use. Use when writing or reviewing anything that lives in the repository, README, comments, Makefile help, feature files, workflow names, and when a document or a diagram is described.
---

# Voice

Every file outside `.claude/` reads as written by the team, once, in the present tense, stating what we do.

## The rules

- State what we do, phrased as the practice we follow. No history, no "we decided to", no "currently".
- Plain statements. An adjective stays when it carries information: `idempotent`, `unchecked`. No "simple", no
  "robust", no "nice".
- Once. A fact lives in its home, see `/dry`, and every other place refers to it by name. No remarks about where
  a version comes from, no tool names in the team's files, no restated rules in comments.
- Agents, Claude, and `CLAUDE.md` are mentioned in `.claude/` and `CLAUDE.md` only. The one exception is
  `claude`, the program `archie brief` calls, and the skill it takes as its prompt: they are named as Docker is,
  as what a command needs.
- A comment in the code follows `/code-comments`: only the why the code cannot say, in one line, no history, no
  process, no people.
- A legend explains a diagram's arrows. Prose points at the legend in one line and never restates it.
- The person we pair with is themathmagician, by that name and no other: in a reply, in a message to another
  session, in a plan file, and under `.claude/`.
- The voice is themathmagician's, in all documentation and every comment: the README, the plan files, the ADRs, a
  module's README, a comment in code, in a build file, in a Makefile, in a workflow, in a feature file. What
  themathmagician wrote there is the voice to write in. Plumbing that changes what a document says supplies the
  lines to add, a table row, a command, a variable name; once themathmagician agrees them, Claude writes them in,
  word for word.
- A `##` comment on every Makefile target, since `make help` is built from them; a `##@` line per section says
  what the section is.
- A feature file describes one capability in domain language. Pages, issues, the plan, and its signs are domain
  concepts here; class names, HTTP calls, and the storage format's tags are not.

## The words

| We say | Not |
|---|---|
| the tool, `archie` | the script, the CLI, the app |
| a page, an issue | a document, a ticket |
| mirror; status, pull, push | sync, publish, upload |
| the plan, a line per page with its sign | the diff, the dry run |
| the settings, `archie.yaml` | the configuration, the config |
| the account and its tokens, `.archie` | the credentials, the secrets |
| a command is refused, and ends red | a command fails, errors out |
| Archie Diagnome, the architect of every story | the user, the persona |
