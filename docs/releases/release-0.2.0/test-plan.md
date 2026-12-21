# Test plan, release 0.2.0

How each rule of [the catalog](release-0.2.0.md) is proven. A rule is proven once, at the lowest level that can
prove it, and its test is red before its code is written. The rules and their examples are in
[the maps](discovery.md) and, for what is built, in [the archive](../archived/release-0.1.2/release-0.1.2.md),
which names the unit test of each row; a row here names a rule by its title. The component, e2e, and parity
levels are not built, and no row of them is played yet.

## The levels

| Level | Proves | Plays on | Runs in |
|---|---|---|---|
| lint | what the sources state: they compile, they are formatted, and nothing of a company is in them | the repository's files | `make build`, the pipeline |
| unit | what a class does with its input: Markdown to storage format and back, the settings, the lookup of a token | `example/` and files written by the test | `make build` |
| component | the command line as a user runs it: what it prints, what it writes, how it ends | `example/`, and a stand-in for Atlassian on the machine | `make bdd` |
| e2e | the tool against Atlassian itself: the features, Cucumber, played on a test site of our own, a space of Confluence and a project of Jira that hold nothing but what the features write | the test site, with the account and the tokens of the test site from `.archie` or the environment | `make e2e`, and a job of the pipeline with the tokens as its secrets |
| distribution | the jar runs on the Java of a machine, and the download on the Java it brings | the jar, and the unpacked download on Linux | the pipeline |
| parity | the tool does what the scripts do | the pages and the issues of `data-contracts-poc`, the scripts beside the tool | `data-contracts-poc`, a make target of `docs/atlassian` |
| by hand | what only the site and a reader can show | the site of `data-contracts-poc`, with themathmagician's tokens | themathmagician |

The unit and the component tests call no site and read no token. The e2e features are the only ones that do,
on the test site only: its host and ids are in an `archie.yaml` of the features, and its tokens are never in
the repository. Decided 2026-12-12: the e2e test is features, Cucumber, against an Atlassian site, a test project.

## The golden files

The scripts have no test, so their behaviour is written down before it is cut.

- Each page and each issue of `example/` is rendered once by the script of today, `--render`, and what it gives
  is kept beside it: `example/expected/<page>.xml`, Confluence storage format, and `example/expected/<issue>.wiki`,
  Jira wiki markup. The unit tests hold the tool against these files, to the byte. A render holds no day, so a
  golden file is the same on every day.
- The hash a run keeps in Atlassian is kept the same way, `example/expected/<page>.sha256`, written by the
  script: a page whose hash the tool gives differently reads as changed on the first status after the cut.
- A golden file is written by the script only. When a test is red, the tool changes and the file stays.
- Each convention of a page's Markdown and of an issue's Markdown has a page of the example that carries it, so
  each has its golden file. The list of conventions is the README rule's of the map `archie`.
- The way back, storage format to Markdown, is held against the page's own file: a page of the example, rendered
  and read back, is the file it started as.
- After the scripts are removed, a golden file changes with the rule that changes it, in the same change.

## archie

The command line, `init`, the settings, the account, and the example are proven in
[release 0.1.1](../archived/release-0.1.1/release-0.1.1.md), by the tests it names.

| Rule | Example | Level | Proven by |
|---|---|---|---|
| Nothing of a company is in the tool | no host but the placeholder, no account id but a mock one, in any file git tracks | lint | a check over the tracked files: a host of Atlassian that is not the example's, and an account id the cache of the example, `example/.archie.cache.yaml`, does not hold, fail the build |
| | no name of a person, a client, or a system | by hand | the review of the carve out, themathmagician's |
| The settings are linted, and a command comes back red when one fails | a command that reads the settings, with a finding: the findings, nothing else, and red | unit | a test per command that reads the settings |
| A section that needs something outside the tool is off until it is turned on | `archie brief` gives a brief, and `archie check` a line per section that is on | by hand | played once, with `claude`, Docker, and a site |
| The README says how to set the tool up and how a page is written | each snippet of the README is a page of the example | lint | a check: each fenced snippet of a convention is found in the file of `example/` it names |
| | each command the README names is a command of the tool | lint | a check over the README's fences against the commands the tool registers |

## archie confluence and jira, what the scripts do today

