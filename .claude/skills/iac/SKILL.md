---
name: iac
description: The settings of the repository on GitHub as code. Use for anything under .github/ that is a setting, the repository's own, the protection of main, and for the make targets gh-init, gh-settings, and gh-main-protection that apply them. CLAUDE.md holds the agreement, /dry the homes, /architect-pair how a step runs; this skill is how a setting of GitHub is kept and applied.
---

# IaC, the repository on GitHub

A setting of the repository on GitHub is a line of a file under `.github/`, reviewed as a diff, and applied by a
make target. Nothing is set by hand in the browser.

## The files and their targets

| File | Holds | Applied by |
|---|---|---|
| `.github/repository.json` | how a pull request merges, what the repository offers, its description | `make gh-settings` |
| `.github/immutable-releases.json` | whether a release that is published keeps its files and its tag: GitHub refuses a change of them | `make gh-settings`, which puts the setting or deletes it: it takes no body |
| `.github/branch-protection.json` | the protection of `main`: the required checks, linear history, no force push, admins included | `make gh-main-protection` |
| `.github/pages.json` | GitHub Pages: the branch and the folder it serves | `make gh-pages` |

- The repository is created once, by hand, and no target does it; the command is a comment above `gh-init` in
  the Makefile.
- `make gh-init` applies the settings, the protection of `main`, and GitHub Pages, after the first push: the
  protection needs `main` on GitHub. `make gh-pages` starts the branch `gh-pages`, empty, where origin has none.
- A target that applies prints what GitHub holds after it, and `make gh-check` prints all of it and changes
  nothing.
- The owner and the name come from the remote `origin`.

## The rules

- A setting changes in its file, then its target runs. A setting found changed on GitHub is a drift: the file is
  applied again, or the change is written into the file, themathmagician's decision.
- A required check carries the name of a job of `cicd.yaml`. A job that is renamed changes
  `branch-protection.json` in the same change: a check named for a job that no longer exists blocks every merge.
- The targets call `gh api` with the file as the body, and write nothing else. A token is `gh`'s own login, never
  a variable of this repository.
- A target that writes to GitHub leaves the sandbox: themathmagician runs it, `CLAUDE.md`, Pairing protocol.

## Answers GitHub gives

| Answer | Cause |
|---|---|
| 404 on `branches/main/protection` | `main` is not on GitHub yet, or the login may not administer the repository |
| 403, "Upgrade to GitHub Pro or make this repository public" | branch protection on a private repository of a free plan |
| 422 on a required check | the body names a check in a form the API does not take; the contexts are plain job names |
