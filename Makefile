# solution-architecture-tools: archie, a command line for a solution architect. `make` lists the targets,
# `make check` is the CI gate, `make install` puts the command line on this machine.

# the name of the command line
NAME := archie
# sh starts the wrapper: a make of Windows starts no script by itself, and sh is there on macOS and Linux too
GRADLE := sh ./gradlew
# Gradle's version and the next one, evaluated once, on first use
VERSION = $(eval VERSION := $(shell $(GRADLE) -q :version))$(VERSION)
RELEASE = $(eval RELEASE := $(shell $(GRADLE) -q :nextVersion))$(RELEASE)
# make hands a variable of the environment on to every recipe, and would call Gradle for a target that names neither
unexport VERSION RELEASE
# the logo, the one the tool's help prints
LOGO := src/main/resources/dk/mathmagicians/archie/logo.txt
# where make install puts the command line: PREFIX/lib/archie, and PREFIX/bin/archie, a script that starts it
PREFIX ?= $(HOME)/.local
# gh without its pager: a target prints and ends
GH := GH_PAGER= gh
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test gradle-verification gradle-wrapper format clean version next-version install uninstall git-tag gh-init gh-settings gh-main-protection gh-check gh-settings-check gh-main-protection-check gh-pages gh-pages-check
.PHONY: jar git-tag-local graalvm-fetch native native-check native-fetch
.PHONY: adr-check adr-decide adr-approve gh-release slides-lock docker-lint gh-pages-build gh-pages-publish
.PHONY: install-check slides-mounts-check docker-root-check disk-show
.PHONY: release-stage release-fetch release-check gh-pages-fetch
.PHONY: gh-packages-stage gh-packages-fetch gh-packages-publish

# sections are the ##@ lines, targets the ## comments
help:      ## this list, with the logo
	@cat $(LOGO)
	@printf '%s %s\n' "$(NAME)" "$(VERSION)"
	@sed -nE 's/^##@ (.*)/\n\1/p; s/^([a-z-]+):.*## *(.*)/  \1\t\2/p' $(MAKEFILE_LIST) | expand -t 22
	@echo

##@ Build, the CI gate
check: build   ## the build, what the pipeline runs

build:     ## format the Java sources that are off, compile, unit tests, jar; with CI set the formatting is checked only
	@$(GRADLE) build

test:      ## unit tests
	@$(GRADLE) test

# Gradle holds every build to this file once it is there. The tasks are the ones the targets of this file run, so
# what a task resolves while it runs is in it; a run adds to the file and keeps what it holds
gradle-verification:   ## write gradle/verification-metadata.xml, the SHA-256 of every jar the build resolves and of its metadata; after a change of a dependency, a plugin, or Gradle
	@$(GRADLE) -q --write-verification-metadata sha256 build installDist runnableJar
	@echo "gradle/verification-metadata.xml, $$(grep -c '<sha256 ' gradle/verification-metadata.xml) checksums"

# Gradle, by its version and the SHA-256 Gradle publishes for that binary-only ZIP, and a bump changes both:
# https://gradle.org/release-checksums/. Gradle's task writes them into the wrapper, which holds a download to it
GRADLE_VERSION := 9.7.1
GRADLE_SHA256 := acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a

gradle-wrapper:   ## write the Gradle wrapper for GRADLE_VERSION, held to GRADLE_SHA256; after a bump of the two
	@$(GRADLE) -q wrapper --gradle-version $(GRADLE_VERSION) --gradle-distribution-sha256-sum $(GRADLE_SHA256)
	@grep -E '^distribution(Url|Sha256Sum)=' gradle/wrapper/gradle-wrapper.properties

format:    ## format the Java sources in place, without a build
	@$(GRADLE) spotlessApply

clean:     ## remove build output
	@$(GRADLE) clean

version:   ## Gradle's, from git tags: 1.2.3 at tag v1.2.3, 1.2.4-SNAPSHOT after it, or the release gradle.properties names while it is above that
	@echo $(VERSION)

next-version:   ## the SNAPSHOT without its suffix
	@echo $(RELEASE)

##@ The command line
# PREFIX/bin/archie is a script, since a link is a copy in the bash of Windows, and a copy of the launcher does
# not find its jars. A link an older install left is removed first: written through, it would hit the launcher
install:   ## build archie from this checkout and put it under PREFIX, default ~/.local: PREFIX/lib/archie, and PREFIX/bin/archie, which is to be on the path
	@$(GRADLE) -q installDist
	@mkdir -p "$(PREFIX)/lib" "$(PREFIX)/bin"
	@rm -rf "$(PREFIX)/lib/$(NAME)" "$(PREFIX)/bin/$(NAME)"
	@cp -R build/install/$(NAME) "$(PREFIX)/lib/$(NAME)"
	@printf '#!/bin/sh\nexec "%s" "$$@"\n' "$(PREFIX)/lib/$(NAME)/bin/$(NAME)" > "$(PREFIX)/bin/$(NAME)"
	@chmod +x "$(PREFIX)/bin/$(NAME)"
	@echo "$(PREFIX)/bin/$(NAME)"

