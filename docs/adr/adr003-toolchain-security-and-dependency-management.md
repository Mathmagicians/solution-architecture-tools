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
| the tool, in a repository that uses it | GitHub Releases, or the mirror of GitHub a machine names, by `./archiew` | `archiew.properties` | the SHA-256 beside the version |
| a library and a plugin of the build | Maven Central and Gradle's plugin portal, by Gradle | [`build.gradle`](../../build.gradle) | the SHA-256 of each jar and of its metadata, in [`gradle/verification-metadata.xml`](../../gradle/verification-metadata.xml) |
| Gradle | Gradle's distributions, by its wrapper | [`Makefile`](../../Makefile) | the SHA-256 Gradle publishes for the distribution |
| the base of the decks' image | Microsoft's registry | [`docs/slides/Dockerfile`](../slides/Dockerfile) | the digest of its tag |
| the packages of the decks | npm's registry, by `npm ci` in the image build | [`docs/slides/package.json`](../slides/package.json) | the hashes of [`package-lock.json`](../slides/package-lock.json) |
| Kroki, its two images | Docker Hub | [`defaults.yaml`](../../src/main/resources/dk/mathmagicians/archie/defaults.yaml), or a team's `archie.yaml` | the digest of each tag |
| hadolint | Docker Hub | [`Makefile`](../../Makefile) | the digest of its tag |
| GraalVM, which builds the executable of a machine | the releases of its builds on GitHub, by `make graalvm-fetch` | [`Makefile`](../../Makefile) | the SHA-256 GitHub shows for the archive of that machine |

### The tool, with its wrapper

`archie wrapper` writes `archiew`, `archiew.bat`, and `archiew.properties` into a repository. The properties name
the version and the SHA-256 of the jar. The wrapper downloads that jar once, and checks it against the SHA-256 on
every run.

A company sends what its machines download through a proxy, as Artifactory, which reaches GitHub by a mirror. A
machine names that mirror once, `ARCHIEW_MIRROR=<base address>/`, and the wrapper takes the jar of every
repository from there, under the path of its release. Two drivers decide where the mirror is named:

| Driver | What it asks | How the variable of the machine holds it |
|---|---|---|
| Proxies | a proxy is a fact of a company and of its machines, never of a repository | it stands on the machine: the committed files keep the public address, in a repository with a public upstream too |
| Ease of use | the one who uses the tool does the least, and does it once | it is set once, for every repository and every version of the tool; an upgrade of the wrapper changes nothing of it |

The SHA-256 holds the jar of a mirror to the jar of the release. A line `url=` of the properties still names the
jar of one repository, where it is at another address.

### The tool, as an executable

A machine without Java gets archie as one executable, which needs none: `native-image` of GraalVM builds it from
the jar. No Java is taken from this repository: a machine with a Java 25 runs the jar, by the wrapper, and a
machine without one the executable.

