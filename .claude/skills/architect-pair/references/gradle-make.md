# Gradle and make

## Make, the one entry point

- Every workflow step is a `make` target, so what runs on GitHub is what runs on a developer machine. `make help`
  is built from the `##` comments, sections from `##@` lines; every target carries one.
- Recipes start with `@`. `make -n <target>` shows a recipe when it matters.
- `VERSION` is Gradle's, evaluated once on first use through `$(eval ...)`; a target name that needs it would
  evaluate it on every invocation, so targets with a version in their name go through a sub-make or, better, do not
  exist.
- Print targets, `version`, `next-version`, give workflows a value without a second copy of how it is derived.
- A variable passed on the command line, `make install PREFIX=<folder>`, reaches the sub-make.

## Gradle owns up-to-date

- Gradle decides what is up to date; make expresses the dependencies between targets.
- A version no BOM carries is pinned in `build.gradle`, with what the dependency is for in a comment.
- The configuration cache is on; a task that is not compatible with it runs from a target of its own.
