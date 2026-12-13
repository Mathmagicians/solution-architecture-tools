# ADR003: Toolchain security and dependency management

| `[0]-[0]` | kept by `archie adr` |
|---|---|
| Status | In review |
| Created | 2026-12-14, @themathmagician |
| Approved by | Pending |

## Impact at a glance

<!-- nugget: impact -->
| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 3 | 4 | 3 | 2 | 3 | 15 |
| After | 3 | 3 | 4 | 4 | 3 | 17 |
| **Score** | **=** | **-1** | **+1** | **+2** | **=** | **+2** |
<!-- /nugget -->

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

archie is a jar a team runs in its repository, beside its tokens for Confluence and Jira. What the jar is built
from and what it starts come from others: the libraries Gradle resolves, the images Docker pulls, the packages npm
installs for the decks. Each was named by a version alone, `snakeyaml:2.5`, `yuzutech/kroki:0.36.0`,
`playwright:v1.64.1-noble`: a version says which one we asked for, and nothing said that what arrives is what
arrived the day we chose it.

The tool itself was held to more. `archiew.properties` names the version and the SHA-256 of the jar, and
`./archiew` runs nothing without it.

What is each part of the toolchain held to, between the day we choose it and the day it runs?

## Decision

<!-- nugget: the-decision -->
Every part of the toolchain that comes from outside is named by its version and held to a hash that is committed:
the version says which one it is, the hash which bytes, and a bump changes both, read from its publisher that day.
<!-- /nugget -->

| Part | Comes from | Named in | Checked against |
|---|---|---|---|
| the tool, in a repository that uses it | GitHub Releases, by `./archiew` | `archiew.properties` | the SHA-256 beside the version |
| a library and a plugin of the build | Maven Central and Gradle's plugin portal, by Gradle | [`build.gradle`](../../build.gradle) | the SHA-256 of each jar and of its metadata, in [`gradle/verification-metadata.xml`](../../gradle/verification-metadata.xml) |
| Gradle | Gradle's distributions, by its wrapper | [`Makefile`](../../Makefile) | the SHA-256 Gradle publishes for the distribution |
| the base of the decks' image | Microsoft's registry | [`docs/slides/Dockerfile`](../slides/Dockerfile) | the digest of its tag |
| the packages of the decks | npm's registry, by `npm ci` in the image build | [`docs/slides/package.json`](../slides/package.json) | the hashes of [`package-lock.json`](../slides/package-lock.json) |
| Kroki, its two images | Docker Hub | [`defaults.yaml`](../../src/main/resources/dk/mathmagicians/archie/defaults.yaml), or a team's `archie.yaml` | the digest of each tag |
| hadolint | Docker Hub | [`Makefile`](../../Makefile) | the digest of its tag |

### The tool, with its wrapper

`archie wrapper` writes `archiew`, `archiew.bat`, and `archiew.properties` into a repository. The properties name
the version and the SHA-256 of the jar. The wrapper downloads that jar once, and checks it against the SHA-256 on
every run.

### The libraries, with Gradle

Gradle resolves every jar: SnakeYAML and Jackson, which the tool stands on, the plugin that formats the sources,
and what they bring. [`gradle/verification-metadata.xml`](../../gradle/verification-metadata.xml) holds the SHA-256
of each jar and of its metadata, and Gradle holds every build to it: a jar with another hash, or a jar the file
does not hold, fails the build. `make gradle-verification` writes the file, after a change of a dependency, a
plugin, or Gradle. The file is generated, and committed.

Gradle comes through its wrapper. The [`Makefile`](../../Makefile) names its version and the SHA-256 Gradle
publishes for that distribution, `make gradle-wrapper` has Gradle's own task write both into
[`gradle-wrapper.properties`](../../gradle/wrapper/gradle-wrapper.properties), and the wrapper holds a download to
it. The pipeline holds the wrapper's jar to the checksums
Gradle knows, which `gradle/actions/setup-gradle` does as it sets Gradle up.

Every check of a jar and of Gradle is Gradle's own: its dependency verification, the checksum of its wrapper, and
the validation of its action.

### The images, with Docker

An image is named by its tag and the digest of that tag, `<tag>@sha256:<digest>`: the base of a Dockerfile, an
image the tool pulls, and an image a make target runs. The tag says which version it is, the digest which bytes,
and Docker takes the digest. The digest is the one of the tag's index, so one name serves a laptop and a runner.

The image of the decks is a dev image. It holds its tools, Node, the packages of the lockfile, and the Chromium an
export prints with; it is built on the machine that plays a deck and in the job that builds the site, and it is
published nowhere.

A Dockerfile downloads its base and the packages of its lockfile, and nothing else.

`make docker-lint` holds every Dockerfile to hadolint, red on a warning, and the pipeline runs it. hadolint runs in
its image, without a network.

A team names its own the same way: another Kroki with the settings `diagrams.image` and `diagrams.mermaid-image`,
by tag and digest, as the comments of `archie.yaml` show, and the base of the Dockerfile `slidev.dockerfile` names.

### The packages of the decks, with npm

[`package.json`](../slides/package.json) names a package, and [`package-lock.json`](../slides/package-lock.json)
holds it to its hash: `npm ci` installs what the lockfile says, in the image build. `make slides-lock` writes the
lockfile, with the npm of the image the decks play in, and runs no script of a package.

### The pipeline

The actions of the workflows are GitHub's own, `actions/checkout` and `actions/setup-java`, and Gradle's,
`gradle/actions/setup-gradle`, each by its major version. A job reads the repository and writes nothing; the two
jobs that write say what they write, the release and the approval of a record.

### The programs of the machine

Java 25, Docker, git, `gh`, and `claude` are the machine's. The tool starts them from the path, and `archie check`
asks the ones a section needs.

### Something new, and a bump

Something new from outside enters after the go on its name, with its security review: its known vulnerabilities and
the version that fixes them, a compromise of its supply chain, what it downloads when it runs, and whether its
version is the newest its publisher documents for our stack. A bump gets the same review, and changes the version
and its hash in the same commit.

The options left behind:

- A version alone: the name stays, and the bytes behind it are the publisher's to change.
- A hash alone: nobody reads which version runs.
- hadolint installed on a machine: one more program for a machine to bring, where Docker is there for the decks.

## Consequences

- A bump is two values in one place: a tag and its digest, a version and `make gradle-verification`, a package and
  `make slides-lock`, a version and its SHA-256 in `archiew.properties`.
- A tag beside a digest is for the reader: Docker pulls the digest, so a bump that changes the tag alone pulls the
  image it pulled before.
- The tag of the decks' base is the version of `playwright-chromium` in `package.json`, so the package, the tag,
  and the digest change together.
- A build is red on a jar the file does not hold, until `make gradle-verification` wrote it. The difference of the
  file is what a pull request shows of a new dependency.
- `make gradle-verification` adds to the file and keeps what it holds, so the line of a jar that left stays.
- The jar of a release holds SnakeYAML and Jackson: what `./archiew` checks is made of what Gradle checked.
- `make docker-lint` needs Docker, on a machine and in the pipeline.
