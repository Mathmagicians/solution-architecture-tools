# Test plan, release 0.0.1

How each rule of [the catalog](release-0.0.1.md)'s three features in Discovery is proven. A rule is proven once,
at the lowest level that can prove it, and its test is red before its code is written. The rules and their
examples are in [the maps](discovery.md); a row here names a rule by its title.

## The levels

| Level | Proves | Plays on | Runs in |
|---|---|---|---|
| lint | what the sources state: they compile, they are formatted, and nothing of a company is in them | the repository's files | `make build`, the pipeline |
| unit | what a class does with its input: Markdown to storage format and back, the settings, the lookup of a token | `example/` and files written by the test | `make build` |
| component | the command line as a user runs it: what it prints, what it writes, how it ends | `example/`, and a stand-in for Atlassian on the machine | `make bdd` |
| e2e | the tool against Atlassian itself: the features, Cucumber, played on a test site of our own, a space of Confluence and a project of Jira that hold nothing but what the features write | the test site, with the account and the tokens of the test site from `.arch-tool` or the environment | `make e2e`, and a job of the pipeline with the tokens as its secrets |
| distribution | the download runs on the machine it is built for | the unpacked download, on macOS, Linux, and Windows | the pipeline, a job per operating system |
| parity | the tool does what the scripts do | the 38 pages and the 116 issues of `data-contracts-poc`, the scripts beside the tool | `data-contracts-poc`, a make target of `docs/atlassian` |
| by hand | what only the site and a reader can show | the site of `data-contracts-poc`, with themathmagician's tokens | themathmagician |

The unit and the component tests call no site and read no token. The e2e features are the only ones that do,
on the test site only: its host and ids are in an `arch-tool.yaml` of the features, and its tokens are never in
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
  each has its golden file. The list of conventions is the README rule's of the map `arch-tool`.
- The way back, storage format to Markdown, is held against the page's own file: a page of the example, rendered
  and read back, is the file it started as.
- After the scripts are removed, a golden file changes with the rule that changes it, in the same change.

## arch-tool

| Rule | Example | Level | Proven by |
|---|---|---|---|
| The tool explains itself | `arch-tool`, `help`, and `--help` print the areas, a line each | component | a scenario per spelling, on what is printed |
| | `arch-tool help atlassian confluence push` prints what a push does, its options, an example | component | a scenario |
| | a command the tool does not know prints the help of the nearest area and ends red | component | a scenario, on what is printed and the exit code |
| | every command of the tool has a help with an example | unit | one test over the commands the tool registers |
| The tool is written in Java, and its pipeline builds a command line a user executes | the download of an operating system, unpacked, answers `arch-tool help` | distribution | a job per operating system, on a runner with no Java on its path |
| | `make install`, then `arch-tool help`, prints the same as the download | distribution | the job of Linux runs both and compares |
| | `arch-tool --version` prints the version of the release, or of the commit | distribution | the job compares it with the tag or the commit of the run |
| | a release tag puts three downloads on the release | by hand | the first release, read on GitHub |
| arch-tool init writes the file of settings | without `arch-tool.yaml`: the file is written, each setting with its comment, the values empty; the command says what comes next | component | a scenario in an empty folder |
| | the file `init` writes holds each setting the tool reads | unit | the file is read back by the reader of the settings, which names no setting missing but for its value |
| | with `arch-tool.yaml` there: nothing is written, and the command ends red | component | a scenario, on the file's bytes before and after |
| | `init` writes no token and asks for none | component | the same scenarios: no `.arch-tool` is written, and the command reads no input |
| Nothing of a company is in the tool | no host but the placeholder, no account id but a mock one, in any file git tracks | lint | a check over the tracked files: a host of Atlassian that is not the example's, and an account id `people.tsv` of the example does not hold, fail the build |
| | the history starts in this repository | by hand | `git log`, read before the first push |
| | no name of a person, a client, or a system | by hand | the review of the carve out, themathmagician's, before the repository is public |
| The settings of a site are the repository's that uses the tool | `arch-tool.yaml` of the example is read, each setting | unit | a test per setting |
| | without `arch-tool.yaml`: the command names the file and each setting it needs, and ends red | component | a scenario |
| | a setting without a value: the command names it and ends red | unit | a test per setting |
| The account and its tokens are in .arch-tool, a file that is never committed | a token in `~/.arch-tool` is taken from there, any other from the project's | unit | a test with a home folder and a project folder of its own |
| | a variable of the environment wins over both files | unit | the same test, with the variable handed in |
| | `.arch-tool` of the project that git tracks, or does not ignore: no token is read, and the command ends red | component | a scenario in a git repository the test creates |
| | `.arch-tool` that others can read: the command prints the `chmod` and ends red | component | a scenario on macOS and Linux; on Windows it is not played, see the questions |
| | no token: the command names `.arch-tool`, the names, and the scopes, and ends red | component | a scenario per command that needs a token |
| | the tool prints no token | component | a scenario per command and per error above, with a token of a known value: the value is in nothing the command prints, with the flag for more output too |
| | `example/.arch-tool.sample` holds the names without values | unit | each name the tool looks for is in the sample, and no line of it has a value |
| The tool comes with an example a reader can run | `render example/<page>.md` prints storage format with a mention of a mock person, and sends nothing | component | a scenario with no stand-in started: the command ends green |
| | every page and issue of the example renders | unit | the golden files |
| The README says how to set the tool up and how a page is written | each snippet of the README is a page of the example | lint | a check: each fenced snippet of a convention is found in the file of `example/` it names |
| | each command the README names is a command of the tool | lint | a check over the README's fences against the commands the tool registers |

