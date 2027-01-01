# Test plan, release 0.4.0

How each open rule of [the catalog](release-0.4.0.md) is proven. A rule is proven once, at the lowest level that
can prove it, and its test is red before its code is written. What is built is proven by the tests release
0.3.0 and [the archive of 0.2.0](../archived/release-0.2.0/release-0.2.0.md) name.

## The levels

| Level | Proves | Plays on | Runs in |
|---|---|---|---|
| lint | what the sources state: they compile, they are formatted, and nothing of a company is in them | the repository's files | `make build`, the pipeline |
| unit | what a class does with its input, the site a stand-in, `StandInSite` | `example/` and files written by the test | `make build` |
| component | the command line as a user runs it: what it prints, what it writes, how it ends | `example/`, and a stand-in for Atlassian over HTTP | `make bdd`, not built |
| e2e | the tool against Atlassian itself: features, Cucumber, on a test site that holds nothing but what they write | the test site, its tokens from `.archie` or the environment | `make e2e`, not built |
| distribution | the jar runs on the Java of a machine, and the executable of a machine needs none | the jar, and the executable on a runner of each machine | the pipeline |
| on Docker | what only Docker shows: a deck is built with the folders `archie slidev` gives it | a deck of this repository, on the Docker of the runner, by the command line `make install` put there | the pipeline |
| parity | the tool does what the scripts do | the pages and the issues of `data-contracts-poc`, the scripts beside the tool | a make target of `docs/atlassian`, not built |
| by hand | what only the site and a reader can show | the site of `data-contracts-poc`, with themathmagician's tokens | themathmagician |

The unit and the component tests call no site and read no token. The e2e features are the only ones that do, on
the test site only. Decided 2026-12-12: the e2e test is features, Cucumber, against a test project.

What only Docker shows, a mount, a start, a build, is proven on Docker, and no test gives Docker a stand-in for
it. Decided 2026-12-30.

## What is not proven yet

| Rule | Example | Level | Proven by |
|---|---|---|---|
| Nothing of a company is in the tool | no host but the placeholder, and no account id the cache of the example does not hold, in any file git tracks | lint | a check over the tracked files that fails the build |
| | no name of a person, a client, or a system | by hand | the review of the carve out, themathmagician's |
| The settings are linted, and a command comes back red when one fails | a command that reads the settings, with a finding: the findings, nothing else, and red | unit | a test per command that reads the settings |
| A section that needs something outside the tool is off until it is turned on | `archie brief` gives a brief, and `archie check` a line per section that is on | by hand | played once, with `claude`, Docker, and a site |
| The README says how to set the tool up and how a page is written | each fenced snippet of a convention is in the file of `example/` it names, and each command the README names is a command of the tool | lint | a check over the README's fences |
| The tool gives each page as the script of today does | each page and each issue of the example, to the byte, and its hash | unit | the golden files: `example/expected/<page>.xml`, `<issue>.wiki`, and `<page>.sha256`, written by the script only |
| | each page of `docs/atlassian/confluence` and each issue of `docs/atlassian/jira`, to the byte; `status` names the same pages as the script's plan | parity | a target that renders with the script and with the tool, compares, and lists what differs |
| A page the script wrote is the same to the tool | on the site, a tree the script synced last: no page and no issue has a line | parity | the tool's `status` prints no line where the script's plan prints `=` |
| What the Confluence script does beside the sync is a command each | `show`, `markdown`, `attachments`, and `moved`: what each prints, and nothing written | unit, parity | a test per command on the stand-in, which counts no write; the parity target, on the two outputs |
| A command of a site | Atlassian answers 401, 403, 404, 429, or not at all: the command says what was refused, prints no token, and ends red | component | a scenario per answer |
| | the first sync on the site after the cut | by hand | themathmagician: `status`, then `push`, in `docs/atlassian`, and the pages read in Confluence |
| The repository holds its content and its settings, and no code of the sync | `archie.yaml` holds the values the scripts hold, and the two scripts are out | parity | the parity target, and the targets of `docs/atlassian/Makefile`, are green after the removal; `grep` finds no caller |
| | `.archie` is guarded as `.env*` is | by hand | themathmagician's line in the guard, then a read of `.archie` that is refused |
| The tool comes as a dependency, its version named once | a fresh checkout, `make confluence-status`: `./archiew` takes the jar and runs it | parity | a checkout in an empty folder with an empty cache of `archiew` |
| | a jar whose SHA-256 is not the one `archiew.properties` names is not run | unit | a test of `archiew`, with a jar of the test |

The order: the example and its golden files while the scripts are there, then unit, component, distribution,
parity in `data-contracts-poc`, where the scripts are removed in the change that is green on every page, and by
hand the first release with the jar and the first sync on the site.

Not tested: Atlassian itself. What Confluence does with a storage format it accepted is read on the site, by
hand.

## Questions

1. The component level is Cucumber on the JUnit Platform, the features of the e2e level played on a stand-in, as
   drawn; or JUnit alone, a test per example? Cucumber is an external of this repository and enters after its
   review.
2. The test site: a free site of Atlassian Cloud, Confluence and Jira for up to ten users, as drawn; or a site
   under Atlassian's licence for open source projects? Its host is public in the features' settings.
3. A feature that writes to the test site leaves its pages and issues there, under a root page and a project
   of the run, as drawn; or each run removes what it wrote?
4. A convention the example misses stays unproven until the parity target finds it: is every page of
   `docs/atlassian/confluence` rendered once more into a folder that is never committed, to list the
   conventions the example must carry?
5. The check of `.archie` that others can read, on Windows: left out there, as drawn; or read from the file's
   access control list?
6. The lint for a company's host and account id knows the placeholders only. A list of words that must never
   appear cannot be committed here: does themathmagician keep one outside the repository for the review?