install-check: install   ## make install, then ask the command line under PREFIX for its help and its version, held to the version of this build
	@"$(PREFIX)/bin/$(NAME)" help
	@said=$$("$(PREFIX)/bin/$(NAME)" --version); test "$$said" = "$(NAME) $(VERSION)" || { echo "the command line says $$said, and this build is $(NAME) $(VERSION)"; exit 1; }
	@echo "$(PREFIX)/bin/$(NAME) is $(NAME) $(VERSION)"

uninstall:   ## remove what make install put under PREFIX
	@rm -rf "$(PREFIX)/lib/$(NAME)" "$(PREFIX)/bin/$(NAME)"

##@ The files of a release, the jar, its wrapper, and the executable of each machine: ci builds, checks, and stages the jar and its wrapper, a leg of the job native builds an executable from that jar, and cd releases them
JAR = build/distributions/$(NAME)-$(VERSION).jar

jar:   ## the tool as one jar that java -jar runs on a Java 25, build/distributions/archie-<version>.jar: what ./archiew downloads; then its version, said by the jar
	@$(GRADLE) -q runnableJar
	@java -jar $(JAR) --version
	@echo "$(JAR), $$(du -h $(JAR) | cut -f1)"

# the folder they are staged in, and the names a run of the workflow cicd holds them and the site under, which
# cicd.yaml types too: the executable of a machine is the artifact archie-<machine>
STAGED_FILES := build/staged
ARTIFACT := archie
SITE_ARTIFACT := site
# the wrapper a repository takes with one line: the three files archie wrapper writes, the last one with the
# version and the SHA-256 of the jar
PROPERTIES := archiew.properties
WRAPPER := archiew archiew.bat $(PROPERTIES)
# the machines a release brings an executable for, each built on a runner of its kind, which cicd.yaml types too
MACHINES := linux-x64 macos-aarch64 windows-x64
# the executable is archie, and archie.exe on Windows. A release holds the three beside each other, so the file of
# a machine carries the machine in its name there, and the one who takes it saves it as archie
exe = $(if $(filter windows-%,$(1)),.exe)
native-file = $(NAME)-$(1)$(call exe,$(1))
# what a release says of itself: how to get it, and its features. Each text has one home: the README, its nugget
# get-archie, and the overview of the release under docs/releases, its nugget features. The README names the
# latest release and takes a file from it, so it names no version; the notes of a release name that release
NOTES := $(STAGED_FILES)/release-notes.md
GET_ARCHIE := README.md\#get-archie
LATEST := releases/latest
THIS_RELEASE = s|$(LATEST)/download|releases/download/v$(VERSION)|g; s|$(LATEST)|releases/tag/v$(VERSION)|g
# the overview of a release is the one of its minor, which holds its patches too, in docs/releases or archived
MINOR = $(word 1,$(subst ., ,$(VERSION))).$(word 2,$(subst ., ,$(VERSION))).0
OVERVIEW = $(firstword $(wildcard docs/releases/release-$(MINOR)/release-$(MINOR).md docs/releases/archived/release-$(MINOR)/release-$(MINOR).md))
# a link of the overview leads to a file beside it: in the notes of a release it leads to that file at the tag
AT_ITS_TAG = s|](\([^\#):][^):]*\))|](https://github.com/$(GITHUB_REPO)/blob/v$(VERSION)/$(dir $(OVERVIEW))\1)|g
# the jar, the wrapper, and the executable of each machine
RELEASE_FILES = $(addprefix $(STAGED_FILES)/,$(NAME)-$(RELEASE).jar $(WRAPPER) $(foreach machine,$(MACHINES),$(call native-file,$(machine))))
# a target that takes from a run is told which
a-run = test -n "$(RUN)" || { echo "RUN names the run of the workflow cicd: make $@ RUN=<run id>"; exit 1; }

release-stage: jar   ## the files of a release ci builds, into build/staged: the jar of this build, after its check, the wrapper that jar writes, and the notes of the release, how to get archie, the section of the README, with this version where the README says the latest, and the features, the catalog of the release; ci hands the folder to its run
	@rm -rf $(STAGED_FILES) && mkdir -p $(STAGED_FILES) && cp $(JAR) $(STAGED_FILES)
	@cd $(STAGED_FILES) && java -jar $(notdir $(JAR)) wrapper > /dev/null
	@$(tool) nugget $(GET_ARCHIE) | sed '$(THIS_RELEASE)' > $(NOTES)
	@test -s $(NOTES) || { echo "README.md has no nugget get-archie: a release says how to get it"; exit 1; }
	@test -n "$(OVERVIEW)" || { echo "docs/releases has no release-$(MINOR)/release-$(MINOR).md: a release names its features"; exit 1; }
	@features=$$($(TOOL) nugget $(OVERVIEW)\#features | sed '$(AT_ITS_TAG)') && test -n "$$features" || { echo "$(OVERVIEW) has no nugget features: a release names its features"; exit 1; }; \
	 printf '\n## Features\n\n%s\n' "$$features" >> $(NOTES)
	@ls -lh $(STAGED_FILES)

release-fetch:   ## the files of a release as the run RUN of the workflow cicd staged them, into build/staged, where a leg of the job native builds an executable from the jar and cd releases it, and neither builds a jar; it needs gh, with a token that reads the run
	@$(a-run)
	@rm -rf $(STAGED_FILES) && $(GH) run download $(RUN) --repo $(GITHUB_REPO) --name $(ARTIFACT) --dir $(STAGED_FILES)
	@ls -lh $(STAGED_FILES)

release-check:   ## red when build/staged does not hold the jar of the version v<RELEASE>, the wrapper that names that version and the SHA-256 of its jar, and the notes of that release, how to get it and its features: what is released is what was staged under that version
	@test -f $(STAGED_FILES)/$(NAME)-$(RELEASE).jar || { echo "$(STAGED_FILES) holds no $(NAME)-$(RELEASE).jar, it holds: $$(ls $(STAGED_FILES) 2>/dev/null | tr '\n' ' ')"; exit 1; }
	@for file in $(WRAPPER); do test -f $(STAGED_FILES)/$$file || { echo "$(STAGED_FILES) holds no $$file, a file of the wrapper"; exit 1; }; done
	@grep -qx 'version=$(RELEASE)' $(STAGED_FILES)/$(PROPERTIES) || { echo "$(PROPERTIES) does not name the version $(RELEASE): $$(grep '^version=' $(STAGED_FILES)/$(PROPERTIES))"; exit 1; }
	@grep -qxE 'sha256=[0-9a-f]{64}' $(STAGED_FILES)/$(PROPERTIES) || { echo "$(PROPERTIES) names no SHA-256 of the jar: without it ./archiew runs nothing"; exit 1; }
	@grep -qF "releases/download/v$(RELEASE)/" $(NOTES) 2>/dev/null || { echo "$(NOTES) does not say how to get the release v$(RELEASE)"; exit 1; }
	@grep -qx '## Features' $(NOTES) || { echo "$(NOTES) does not name the features of the release"; exit 1; }
	@echo "$(STAGED_FILES) holds the jar of $(RELEASE), its wrapper, and the notes of that release"

##@ The executable: archie as one file that needs no Java, built from the staged jar by GraalVM, on a machine of its kind
# GraalVM Community Edition, of Oracle and its contributors, GPL-2.0 with the Classpath Exception. What it builds
# holds its runtime, so it is named by its version and held to the SHA-256 GitHub shows for the archive of a
# machine, and a bump changes them all: https://github.com/graalvm/graalvm-ce-builds/releases
GRAALVM := 25.6.5.1
GRAALVM_JDK := 25i6-25.0.5.1
GRAALVM_SHA256_linux-x64 := d792848db26f1602f0a5cf2cd9279d9a652d32ab450d891ce616c9ca67e359d0
GRAALVM_SHA256_macos-aarch64 := 19ef5175f18fe2a957a5ec4cc3dd263a164e88ae621cf80ee1c715ede72469f0
GRAALVM_SHA256_windows-x64 := 1f534c46337f838880553c47f973a3d769b4058036288afcec930e2abddf06a1
# the machine make runs on, as MACHINES names one; a leg of the pipeline names its own
MACHINE ?= $(if $(filter Darwin,$(shell uname -s)),macos,$(if $(filter Linux,$(shell uname -s)),linux,windows))-$(if $(filter arm64 aarch64,$(shell uname -m)),aarch64,x64)
# its archive, a zip for Windows, and the file it is kept as, whose two names cicd.yaml types too
ZIPPED = $(if $(filter windows-%,$(MACHINE)),zip,tar.gz)
GRAALVM_ARCHIVE = graalvm-community-jdk-$(GRAALVM_JDK)_$(MACHINE)_bin.$(ZIPPED)
GRAALVM_FILE = build/graalvm.$(ZIPPED)
GRAALVM_SHA256 = $(GRAALVM_SHA256_$(MACHINE))

# the SHA-256 is taken as archiew takes the one of its jar
graalvm-fetch:   ## take the GraalVM that builds the executable of this machine, its archive as build/graalvm.tar.gz, a zip on Windows, held to the SHA-256 this file names; red on another SHA-256, and for a machine this file names no GraalVM for
	@test -n "$(GRAALVM_SHA256)" || { echo "the Makefile names no GraalVM for $(MACHINE): an executable is built for $(MACHINES)"; exit 1; }
	@mkdir -p $(dir $(GRAALVM_FILE))
	@curl -fsSL -o $(GRAALVM_FILE) https://github.com/graalvm/graalvm-ce-builds/releases/download/graal-$(GRAALVM)/$(GRAALVM_ARCHIVE)
	@got=$$( (sha256sum $(GRAALVM_FILE) 2> /dev/null || shasum -a 256 $(GRAALVM_FILE)) | cut -d' ' -f1); \
	 test "$$got" = "$(GRAALVM_SHA256)" || { rm -f $(GRAALVM_FILE); echo "$(GRAALVM_ARCHIVE) has the SHA-256 $$got, and the Makefile says $(GRAALVM_SHA256)"; exit 1; }
	@echo "$(GRAALVM_FILE) is GraalVM $(GRAALVM) for $(MACHINE)"

# native-image is a script of cmd on Windows, which bash starts by its whole name
NATIVE_IMAGE = native-image$(if $(filter windows-%,$(MACHINE)),.cmd)
# the jar the executable is built from, and the executable where it is built
STAGED_JAR = $(STAGED_FILES)/$(NAME)-$(VERSION).jar
NATIVE = build/native/$(NAME)$(call exe,$(MACHINE))

# -march=compatibility, so the executable starts on a processor older than the one it is built on
native:   ## archie as the executable of this machine, build/native/archie: GraalVM builds it from the jar build/staged holds, which make release-stage staged or make release-fetch took, and compiles no source; it needs native-image of GraalVM on the path, and the C compiler of the machine
	@test -f $(STAGED_JAR) || { echo "$(STAGED_FILES) holds no $(notdir $(STAGED_JAR)): make release-stage stages the jar of this checkout, and make release-fetch RUN=<run id> takes the one a run staged"; exit 1; }
	@mkdir -p $(dir $(NATIVE))
	@$(NATIVE_IMAGE) --version
	@$(NATIVE_IMAGE) -march=compatibility -jar $(STAGED_JAR) -o build/native/$(NAME)
	@echo "$(NATIVE), $$(du -h $(NATIVE) | cut -f1)"

# cmd ends a line with a carriage return, which is no part of the version
native-check: native   ## make native, then ask the executable for its version, held to the version of the jar it is built from, and name it as a release holds it, build/native/archie-<machine>
	@said=$$($(NATIVE) --version | tr -d '\r'); test "$$said" = "$(NAME) $(VERSION)" || { echo "the executable says $$said, and its jar is $(NAME) $(VERSION)"; exit 1; }
	@cp $(NATIVE) build/native/$(call native-file,$(MACHINE))
	@echo "build/native/$(call native-file,$(MACHINE)) is $(NAME) $(VERSION)"

native-fetch:   ## the executable of each machine of MACHINES, as the run RUN of the workflow cicd built it and asked it for its version on a runner of that kind, into build/staged beside the jar; red when a machine has none
	@$(a-run)
	@for machine in $(MACHINES); do $(GH) run download $(RUN) --repo $(GITHUB_REPO) --name $(ARTIFACT)-$$machine --dir $(STAGED_FILES) || exit 1; done
	@ls -lh $(STAGED_FILES)

##@ The package: the jar on GitHub Packages, for a build that takes archie as a dependency; staged by ci, published by cd
# the folder it is staged in, a Maven repository of files, which build.gradle names too, and the name a run holds
# it under
STAGED_PACKAGE := build/staged-package
PACKAGE_ARTIFACT := package
# the Maven registry of the repository on GitHub Packages
PACKAGES = https://maven.pkg.github.com/$(shell echo $(GITHUB_REPO) | tr A-Z a-z)

gh-packages-stage:   ## the jar of this build as the package dk.mathmagicians.tools:archie, with its POM, into build/staged-package, a Maven repository of files; nothing is published, and ci hands the folder to its run
	@rm -rf $(STAGED_PACKAGE)
	@$(GRADLE) -q publishArchiePublicationToStagedRepository
	@find $(STAGED_PACKAGE) -type f | sort

gh-packages-fetch:   ## the package the run RUN of the workflow cicd staged, into build/staged-package; it needs gh, with a token that reads the run
	@$(a-run)
	@rm -rf $(STAGED_PACKAGE) && $(GH) run download $(RUN) --repo $(GITHUB_REPO) --name $(PACKAGE_ARTIFACT) --dir $(STAGED_PACKAGE)
	@find $(STAGED_PACKAGE) -type f | sort

# A version is the folder of the staged repository that holds its POM. Its files go up as they are, each with a
# PUT, as a Maven client sends them. A version the registry holds is left as it is, and so is a file it refuses as
# there already, 409. The registry writes the list of the versions itself, so the staged one stays behind, and the
# list is asked for at the end: it names the version, or the target is red. The checksums sha256 and sha512 are
# sent and may be refused, as Gradle sends them
gh-packages-publish:   ## publish the package build/staged-package holds to GitHub Packages, the files as they are staged; a SNAPSHOT is refused, and a version that is there is left as it is; it needs GITHUB_ACTOR and GITHUB_TOKEN, a token that writes packages, or gh logged in
	@test -d $(STAGED_PACKAGE) || { echo "no staged package in $(STAGED_PACKAGE): make gh-packages-stage, or make gh-packages-fetch RUN=<run id>"; exit 1; }
	@actor=$${GITHUB_ACTOR:-$$($(GH) api user -q .login)}; token=$${GITHUB_TOKEN:-$$($(GH) auth token)}; cd $(STAGED_PACKAGE) && \
	 for pom in $$(find . -name '*.pom' | sed 's|^\./||' | sort); do \
	   folder=$$(dirname $$pom); version=$$(basename $$folder); \
	   case $$version in *-SNAPSHOT) echo "$$version is no release: a package is published under the version of a release"; exit 1;; esac; \
	   held=$$(curl -s -o /dev/null -w '%{http_code}' -u "$$actor:$$token" -I $(PACKAGES)/$$pom); \
	   if [ "$$held" = 200 ]; then echo "$(NAME) $$version is on GitHub Packages, and stays as it is"; else \
	     for file in $$(find $$folder -type f | sort); do \
	       code=$$(curl -s -o /dev/null -w '%{http_code}' -u "$$actor:$$token" --upload-file $$file $(PACKAGES)/$$file); \
	       case $$code:$$file in 2*|409:*|*.sha256|*.sha512) ;; *) echo "GitHub Packages answers $$code to $$file"; exit 1;; esac; \
	     done; \
	     curl -s --fail -u "$$actor:$$token" $(PACKAGES)/$$(dirname $$folder)/maven-metadata.xml | grep -q "<version>$$version</version>" \
	       || { echo "GitHub Packages does not list $(NAME) $$version"; exit 1; }; \
	     echo "$(NAME) $$version is published to $(PACKAGES)"; \
	   fi; \
	 done

##@ The decks of docs/slides/
# the command line of this checkout, built before a target runs it
TOOL := build/install/$(NAME)/bin/$(NAME)
tool = $(GRADLE) -q installDist && $(TOOL)
# the site GitHub Pages serves, and the path it is served under: /<repository>/
SITE := build/site
# the folder of the decks, as the tool has it when no setting names another
DECKS := docs/slides
BASE = /$(notdir $(GITHUB_REPO))/

# the base of the decks' image, by its tag and its digest: the Dockerfile is its one home
DECKS_BASE = mcr.microsoft.com/$(shell sed -n 's/^FROM $${MCR}//p' $(DECKS)/Dockerfile)

slides-lock:   ## write $(DECKS)/package-lock.json from $(DECKS)/package.json, with the npm of the image the decks play in; after a change to package.json
	@docker run --rm --user $$(id -u):$$(id -g) -e HOME=/tmp -v $(CURDIR)/$(DECKS):/slides -w /slides --entrypoint npm $(DECKS_BASE) install --package-lock-only --ignore-scripts --no-audit --no-fund

# what only Docker shows, ADR004 of docs/adr: the deck keeps a picture in its folder and takes a drawing, so its
# site holds both where the mounts landed
DECK := archies-journey

slides-mounts-check: install   ## make install, then build the deck archies-journey on Docker with that command line, and hold its site to what the mounts of a deck bring, the picture its folder keeps and the drawing it gets; it needs Docker
	@"$(PREFIX)/bin/$(NAME)" slidev build $(DECK)
	@test -f $(SITE)/$(DECK)/images/archies-glasses.svg || { echo "the site of $(DECK) has no images/archies-glasses.svg, the picture its folder keeps"; exit 1; }
	@test -f $(SITE)/$(DECK)/diagrams/$(DECK).svg || { echo "the site of $(DECK) has no diagrams/$(DECK).svg, the drawing it gets"; exit 1; }
	@echo "$(SITE)/$(DECK), with its picture and its drawing"

##@ Security checks
# a container that plays as root leaves root's files in the folders it is given, ADR003 of docs/adr: on Linux the
# owner of a file a container wrote is the user the container played as
docker-root-check:   ## security: red when a file under build belongs to another than the one who runs make, as a container that wrote as root leaves it; after a deck was built on Docker, make slides-mounts-check
	@test -d $(SITE)/$(DECK) || { echo "no deck built on Docker under $(SITE): make slides-mounts-check builds one"; exit 1; }
	@others=$$(find build ! -user $$(id -u) | head -3); test -z "$$others" || { echo "a container wrote as another than the one who ran it:"; echo "$$others"; exit 1; }
	@echo "every file under build belongs to $$(id -un): no container wrote as root"

##@ The Dockerfiles
# hadolint, the hadolint project's linter of Dockerfiles, GPL-3.0: its image of Docker Hub, named by its tag and
# the digest of that tag, run without a network, since it reads the file it is handed and nothing else
HADOLINT := hadolint/hadolint:v2.16.1@sha256:e34c5043282e5d76212d5aff8e0cf002fb9348d6ccf19bd487b4a4675a16ff6d
DOCKERFILES := $(DECKS)/Dockerfile

docker-lint:   ## hold every Dockerfile against hadolint's rules, each printed with its findings; red on a warning or an error
	@status=0; for file in $(DOCKERFILES); do echo "$$file"; docker run --rm -i --network none $(HADOLINT) hadolint --failure-threshold warning - < $$file || status=1; done; exit $$status

disk-show:   ## print the room left on the disk of this machine, and what Docker holds on it: the pipeline prints it at the end of a job
	@df -h / && docker system df

##@ The site GitHub Pages serves

# a text as a page of HTML holds it
AS_HTML := sed 's/&/\&amp;/g; s/</\&lt;/g'

# the line that gets archie into a repository has one home, the README, under How to get archie: the page takes
# it from there, as it is. It takes the wrapper from the latest release, and names no version
GET = grep -m1 '$(LATEST)/download' README.md | sed 's/^ *//' | $(AS_HTML)

# .nojekyll has Pages serve the files as they are; the page at BASE has the button that copies the line that gets
# archie, and lists the decks by their titles
gh-pages-build:   ## the site GitHub Pages serves, under build/site: every deck as a static site of its own, served under /<repository>/, and a page that lists them and hands out the line that gets archie
	@rm -rf $(SITE) && mkdir -p $(SITE) && touch $(SITE)/.nojekyll
	@$(tool) slidev build --base $(BASE)
	@get=$$($(GET)); test -n "$$get" || { echo "README.md has no line that gets archie from the latest release"; exit 1; }; \
	 { echo '<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">'; \
	   echo '<meta name="color-scheme" content="light dark"><title>archie</title>'; \
	   echo '<body style="font-family: system-ui, sans-serif; max-width: 44rem; margin: 3rem auto; padding: 0 1rem">'; \
	   echo '<pre>'; $(AS_HTML) $(LOGO); echo '</pre>'; \
	   echo '<p><button onclick="navigator.clipboard.writeText(document.getElementById(&quot;get&quot;).textContent); this.textContent = &quot;Copied: paste it in your repository ✨&quot;" style="padding: 0.8rem 1.6rem; border: none; border-radius: 2rem; background: #2f7d4f; color: white; font: inherit; font-weight: 600; cursor: pointer">I want Archie ✨</button></p>'; \
	   echo '<pre id="get" style="white-space: pre-wrap; word-break: break-all; padding: 1rem; border: 1px solid #8884; border-radius: 0.5rem">'"$$get"'</pre>'; \
	   echo '<p>Run it in your repository: it takes <code>archiew</code>, and <code>./archiew help</code> is Archie, on your Java 25.</p>'; \
	   echo '<p>A machine without Java 25 takes archie as one executable: <a href="https://github.com/$(GITHUB_REPO)#how-to-get-archie">How to get archie</a>.</p><ul>'; \
	   for d in $(DECKS)/*.md; do n=$$(basename $$d .md); echo "<li><a href=\"$$n/\">$$(sed -n 's/^title: *//p' $$d | sed -n 1p)</a></li>"; done; \
	   echo '</ul><p><a href="https://github.com/$(GITHUB_REPO)">The source</a></p></body></html>'; } > $(SITE)/index.html
	@echo "$(SITE), built to be served under $(BASE)"

gh-pages-fetch:   ## the site the run RUN of the workflow cicd built, into build/site; it needs gh, with a token that reads the run
	@$(a-run)
	@rm -rf $(SITE) && $(GH) run download $(RUN) --repo $(GITHUB_REPO) --name $(SITE_ARTIFACT) --dir $(SITE)
	@echo "$(SITE), as the run $(RUN) built it"

# a commit of build/site on top of the branch, made without a checkout; a site that is the same is left as it is.
# It publishes the site that is there and builds none: what a run built and checked is what is served
gh-pages-publish:   ## publish build/site, as make gh-pages-build built it or make gh-pages-fetch took it, as the content of the branch gh-pages on origin, which GitHub Pages serves; no branch is checked out
	@test -f $(SITE)/index.html && test -f $(SITE)/.nojekyll || { echo "no site under $(SITE): make gh-pages-build builds it, and make gh-pages-fetch RUN=<run id> takes the one a run built"; exit 1; }
	@git fetch -q origin gh-pages 2>/dev/null || true
	@cd $(SITE) && export GIT_DIR=$(CURDIR)/.git GIT_WORK_TREE=. GIT_INDEX_FILE=$$(mktemp -u) \
	  && git add -A -f . && tree=$$(git write-tree) && rm -f $$GIT_INDEX_FILE \
	  && parent=$$(git rev-parse -q --verify origin/gh-pages || true) \
	  && if [ -n "$$parent" ] && [ "$$tree" = "$$(git rev-parse "$$parent^{tree}")" ]; then echo "the branch gh-pages holds the site already"; \
	     else commit=$$(git commit-tree $$tree $${parent:+-p $$parent} -m "site: published from $$(git rev-parse --short HEAD)") \
	       && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is at $$commit"; fi
	@echo "GitHub Pages serves it within a minute, at:"
	@$(MAKE) --no-print-directory gh-pages-check

##@ The decision records in a pull request, with the tool of this checkout; ADR_RECORDS is their folder, ADR_DRAFT their word for a draft
# the folder of the records: the one the setting adr.records of archie.yaml names, or the tool brings
ADR_RECORDS ?= docs/adr
# the word a record says as a draft: the one the setting adr.draft of archie.yaml names, or the tool brings
ADR_DRAFT ?= Draft
# the branch a pull request goes to, and the numbers of the records the pull request changes
BASE_REF ?= main
CHANGED_RECORDS = $(shell git diff --name-only origin/$(BASE_REF)...HEAD -- $(ADR_RECORDS) | sed -nE 's|.*/adr0*([0-9]+)-[^/]*\.md$$|\1|p')

adr-check:   ## red when a record the pull request changes says Draft, the word of ADR_DRAFT: its author runs archie adr review, and commits
	@$(GRADLE) -q installDist
	@draft=$$($(TOOL) adr list | awk -F'\t' -v changed=" $(CHANGED_RECORDS) " -v draft="$(ADR_DRAFT)" '$$2 == draft && index(changed, " " ($$1 + 0) " ") { print $$1 }'); \
	  [ -z "$$draft" ] || { for n in $$draft; do echo "the record $$n says $(ADR_DRAFT): archie adr review $$n, and commit"; done; exit 1; }
	@echo "the records of the pull request: $(or $(strip $(CHANGED_RECORDS)),none), none says $(ADR_DRAFT)"

adr-decide:   ## the records the pull request changes become Decided, approved by APPROVER, as @<user>; nothing is committed
	@$(if $(APPROVER),,$(error APPROVER=@<user>: who approved the pull request))
	@$(if $(strip $(CHANGED_RECORDS)),$(tool) adr decide --approver "$$APPROVER" -- $(CHANGED_RECORDS),echo "the pull request changes no record")

# the one who approves is the author of the commit, and whoever runs the target the one who commits it; a pipeline
# of any kind calls this target with what its event says of the approval. A recipe reads the branch and the approver
# from its environment, as $$HEAD_REF: pasted into the line, a name with $(...) in it would run as a command
adr-approve: adr-decide   ## an approval as a commit on the branch of the pull request: the records it changes say Decided, approved by APPROVER, committed with APPROVER_NAME and APPROVER_EMAIL as the author, and pushed to HEAD_REF
	@$(if $(and $(APPROVER_NAME),$(APPROVER_EMAIL),$(HEAD_REF)),,$(error APPROVER_NAME, APPROVER_EMAIL, and HEAD_REF: the author of the commit, and the branch of the pull request))
	@if git diff --quiet -- "$(ADR_RECORDS)"; then echo "no record changed, nothing to commit"; \
	  else git add "$(ADR_RECORDS)" \
	    && GIT_AUTHOR_NAME="$$APPROVER_NAME" GIT_AUTHOR_EMAIL="$$APPROVER_EMAIL" git commit -q -m "adr: decided, approved by $$APPROVER" \
	    && git push -q origin "HEAD:$$HEAD_REF" && echo "committed and pushed to $$HEAD_REF: decided, approved by $$APPROVER"; fi

##@ Repository, git tags and GitHub settings
# The repository on GitHub is created once, by hand, and no target does it:
#   git init -b main
#   gh repo create Mathmagicians/solution-architecture-tools --public --source=. --remote=origin
gh-init: gh-settings gh-main-protection gh-pages   ## the settings of the repository on GitHub, the protection of main, and GitHub Pages on the branch gh-pages, after the first push; run again, it applies them again

# immutable releases take no body: the file says on or off, and the setting is put or deleted
gh-settings:   ## apply .github/repository.json to the repository on GitHub: how a pull request merges, what the repository offers; and .github/immutable-releases.json: a release that is published keeps its files and its tag; then print them as GitHub holds them
	@$(GH) api --silent --method PATCH repos/$(GITHUB_REPO) --input .github/repository.json
	@if grep -q '"enabled": true' .github/immutable-releases.json; then method=PUT; else method=DELETE; fi; \
	 $(GH) api --silent --method $$method repos/$(GITHUB_REPO)/immutable-releases
	@$(MAKE) --no-print-directory gh-settings-check

gh-main-protection:   ## apply .github/branch-protection.json to main; main is on GitHub, after the first push; then print the protection as GitHub holds it
	@$(GH) api --silent --method PUT repos/$(GITHUB_REPO)/branches/main/protection --input .github/branch-protection.json
	@$(MAKE) --no-print-directory gh-main-protection-check

# Pages serves a branch that is there: where origin has no gh-pages, an empty commit starts it, made without a
# checkout, and make gh-pages-publish puts the site on top
gh-pages:   ## have GitHub Pages serve the branch gh-pages, as .github/pages.json says, and start the branch, empty, where origin has none; then print where the site is
	@git ls-remote --exit-code -q origin gh-pages > /dev/null 2>&1 || { tree=$$(git hash-object -w -t tree /dev/null) \
	  && commit=$$(git commit-tree $$tree -m "site: the branch GitHub Pages serves") \
	  && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is on origin, empty"; }
	@$(GH) api --silent --method POST repos/$(GITHUB_REPO)/pages --input .github/pages.json 2>/dev/null || $(GH) api --silent --method PUT repos/$(GITHUB_REPO)/pages --input .github/pages.json
	@$(MAKE) --no-print-directory gh-pages-check

gh-pages-check:   ## where GitHub Pages serves the site, with a line per deck, and from which branch; red when Pages is off
	@$(GH) api repos/$(GITHUB_REPO)/pages --jq '"pages: \(.html_url)", "  branch: \(.source.branch)", "  folder: \(.source.path)", "  status: \(.status)"'
	@url=$$($(GH) api repos/$(GITHUB_REPO)/pages --jq .html_url) && for d in $(DECKS)/*.md; do echo "  deck: $$url$$(basename $$d .md)/"; done

gh-check: gh-settings-check gh-main-protection-check gh-pages-check   ## the settings and the protection of main as GitHub holds them, a line each; nothing is changed

gh-settings-check:   ## the settings of the repository as GitHub holds them, a line each
	@$(GH) api repos/$(GITHUB_REPO) --jq '"$(GITHUB_REPO), \(.visibility)", "  description: \(.description)", "  wiki: \(.has_wiki)", "  projects: \(.has_projects)", "  squash merge: \(.allow_squash_merge)", "  merge commit: \(.allow_merge_commit)", "  rebase merge: \(.allow_rebase_merge)", "  auto merge: \(.allow_auto_merge)", "  delete branch on merge: \(.delete_branch_on_merge)"'
	@$(GH) api repos/$(GITHUB_REPO)/immutable-releases --jq '"  immutable releases: \(.enabled)"' 2>/dev/null || echo "  immutable releases: false"

gh-main-protection-check:   ## the protection of main as GitHub holds it, a line each; red when main is not protected
	@$(GH) api repos/$(GITHUB_REPO)/branches/main/protection --jq '"main is protected", "  required checks: \(.required_status_checks.contexts | join(", "))", "  branch up to date before merge: \(.required_status_checks.strict)", "  admins included: \(.enforce_admins.enabled)", "  approving reviews: \(.required_pull_request_reviews.required_approving_review_count)", "  linear history: \(.required_linear_history.enabled)", "  force push: \(.allow_force_pushes.enabled)", "  deletions: \(.allow_deletions.enabled)"'

# a build on a tagged commit says the version of the tag: the pipeline tags on the runner, builds and checks, and
# pushes the tag when the build is green
git-tag-local:   ## tag v<RELEASE> on HEAD, on this machine only, so a build says the version it is released as; a tag that is on HEAD is left as it is, and one on another commit is refused
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || git tag -a v$(RELEASE) -m "release $(RELEASE)"
	@test "$$(git rev-parse 'v$(RELEASE)^{commit}')" = "$$(git rev-parse HEAD)" || { echo "v$(RELEASE) is on another commit than HEAD: a version is released from one commit"; exit 1; }

git-tag: git-tag-local   ## tag v<RELEASE> on HEAD and push it; a tag that is on HEAD is left as it is, and one on another commit is refused; RELEASE defaults to the version of a tagged HEAD, else the next
	@git push -q origin v$(RELEASE)

# a release is published with its files, and does not change after: a wrapper holds the jar of a version to its
# SHA-256. gh release create with files makes a draft, puts each file on it, and publishes it. A release that is
# there, a draft a run left or one without a file, gets what it misses and is published; a file it holds stays.
# Its notes open with how to get it, so the one who lands on a release knows what to do, and name its features;
# gh adds what changed
gh-release: release-check   ## publish the release v<RELEASE> on GitHub Releases with the files build/staged holds, the jar, its wrapper, and the executable of each machine, as a run checked and staged them, and with how to get archie and its features as its notes; the tag is there, make git-tag; red before it writes when a file is missing, and a file a release holds is left as it is
	@files="$(RELEASE_FILES)"; \
	 for file in $$files; do test -f $$file || { echo "$(STAGED_FILES) holds no $$(basename $$file): make release-fetch and make native-fetch, with RUN=<run id>, take the files a run staged"; exit 1; }; done; \
	 if $(GH) release view v$(RELEASE) > /dev/null 2>&1; then \
	   held=$$($(GH) release view v$(RELEASE) --json assets --jq '.assets[].name') || exit 1; \
	   for file in $$files; do name=$$(basename $$file); \
	     if echo "$$held" | grep -qxF "$$name"; then echo "$$name is on the release, and stays as it is"; \
	     else $(GH) release upload v$(RELEASE) $$file || exit 1; fi; done; \
	   draft=$$($(GH) release view v$(RELEASE) --json isDraft --jq .isDraft) || exit 1; \
	   if [ "$$draft" = true ]; then $(GH) release edit v$(RELEASE) --draft=false > /dev/null || exit 1; fi; \
	 else $(GH) release create v$(RELEASE) $$files --verify-tag --title "$(NAME) $(RELEASE)" --notes "$$(cat $(NOTES))" --generate-notes > /dev/null || exit 1; fi
	@$(GH) release view v$(RELEASE) --json url,assets --jq '"released: \(.url)", (.assets[] | "  \(.name)")'

# what stays on the machine, beside this file
-include .make.private