## arch-tool atlassian, what the scripts do today

| Rule | Example | Level | Proven by |
|---|---|---|---|
| The tool gives each page as the script of today does | each page of the example, to the byte | unit | the golden files, a test per convention |
| | each page of `docs/atlassian/confluence`, to the byte | parity | a target that renders each page with the script and with the tool and compares; it lists each page that differs |
| | `status` names the same pages as the script's plan | parity | the same target, on the two plans, read without a write |
| | each issue of the example, and each issue of `docs/atlassian/jira`, as Jira wiki markup, to the byte | unit, parity | the golden files; the parity target, on the 116 issues |
| A page the script wrote is the same to the tool | the hash of each page and each issue of the example | unit | the golden hashes: the storage format with the day left empty, and the images; for an issue its fields and its description |
| | on the site, a tree the script synced last: every page and every issue is `=` | parity | the parity target: the tool's `status` prints no `~` where the script's plan prints `=` |
| | a page edited in Confluence since is `!` | component | a scenario, the stand-in holding a version later than `comms-sync-version` |
| A status prints the plan and writes nothing | a line per page with its sign | component | a scenario per sign, `=`, `+`, `~`, `>`, `*`, `!`, `?`, `^`, the stand-in holding the tree that gives it; the stand-in counts no write |
| | `status <file>` prints the line of that page only | component | a scenario |
| | a line per issue, `=`, `+`, `~` | component | a scenario per sign |
| A push carries out the plan | each page of the plan is created, updated, moved, or retitled, its images and drawings attached, its status set | component | a scenario per sign, on the requests the stand-in received |
| | a page that is created gets `confluence-id` in its header | component | the scenario of `+`, on the file |
| | a second push with no file changed writes no page | component | a scenario: two pushes, the stand-in counts no write in the second |
| | a page edited in Confluence stays, and the others are written | component | a scenario with a `!` and a `~` |
| | `push --force` writes the file over the edited page | component | a scenario |
| A pull writes a page edited in Confluence into its file | a page in another version is written into its file, under the header it had, marked `<` | component | a scenario, the stand-in holding the later version; the file is compared |
| | a person `people.tsv` does not name gets a line there | component | a scenario, on `people.tsv` of a copy of the example |
| | storage format to Markdown, each convention | unit | a page of the example, rendered and read back, is the file it started as |
| A push of Jira creates and updates the issues | an issue no file names is created under the issue of its folder, and its file gets `jira-key`; an issue whose file changed is updated | component | a scenario each, on the requests the stand-in received and on the file |
| Each of them | Atlassian answers 401, 403, 404, 429, or not at all: the command says what was refused, prints no token, and ends red | component | a scenario per answer |
| | the first sync on the site after the cut | by hand | themathmagician: `status`, then `push`, in `docs/atlassian`, and the pages read in Confluence |

## data-contracts-poc takes arch-tool as a dependency

| Rule | Example | Level | Proven by |
|---|---|---|---|
| The repository holds its content and its settings, and no code of the sync | `arch-tool.yaml` holds the values the scripts hold | parity | the parity target is green with the scripts' values read from `arch-tool.yaml` |
| | the two scripts are out | parity | the targets of `docs/atlassian/Makefile` are green after the removal; `grep` finds no caller |
| | `.arch-tool` is guarded as `.env*` is | by hand | themathmagician's line in the guard, then a read of `.arch-tool` that is refused |
| The tool comes as a dependency, its version named once | a fresh checkout, `make confluence-status`: the tool is resolved and run | parity | a checkout in an empty folder with an empty cache of Gradle |
| | a newer version is one changed line | lint | `grep` for the version: one line |

## The order

1. The example and its golden files, while the scripts are there.
2. Unit: the tool against the golden files, red first.
3. Component: the scenarios of each rule, signed before their code.
4. Distribution: the three jobs, on the first build of the pipeline.
5. Parity, in `data-contracts-poc`: green on every page, then the scripts are removed in the same change.
6. By hand: the review of the carve out, the first release, the first sync on the site.

## Not tested

- Atlassian itself: what Confluence does with a storage format it accepted is read on the site, by hand.
- The parked features, the push and pull workflow and the drawings: their test plan comes with their release.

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
2. The stand-in for Atlassian is question 8 of the map `arch-tool atlassian, what the scripts do today`.
3. The golden files are written by the script from the example of invented pages, as drawn. A convention the
   example misses stays unproven until the parity target finds it: is every page of `docs/atlassian/confluence`
   rendered once more into a folder that is never committed, to list the conventions the example must carry?
4. The check of `.arch-tool` that others can read, on Windows: left out there, as drawn, or read from the file's
   access control list?
5. The lint for a company's host and account id knows the placeholders only. A list of words that must never
   appear cannot be committed here: does themathmagician keep one outside the repository for the review?
