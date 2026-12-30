# Cucumber on the JUnit Platform

The runner of the features is not built: the release's `test-plan.md`, The levels. This is what it holds to
when it is.

## Runner and reports

- `@Suite @IncludeEngines("cucumber") @SelectPackages("features")` with the glue package as a configuration
  parameter. `@SelectClasspathResource` on a directory named like a package earns a warning.
- `junit-platform.properties` carries the plugins: `pretty` for the console, `summary` for the snippets, `html:`
  and `json:` for the report, `pretty:<file>` for a text the job summary can carry. Without `summary` the engine
  prints no snippets. `cucumber.snippet-type=camelcase`, `cucumber.ansi-colors.disabled=true`,
  `cucumber.publish.quiet=true`.
- `-PdryRun` sets `cucumber.execution.dry-run`: every step undefined, the reports still written, no tokens
  needed.
- Reports under `build/reports/cucumber/`; the job prints `pretty.txt` in its summary and uploads the directory as
  an artifact.

## Glue and drivers

- Step classes are `public` with a `public` constructor; Cucumber needs that. Glue scope is one instance per
  scenario, so state between steps lives in the step class as fields.
- Steps are one line delegating to a driver. A driver is package-private and holds the assertions.
- A parameter type with capture groups tells alternatives apart, which optional text and `a/b` cannot. The
  keyword is free, one step text serves `Given`, `When`, `Then`.

## The tool under test

- A feature runs the tool as a person does: the command, in a folder of pages, and reads what it prints and the
  code it ends with.
- The e2e features play on the test site. Isolation is a root page and a project of the run, so scenarios share
  the site and never each other's pages.
