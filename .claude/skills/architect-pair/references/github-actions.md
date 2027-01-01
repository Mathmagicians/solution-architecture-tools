# GitHub Actions

## Shape

- A job is `env` bindings plus `run: make <target>` steps. Setup actions only where a version must be pinned.
- A secret binds to an env var of the same name: `CONFLUENCE_API_TOKEN: ${{ secrets.CONFLUENCE_API_TOKEN }}`.
- Addresses are GitHub variables, `${{ vars.X }}`; tokens are secrets, `${{ secrets.X }}`. A missing secret is an
  empty string, not an error.
- `gradle/actions/setup-gradle` with `add-job-summary: never`, so the summary carries our own tables only.
- What a run was told, an input, an output of a job, reaches a shell as a variable of its environment, `env:` and
  `"$RELEASE"`, never as `${{ }}` in the text of a `run:`. A make variable is passed on the command line,
  `make git-tag RELEASE="$RELEASE"`: one the Makefile assigns is not taken from the environment.

## Stages

The decision is `docs/adr/adr003`, The pipeline. Read it, and the sources it names, before a job is added, moved,
or given a permission. What it means for a workflow:

- Each artifact is built once, by the job that checks it, at the version it is released as. It moves to the next
  job as an artifact of the run: `make release-stage`, then `actions/upload-artifact`. Handing an artifact on
  is no publishing.
- A job after it takes the artifact with a make target, `make release-fetch RUN="$GITHUB_RUN_ID"`, which is
  `gh run download`, and builds nothing: `cd` sets up no Java. It needs `actions: read` and a token as
  `GH_TOKEN`. The same target takes the artifacts of any run to a laptop.
- A candidate is the files of its run, until `cd` publishes them. A stage knows it by its run and holds it to
  its version, which the tool says. Its name holds no `rc`: a pull request builds a `-SNAPSHOT`, and on `main`
  `ci` names the version of the release and tags the commit on its runner, `make git-tag-local`, so the jar
  says that version. A job after it takes the version as an output of `ci`, and starts no Gradle. A candidate is
  never a pre-release, and never in a registry.
- The tests play once, in `ci`, where the jar is built. A job after it plays no unit test and compiles no source.
- A runner of a machine does what only that machine does, and nothing else: a matrix of the machines, each leg
  building the executable of its machine from the staged jar and asking it for its version, `make native-check`.
  That is the whole smoke test. `fail-fast: false`, and `shell: bash` as the default of the job, which on
  Windows is the bash Git brings.
- No Java is taken from this repository. A machine without Java gets archie as a native executable, and a
  machine with Java 25 the wrapper: a zip with a runtime is never built.
- What ends up inside a file of a release is named by its version and held to its SHA-256 in the Makefile, as
  GraalVM is: `make graalvm-fetch` takes the archive, and `actions/setup-java` with `distribution: jdkfile`
  unpacks it. A setup action that is given a major alone installs the version it finds.
- An executable is named as the tool, `archie`. Where the files of several machines stand beside each other, on
  a release, the file carries the machine, and the line that takes it saves it as `archie`.
- The job that publishes holds what it took to the version it releases before it writes, `make release-check`.
- One job writes, `cd`: the tag, the release, the package, the site. It comes last, with `needs:` on every job
  before it, runs on `main` alone, and names its permissions. No other job holds a token that writes.
- A release is published with its files, in one command: `gh release create <tag> <files>` makes a draft, puts
  each file on it, and publishes it. That step makes the release: what `cd` does before it reads, and pushes
  the tag. Never a release created first and its files put after.
- A release says how to get it, and names its features: its notes open with the README's section How to get
  archie, its nugget `get-archie`, with that release where the README says the latest, and go on with the
  catalog of the release under the heading Features, the nugget `features` of its overview. `ci` stages the
  text beside the jar, and `cd` passes it as `--notes`, which `gh` puts before the notes it generates. A link
  or a button that leads to a release leads to an instruction.
- `cd` attests the files of a release before it publishes them, `actions/attest`, with the permissions
  `id-token: write` and `attestations: write`: `gh attestation verify <file> -R <owner>/<repository>` says
  which run of which commit built a file.
