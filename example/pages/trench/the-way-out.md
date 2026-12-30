---
confluence-columns: code-right
---
# Trench | The Way Out

> Three steps out of the trench, the first one this sprint.

| Step | What | Who | State |
|---|---|---|---|
| 1 | Map the trench: what is deployed, and where | @Digby.Spade | {status:Done:Green} |
| 2 | ![The ladder](ladder.svg "sm") Build the ladder: one pipeline for every service | @Greta.Gnome | {status:In progress:Blue} |
| 3 | Climb: a release a week, **every** week | @Archie.Diagnome | {status:Waiting:Grey} |

## How deep it is

- 14 services, 3 of them with a pipeline
  - the others are deployed by hand, from a laptop
- 1 environment, called `prod`
- no decision written down before [[Trench | Decision Log]]

## The ladder<a name="the-ladder"></a>

![The ladder: two rails and five rungs, leaning out of the trench](ladder.svg "lg")

1. A service builds with one command.
2. The pipeline runs the same command.
3. A merge to `main` is a release.

```bash
make check
```

## The work

```jira
project = TRENCH AND issuetype = Story ORDER BY rank
```

The board is in [Jira](https://your-site.atlassian.net/jira/software/projects/TRENCH/boards/1), and the method is
[the twelve factors](https://12factor.net).