| Rule | Example | Level | Proven by |
|---|---|---|---|
| The tool gives each page as the script of today does | each page of the example, to the byte | unit | the golden files, a test per convention |
| | each page of `docs/atlassian/confluence`, to the byte | parity | a target that renders each page with the script and with the tool and compares; it lists each page that differs |
| | `status` names the same pages as the script's plan | parity | the same target, on the two plans, read without a write |
| | each issue of the example, and each issue of `docs/atlassian/jira`, as Jira wiki markup, to the byte | unit, parity | the golden files; the parity target, on the issues |
| A page the script wrote is the same to the tool | the hash of each page and each issue of the example | unit | the golden hashes: the storage format with the day left empty, and the images; for an issue its fields and its description |
| | on the site, a tree the script synced last: no page and no issue has a line | parity | the parity target: the tool's `status` prints no line where the script's plan prints `=` |
| | a page edited in Confluence since is `U` | component | a scenario, the stand-in holding a version later than `comms-sync-version` |
| A status prints the plan and writes nothing | a line per page with its letter | component | a scenario per letter, `A`, `M`, `R`, `T`, `U`, `+`, and one for a page that is the same, the stand-in holding the tree that gives it; the stand-in counts no write |
| | a page of Confluence no file names has no line | component | a scenario |
| | `status <file>` prints the line of that page only | component | a scenario |
| | a line per issue, `A`, `M` | component | a scenario per letter |
| A push carries out the plan | each page of the plan is created, updated, moved, or retitled, its images and drawings attached, its status set | component | a scenario per letter, on the requests the stand-in received |
| | a page that is created gets `confluence-id` in its header | component | the scenario of `A`, on the file |
| | a second push with no file changed writes no page | component | a scenario: two pushes, the stand-in counts no write in the second |
| | a page edited in Confluence refuses the whole push, and nothing is written | component | a scenario with a `U` and an `M` |
| | `push --force` writes the file over the edited page | component | a scenario |
| A pull writes a page edited in Confluence into its file | a page in another version is written into its file, under the header it had, marked `<` | component | a scenario, the stand-in holding the later version; the file is compared |
| | a person the cache does not name gets a line there | component | a scenario, on `.archie.cache.yaml` of a copy of the example |
| | storage format to Markdown, each convention | unit | a page of the example, rendered and read back, is the file it started as |
| A diff shows what a push changes | the Markdown of Confluence beside the file, as git shows a difference | component | a scenario, on what is printed |
| A push of Jira creates and updates the issues | an issue no file names is created under the issue of its folder, and its file gets `jira-key`; an issue whose file changed is updated | component | a scenario each, on the requests the stand-in received and on the file |
| What the Confluence script does beside the sync is a command each | `show`, `markdown`, `attachments`, and `moved`: what each prints, and nothing written | component | a scenario per command, on what is printed; the stand-in counts no write |
| | each command gives what the script's option gives, on a page of the site | parity | the parity target, on the two outputs |
| Each of them | Atlassian answers 401, 403, 404, 429, or not at all: the command says what was refused, prints no token, and ends red | component | a scenario per answer |
| | the first sync on the site after the cut | by hand | themathmagician: `status`, then `push`, in `docs/atlassian`, and the pages read in Confluence |

## data-contracts-poc takes archie as a dependency

| Rule | Example | Level | Proven by |
|---|---|---|---|
| The repository holds its content and its settings, and no code of the sync | `archie.yaml` holds the values the scripts hold | parity | the parity target is green with the scripts' values read from `archie.yaml` |
| | the two scripts are out | parity | the targets of `docs/atlassian/Makefile` are green after the removal; `grep` finds no caller |
| | `.archie` is guarded as `.env*` is | by hand | themathmagician's line in the guard, then a read of `.archie` that is refused |
| The tool comes as a dependency, its version named once | a fresh checkout, `make confluence-status`: `./archiew` takes the jar and runs it | parity | a checkout in an empty folder with an empty cache of `archiew` |
| | a jar whose SHA-256 is not the one `archiew.properties` names is not run | unit | a test of `archiew`, with a jar of the test |
| | a newer version is a change of `archiew.properties` | lint | `grep` for the version: one line |

## The order

1. The example and its golden files, while the scripts are there.
2. Unit: the tool against the golden files, red first.
3. Component: the scenarios of each rule, signed before their code.
4. Distribution: the jar and the download, on a build of the pipeline.
5. Parity, in `data-contracts-poc`: green on every page, then the scripts are removed in the same change.
6. By hand: the first release with the jar, the first sync on the site.

## Not tested

- Atlassian itself: what Confluence does with a storage format it accepted is read on the site, by hand.
- The pull and the diff of Jira, the drawings, `archie up`, and `archie wrapper`: their rows come with their
  rules.

## Questions

1. The component level is Cucumber on the JUnit Platform, the scenarios written from the maps, as drawn; or JUnit
   alone, a test per example? Cucumber is an external of this repository and enters after its review. Answered
   2026-12-12 for the e2e level: Cucumber. The same features play on the stand-in at the component level, as
   drawn, or the component level stays JUnit?
6. The test site: a free site of Atlassian Cloud, Confluence and Jira for up to ten users, as drawn, or a site
   under Atlassian's licence for open source projects? Its host is public in the features' settings: the site
   holds nothing of a company.
7. A feature that writes to the test site leaves its pages and issues there, under a root page and a project
   of the run, and the next run starts from what is there, as drawn; or each run removes what it wrote?
2. The stand-in for Atlassian at the unit level is `StandInSite`, a `Site` of the test. One over HTTP, for the
   component level, is open with question 1.
3. The golden files are written by the script from the example of invented pages, as drawn. A convention the
   example misses stays unproven until the parity target finds it: is every page of `docs/atlassian/confluence`
   rendered once more into a folder that is never committed, to list the conventions the example must carry?
4. The check of `.archie` that others can read, on Windows: left out there, as drawn, or read from the file's
   access control list?
5. The lint for a company's host and account id knows the placeholders only. A list of words that must never
   appear cannot be committed here: does themathmagician keep one outside the repository for the review?