- The README of `main` says how to get the latest release, and names no version: a file is taken from
  `releases/latest/download/<name>`, under a name without a version. No job commits a version into the README.
- A file is where its reader takes it. What a repository or a person takes, the wrapper and the executables, is
  on the release, which asks no token. What a build takes as a dependency is a package of GitHub Packages,
  which asks one; the staged files go up as they are, `make gh-packages-publish`. Maven Central is not used.
- A release does not change. A tag, a release, and a file of a release that are there are left as they are, so a
  job run again puts what is missing. `gh release upload --clobber` deletes before it puts, and is never used.
- A target is named for what it is for, the part first, then what is read, then `check`, `stage`, `fetch`, or
  `show`: `release-stage`, `slides-mounts-check`, `disk-show`. A security check stands in the section Security
  checks of the Makefile, and its line of `make help` opens with `security:`.
- The version of a release is named in the build, so the build is serialized with the release: one
  `concurrency` group for the workflow on `main`. A group on the job that releases alone lets two merges name
  the same version. A run that waits is replaced by a newer one that waits; its commit is in the newer release.
- A stage is triggered by the result of the build before it: a job with `needs:`, or a workflow with
  `on: workflow_call`. Never two workflows on the same push where one waits for the other.
- A job never skips on `main` what it runs on a pull request: `ci` runs on every push.
- Every job has `timeout-minutes: 60`. A red job is red: no `continue-on-error`.
- An artifact loses the permissions of its files, and leaves out a hidden file unless `include-hidden-files`
  says otherwise: `.nojekyll` of the site is one. `if-no-files-found: error`, since the default is a warning.
- A job that runs on `main` alone is proven at the merge. Its make targets are played before: on a laptop, on
  the artifacts of a run of the pull request.

## Summaries and artifacts

- The step after the make target writes the summary: a table with `printf`, a text file in a fenced block.
- A plan or a report into the summary: `make <target> | tee plan.txt && result=0 || result=$?`, append the file, then
  `exit $result`, with `shell: bash` for pipefail.
- Artifacts: `actions/upload-artifact`, `if: ${{ !cancelled() && steps.<id>.outcome != 'skipped' }}`, so a red
  suite still ships its report.
- A `run:` starting with `{` needs a block scalar `run: |`, YAML reads a brace as a mapping.

## Required checks

- A required check must be reported on every pull request. A workflow filtered by `paths` leaves the check pending
  forever: the job always runs, and skips its own steps.
- A check named for a job that no longer exists blocks every merge.

## Triage

- `gh run list --workflow <file> --branch main --limit 5`, `gh run view <id> --json jobs`.
- `gh run view --log-failed` can come back empty; `gh api repos/<owner>/<repo>/actions/jobs/<job id>/logs` does not.
- The log of a red run is read before its cause is said. A cause read from the files alone is said to be so.
- Every red step of every job is read, and the same step in the runs before it: a step red in each run since a
  commit is that commit's defect.
- A make target a workflow calls is played before the push, on a laptop, and on Linux where the runner's system
  differs. A target that sends its output to `/dev/null` leaves only make's error line in the log.
- Known causes: a secret read as a variable or the reverse; a stale check name in the branch protection; a
  container that wrote as root into a folder a later step removes.
- Action versions: `gh api repos/<owner>/<action>/releases/latest --jq .tag_name`, compared with what is in use.

## Releases

- The README, Release, says how a version is named: the merge releases the next patch, the line `release=` of
  `gradle.properties` names a minor or a major, and the input `version` of the workflow the version of one run.
- A release is checked after the merge by the `verification` skill: the tag, the release with its jar, its
  wrapper, and an executable per machine, the package, and the site.
- Badges: `actions/workflows/<file>/badge.svg?branch=main` for pull-request workflows, without the branch for a
  scheduled one.

## Git over HTTPS

- A push over about a megabyte can fail with `HTTP 400`, `curl 22`. `git config http.postBuffer 157286400` raises
  the request buffer for the repository; `git config http.version HTTP/1.1` is the fallback.
