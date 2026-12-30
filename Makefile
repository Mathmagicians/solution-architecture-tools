# solution-architecture-tools: archie, a command line for a solution architect. `make` lists the targets,
# `make check` is the CI gate, `make install` puts the command line on this machine.

# the name of the command line
NAME := archie
# sh starts the wrapper: a make of Windows starts no script by itself, and sh is there on macOS and Linux too
GRADLE := sh ./gradlew
# Gradle's version and the next one, evaluated once, on first use
VERSION = $(eval VERSION := $(shell $(GRADLE) -q :version))$(VERSION)
RELEASE = $(eval RELEASE := $(shell $(GRADLE) -q :nextVersion))$(RELEASE)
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
.PHONY: download download-check gh-release-download jar gh-release-jar git-tag-local
.PHONY: adr-check adr-decide adr-approve gh-release slides-lock docker-lint gh-pages-build gh-pages-publish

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
	@$(GRADLE) -q --write-verification-metadata sha256 build installDist runnableJar standaloneDistZip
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

uninstall:   ## remove what make install put under PREFIX
	@rm -rf "$(PREFIX)/lib/$(NAME)" "$(PREFIX)/bin/$(NAME)"

##@ The download: the tool with a Java of its own, cut by jlink to what the tool runs on, for a machine without Java
# the machine this build is for, macos-aarch64, linux-x64, windows-x64, and its download
MACHINE = $(eval MACHINE := $(shell $(GRADLE) -q :machine))$(MACHINE)
DOWNLOAD = build/distributions/$(NAME)-$(VERSION)-$(MACHINE).zip

download:   ## the download for this machine, build/distributions/archie-<version>-<machine>.zip
	@$(GRADLE) -q standaloneDistZip
	@echo "$(DOWNLOAD), $$(du -h $(DOWNLOAD) | cut -f1)"

# no JAVA_HOME, and a path without a Java: the tool starts on the Java it brings, or not at all
download-check: download   ## unpack the download and run it without the Java of the machine: its version, a command that reads the settings, and archie lint, which reads the sources with the compiler of that Java
	@rm -rf build/download-check && mkdir -p build/download-check && unzip -q $(DOWNLOAD) -d build/download-check
	@test -x build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/runtime/bin/java$(if $(findstring windows,$(MACHINE)),.exe) || { echo "the Java of the download may not run: runtime/bin/java"; exit 1; }
	@env -u JAVA_HOME -u JAVA_TOOL_OPTIONS PATH=/usr/bin:/bin build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/bin/$(NAME) --version
	@env -u JAVA_HOME -u JAVA_TOOL_OPTIONS PATH=/usr/bin:/bin build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/bin/$(NAME) adr list > /dev/null
	@env -u JAVA_HOME -u JAVA_TOOL_OPTIONS PATH=/usr/bin:/bin build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/bin/$(NAME) lint
	@echo "the download runs on its own Java: $$(build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/runtime/bin/java --list-modules | tr '\n' ' ')"

JAR = build/distributions/$(NAME)-$(VERSION).jar

jar:   ## the tool as one jar that java -jar runs on a Java 25, build/distributions/archie-<version>.jar: what ./archiew downloads; then its version, said by the jar
	@$(GRADLE) -q runnableJar
	@java -jar $(JAR) --version
	@echo "$(JAR), $$(du -h $(JAR) | cut -f1)"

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
	@docker run --rm -v $(CURDIR)/$(DECKS):/slides -w /slides --entrypoint npm $(DECKS_BASE) install --package-lock-only --ignore-scripts --no-audit --no-fund

##@ The Dockerfiles
# hadolint, the hadolint project's linter of Dockerfiles, GPL-3.0: its image of Docker Hub, named by its tag and
# the digest of that tag, run without a network, since it reads the file it is handed and nothing else
HADOLINT := hadolint/hadolint:v2.16.1@sha256:e34c5043282e5d76212d5aff8e0cf002fb9348d6ccf19bd487b4a4675a16ff6d
DOCKERFILES := $(DECKS)/Dockerfile

docker-lint:   ## hold every Dockerfile against hadolint's rules, each printed with its findings; red on a warning or an error
	@status=0; for file in $(DOCKERFILES); do echo "$$file"; docker run --rm -i --network none $(HADOLINT) hadolint --failure-threshold warning - < $$file || status=1; done; exit $$status

##@ The site GitHub Pages serves

# a text as a page of HTML holds it
AS_HTML := sed 's/&/\&amp;/g; s/</\&lt;/g'

# the line that gets archie into a repository has one home, the README, under How to get archie: the page takes
# it from there, with the version of this build where the README says <version>
GET = grep -m1 'releases/download/v<version>' README.md | sed 's/^ *//; s/<version>/$(VERSION)/g' | $(AS_HTML)