| The executable | By |
|---|---|
| is the jar, built again for a machine | `native-image` builds for the operating system and the processor it runs on, [Native Image](https://www.graalvm.org/latest/reference-manual/native-image/), so the executable of a machine is built on a runner of that machine, from the jar `ci` staged |
| is named as the tool | it is `archie`, and `archie.exe` on Windows. On a release the three stand beside each other, so the file of a machine carries the machine, `archie-linux-x64`, and the one who takes it saves it as `archie` |
| holds what the jar reads of itself | the settings the tool brings, its templates, and the manual are read by a name the build does not see, so the jar names them to `native-image`, in `META-INF/native-image/dk.mathmagicians.tools/archie/reachability-metadata.json` |
| starts on an older processor | it is built with `-march=compatibility`, [the options of a build](https://www.graalvm.org/latest/reference-manual/native-image/overview/Options/) |

GraalVM Community Edition is what the executable is built by, and its runtime is in the executable. The
[`Makefile`](../../Makefile) names its version and the SHA-256 of its archive for each machine, `make
graalvm-fetch` takes the archive and holds it to that SHA-256, and `actions/setup-java` unpacks the file it is
handed, `distribution: jdkfile`. The action looks up no version.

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

A container writes as the one who runs the tool, and never as root. The tool makes the folders a deck is written
into and the places a mount lands at, so Docker makes none, and it builds the image of the decks for the owner of
those folders, a user and a group by their numbers: the Dockerfile takes them as `ARG OWNER` and plays as
`USER ${OWNER}`. A make target whose container writes into the repository names its user, the one who runs
make, with `--user`.

`make docker-lint` holds every Dockerfile to hadolint, red on a warning, and the pipeline runs it. hadolint runs in
its image, without a network. hadolint is red on a last user that is root, and silent on a Dockerfile that names
no user: whom a container writes as is held on Docker, by the step of the pipeline that builds a deck,
[ADR004](adr004-what-only-docker-shows-is-proven-on-docker.md).

A team names its own the same way: another Kroki with the settings `diagrams.image` and `diagrams.mermaid-image`,
by tag and digest, as the comments of `archie.yaml` show, and the base of the Dockerfile `slidev.dockerfile` names.

### The packages of the decks, with npm

[`package.json`](../slides/package.json) names a package, and [`package-lock.json`](../slides/package-lock.json)
holds it to its hash: `npm ci` installs what the lockfile says, in the image build. `make slides-lock` writes the
lockfile, with the npm of the image the decks play in, and runs no script of a package.

### The pipeline

A build makes artifacts, and the pipeline promotes them. The job that checks a commit, `ci`, builds the jar once,
at the version it is released as, and hands it on as its artifact. The job `native` builds the executable of each
machine from that jar, on a runner of that machine, and builds no jar. One job publishes, `cd`: it takes those
artifacts as they are, and builds nothing again, so what a team downloads is what the checks ran on, byte for
byte.

| The pipeline holds | By |
|---|---|
| A build is made once | `ci` builds the jar, and on `main` the site, checks them, and stages them: `make release-stage`, the jar with the wrapper it writes, and `make gh-packages-stage`, the jar as a package. An executable is that jar, built for the machine it runs on, so a leg of `native` builds it on a runner of each machine, from the staged jar, `make native-check`. `cd` takes them all from the run, and sets up no Java |
| A runner of a machine does what only that machine does | a leg of `native` takes GraalVM and the staged jar, builds the executable, and asks it for its version. It compiles no source, starts no Gradle, and plays no unit test: the version it holds the executable to is an output of `ci` |
| A candidate is the files of its run | until `cd` publishes it, a build is a candidate: a job takes it by its run, `make release-fetch RUN=<run id>`, and holds it to its version, which the tool says: `make install-check`, `make native-check`, `make release-check`. On a pull request the version ends in `-SNAPSHOT`. On `main`, `ci` names the version of the release and tags the commit on its runner, `make git-tag-local`, before it builds, so the jar is built as that version. No name holds `rc`, and a candidate is on no release and in no registry: no repository takes one |
| The tests play once | the unit tests play in `ci`, where the jar is built. A job after it plays none: a leg of `native` asks its executable for its version, on the machine it is for, and `cd` holds what it took to the version of the release |
| Only `cd` publishes | an artifact of the run is the run's, and to hand it on is not to publish. `ci` and `native` write no tag, no release, no package, and no branch; `cd` alone writes, on `main`, after a green `ci` and a green `native`: the tag, the release, the package, and the site |
| One step makes the release | `make gh-release` is one command of `gh`, which makes a draft, puts the jar, its wrapper, and the executables on it, and publishes it, [the manual of `gh`](https://cli.github.com/manual/gh_release_create). Before it, `cd` reads, attests the files, and pushes the tag; after it, the package and the site follow. No release is out without its files |
| A file of a release is held to its build | `cd` attests the jar, the wrapper, and the executables before it publishes them, `actions/attest`: GitHub signs, as that run, which commit and which workflow built a file of that SHA-256, [artifact attestations](https://docs.github.com/en/actions/concepts/security/artifact-attestations), and `gh attestation verify <file> -R Mathmagicians/solution-architecture-tools` reads it. The job names the two permissions it takes for it, `id-token: write` and `attestations: write` |
| A release says how to get it, and names its features | its notes open with How to get archie, the section of the README, with that release where the README says the latest, and go on with the catalog of the release under the heading Features, its nugget `features`; `ci` stages the notes beside the jar. The one who lands on a release knows what to do |
| The README of `main` is right at every release | How to get archie names no version: the wrapper and an executable are taken from the latest release, `releases/latest/download`, under names without a version, `archiew` and `archie-<machine>`, [linking to releases](https://docs.github.com/en/repositories/releasing-projects-on-github/linking-to-releases). No commit writes a version into the README, and the section is right the moment a release is published |
| A file is where its reader takes it | the wrapper and the executables are on the release, which asks no token. The jar is a package of GitHub Packages too, for a build that takes archie as a dependency, and a registry asks a token to read, [the Maven registry of GitHub Packages](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-apache-maven-registry). `make gh-packages-publish` puts the staged files up as they are |
| A release does not change | a tag that is on the commit is left as it is, one on another commit is refused, and a file its release holds is left as it is, as is a version of the package the registry holds. GitHub holds a published release to it, its files and its tag, by the setting of `.github/immutable-releases.json`: a wrapper holds the jar of a version to its SHA-256. A job run again puts what is missing |
| A release has a version of its own | one run on `main` at a time: the version of a release is the next after the tag the run before it pushed, and a tag is pushed after its build is checked |
| A job may do the least it needs | a job reads the repository. A job that writes says what it writes: `cd` the tag, the release, the package, and the branch `gh-pages`, and the approval of a record its commit |
| A step runs the same everywhere | a step of a job is a make target, the one a laptop runs, [ADR001](adr001-the-tool-and-its-stack.md) |

These are the practices of release engineering, as their sources state them: only build packages once, and deploy
the same way everywhere, [the patterns of continuous delivery](https://continuousdelivery.com/implementing/patterns/);
a build and a release are apart, and a release is never changed,
[the twelve-factor app](https://12factor.net/build-release-run); a token may do the least a job needs,
[GitHub's secure use of Actions](https://docs.github.com/en/actions/reference/security/secure-use).

GitHub's own actions are trusted, and named by their major version: `actions/checkout`, `actions/setup-java`,
`actions/upload-artifact`, and `actions/attest`. Gradle's, `gradle/actions/setup-gradle`, is named by its major version too. A job
takes an artifact of its run with `gh`, which the runner brings.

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
- One job that builds, checks, tags, releases, and publishes the site: a step that is red after the tag leaves a
  release half out, and what the job built is gone with its runner.
- A job of its own that builds what it releases: what is released is then another build than the one checked.
- A job per thing that is published, one for the release and one for the site: two jobs hold a token that
  writes, where one does.
- A release that is created, and its files put on it after: the release is out without its jar until they are
  there.
- A file of a release put again: the bytes behind a version change, and a wrapper that holds the jar to its
  SHA-256 runs nothing.
- A candidate as a pre-release, or in a registry before its checks: it is published before a test says so, and
  a repository can take it.
- The unit tests on every machine, or in `cd`: a test plays once, where the jar is built.
- A zip with a Java cut by `jlink`, for a machine without Java: the repository hands out a Java, where it hands
  out the tool.
- The three executables built on one runner: `native-image` builds for the machine it runs on.
- A command beyond the version on a runner of each machine, or Gradle there: a runner of a machine does what
  only that machine does.
- GraalVM set up by a major alone, `distribution: graalvm-community`: the action installs the version it finds,
  and no SHA-256 of ours holds it.
- Oracle GraalVM, under Oracle's licence: the Community Edition is under the GPL with the Classpath Exception, as
  OpenJDK is.
- An archive per machine with `archie` in it: one more step for the one who takes it, where one line saves the
  file as `archie`.
- A signature of Apple and of Microsoft on the executables: an account, a cost, and a secret of the repository
  each, and Windows warns of a signed file too until the file has a reputation,
  [the options to sign for Windows](https://learn.microsoft.com/en-us/windows/apps/package-and-deploy/code-signing-options).
- The version written into the README, by `cd` or by the pull request: the README is wrong until that commit
  lands, and the one a jar brings names the version before.
- Maven Central: a jar for a build is a package where the repository is, on GitHub Packages.
- A jar fetched by hand as a way to get archie: the wrapper takes it, and holds it to its SHA-256.
- The mirror as a line of `archiew.properties`: the address of a company is committed, in a public repository
  too, and `archie wrapper` writes the file whole at every version.
- The address of the jar, `url=`, as the one way behind a proxy: it names a version, so every repository changes
  it at every version.
- A container that plays as root: what it writes into a folder of the repository is root's, and the one who ran
  the tool cannot remove it.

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
- A red job is run again alone: `cd` takes the artifacts of its run, as long as the run holds them, leaves what
  is there, and puts what is missing.
- The job that writes runs on `main` alone. A pull request proves `ci` and `native`, and with them the files
  a release puts out: `make release-fetch RUN=<run id>` and `make native-fetch RUN=<run id>` take them to a
  laptop.
- An executable is for a machine a runner is, and GraalVM has an archive for: Linux on x64, macOS on Apple
  silicon, and Windows on x64. Another machine has none, and runs `archiew` on its Java 25.
- A leg asks its executable for its version, and nothing else: what a command does is proven on the jar, by the
  unit tests.
- The runtime of GraalVM is in the executable: a fix of the JDK reaches it with the release built after the
  bump of GraalVM.
- The executable of Linux is linked against the C library of the machine it is built on,
  [static and mostly static executables](https://www.graalvm.org/latest/reference-manual/native-image/guides/build-static-executables/),
  so its leg runs on the older Ubuntu of the runners.
- The executables carry no signature of Apple or of Microsoft. The attestation says which build made a file, and
  macOS and Windows do not read it.
- A build that takes the package names a token, and a repository that takes the wrapper names none.