# .nojekyll has Pages serve the files as they are; the page at BASE has the button that copies the line that gets
# archie, and lists the decks by their titles. The line names the jar of this build's version, so the site is
# built on the commit of a release, and a SNAPSHOT, which no release carries, is refused
gh-pages-build:   ## the site GitHub Pages serves, under build/site, built on the commit of a release: every deck as a static site of its own, served under /<repository>/, and a page that lists them and hands out the line that gets that release
	@case "$(VERSION)" in *-SNAPSHOT) echo "$(VERSION) is no release: the page hands out the line that gets a release, so the site is built on a commit that carries a release tag"; exit 1;; esac
	@rm -rf $(SITE) && mkdir -p $(SITE) && touch $(SITE)/.nojekyll
	@$(tool) slidev build --base $(BASE)
	@get=$$($(GET)); test -n "$$get" || { echo "README.md has no line that gets the jar of a release"; exit 1; }; \
	 { echo '<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">'; \
	   echo '<meta name="color-scheme" content="light dark"><title>archie</title>'; \
	   echo '<body style="font-family: system-ui, sans-serif; max-width: 44rem; margin: 3rem auto; padding: 0 1rem">'; \
	   echo '<pre>'; $(AS_HTML) $(LOGO); echo '</pre>'; \
	   echo '<p><button onclick="navigator.clipboard.writeText(document.getElementById(&quot;get&quot;).textContent); this.textContent = &quot;Copied: paste it in your repository ✨&quot;" style="padding: 0.8rem 1.6rem; border: none; border-radius: 2rem; background: #2f7d4f; color: white; font: inherit; font-weight: 600; cursor: pointer">I want Archie ✨</button></p>'; \
	   echo '<pre id="get" style="white-space: pre-wrap; word-break: break-all; padding: 1rem; border: 1px solid #8884; border-radius: 0.5rem">'"$$get"'</pre>'; \
	   echo '<p>Run it in your repository, with Java 25: it writes <code>archiew</code>, and <code>./archiew help</code> is Archie.</p><ul>'; \
	   for d in $(DECKS)/*.md; do n=$$(basename $$d .md); echo "<li><a href=\"$$n/\">$$(sed -n 's/^title: *//p' $$d | sed -n 1p)</a></li>"; done; \
	   echo '</ul><p><a href="https://github.com/$(GITHUB_REPO)">The source</a></p></body></html>'; } > $(SITE)/index.html
	@echo "$(SITE), built to be served under $(BASE)"

# a commit of build/site on top of the branch, made without a checkout; a site that is the same is left as it is
gh-pages-publish: gh-pages-build   ## publish build/site as the content of the branch gh-pages on origin, which GitHub Pages serves; no branch is checked out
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

gh-settings:   ## apply .github/repository.json to the repository on GitHub: how a pull request merges, what the repository offers; then print them as GitHub holds them
	@$(GH) api --silent --method PATCH repos/$(GITHUB_REPO) --input .github/repository.json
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

gh-main-protection-check:   ## the protection of main as GitHub holds it, a line each; red when main is not protected
	@$(GH) api repos/$(GITHUB_REPO)/branches/main/protection --jq '"main is protected", "  required checks: \(.required_status_checks.contexts | join(", "))", "  branch up to date before merge: \(.required_status_checks.strict)", "  admins included: \(.enforce_admins.enabled)", "  approving reviews: \(.required_pull_request_reviews.required_approving_review_count)", "  linear history: \(.required_linear_history.enabled)", "  force push: \(.allow_force_pushes.enabled)", "  deletions: \(.allow_deletions.enabled)"'

# a build on a tagged commit says the version of the tag: the pipeline tags on the runner, builds and checks, and
# pushes the tag when the build is green
git-tag-local:   ## tag v<RELEASE> on HEAD, on this machine only, so a build says the version it is released as; a tag that is there is left as it is
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || git tag -a v$(RELEASE) -m "release $(RELEASE)"

git-tag: git-tag-local   ## tag v<RELEASE> on HEAD and push it; a tag that is there is left as it is; RELEASE defaults to the version of a tagged HEAD, else the next
	@git push -q origin v$(RELEASE)

gh-release:   ## the release v<RELEASE> on GitHub Releases, where a download is put; the tag is there, make git-tag; a release that is there is left as it is
	@$(GH) release view v$(RELEASE) > /dev/null 2>&1 || $(GH) release create v$(RELEASE) --verify-tag --title "$(NAME) $(RELEASE)" --generate-notes
	@$(GH) release view v$(RELEASE) --json url --jq '"released: \(.url)"'

gh-release-jar: jar  ## put the jar on the release v<RELEASE>, after it said its version; a jar that is there is put again
	@$(GH) release upload v$(RELEASE) $(JAR) --clobber

gh-release-download: download-check  ## put the download of this machine on the release v<RELEASE>, after its check; a download that is there is put again
	@$(GH) release upload v$(RELEASE) $(DOWNLOAD) --clobber
	@$(GH) release view v$(RELEASE) --json url,assets --jq '"released: \(.url)", (.assets[] | "  \(.name)")'

# what stays on the machine, beside this file
-include .make.private
