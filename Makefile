# solution-architecture-tools: archie, a command line for a solution architect. `make` lists the targets,
# `make check` is the CI gate, `make install` puts the command line on this machine.

# the name of the command line
NAME := archie
GRADLE := ./gradlew
# Gradle's version and the next one, evaluated once, on first use
VERSION = $(eval VERSION := $(shell $(GRADLE) -q :version))$(VERSION)
RELEASE = $(eval RELEASE := $(shell $(GRADLE) -q :nextVersion))$(RELEASE)
# the logo, the one the tool's help prints
LOGO := src/main/resources/dk/mathmagicians/archtool/logo.txt
# where make install puts the command line: PREFIX/lib/archie, and its launcher linked as PREFIX/bin/archie
PREFIX ?= $(HOME)/.local
# gh without its pager: a target prints and ends
GH := GH_PAGER= gh
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test format clean version next-version install run uninstall git-tag gh-init gh-settings gh-main-protection gh-check gh-settings-check gh-main-protection-check gh-pages gh-pages-check
.PHONY: download download-check gh-release-download jar gh-release-jar
.PHONY: adr-check adr-decide adr-approve gh-release slides-lock slides-up slides-check slides-down slides-export gh-pages-build gh-pages-publish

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

format:    ## format the Java sources in place, without a build
	@$(GRADLE) spotlessApply

clean:     ## remove build output
	@$(GRADLE) clean

version:   ## Gradle's, from git tags: 1.2.3 at tag v1.2.3, 1.2.4-SNAPSHOT after it, 0.1.0-SNAPSHOT before the first tag
	@echo $(VERSION)

next-version:   ## the SNAPSHOT without its suffix
	@echo $(RELEASE)

##@ The command line
install:   ## build archie from this checkout and put it under PREFIX, default ~/.local: PREFIX/lib/archie, and PREFIX/bin/archie, which is to be on the path
	@$(GRADLE) -q installDist
	@mkdir -p $(PREFIX)/lib $(PREFIX)/bin
	@rm -rf $(PREFIX)/lib/$(NAME)
	@cp -R build/install/$(NAME) $(PREFIX)/lib/$(NAME)
	@ln -sf $(PREFIX)/lib/$(NAME)/bin/$(NAME) $(PREFIX)/bin/$(NAME)
	@echo "$(PREFIX)/bin/$(NAME)"

run:       ## install archie, then run it: ARGS='<command>', the help without
	@$(MAKE) --no-print-directory install > /dev/null
	@$(PREFIX)/bin/$(NAME) $(ARGS)

uninstall:   ## remove what make install put under PREFIX
	@rm -rf $(PREFIX)/lib/$(NAME) $(PREFIX)/bin/$(NAME)

##@ The download: the tool with a Java of its own, cut by jlink to what the tool runs on, for a machine without Java
# the machine this build is for, macos-aarch64, linux-x64, windows-x64, and its download
MACHINE = $(eval MACHINE := $(shell $(GRADLE) -q :machine))$(MACHINE)
DOWNLOAD = build/distributions/$(NAME)-$(VERSION)-$(MACHINE).zip

download:   ## the download for this machine, build/distributions/archie-<version>-<machine>.zip
	@$(GRADLE) -q standaloneDistZip
	@echo "$(DOWNLOAD), $$(du -h $(DOWNLOAD) | cut -f1)"

# no JAVA_HOME, and a path without a Java: the tool starts on the Java it brings, or not at all
download-check: download   ## unpack the download and run it without the Java of the machine: its version, and a command that reads the settings
	@rm -rf build/download-check && mkdir -p build/download-check && unzip -q $(DOWNLOAD) -d build/download-check
	@test -x build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/runtime/bin/java$(if $(findstring windows,$(MACHINE)),.exe) || { echo "the Java of the download may not run: runtime/bin/java"; exit 1; }
	@env -u JAVA_HOME -u JAVA_TOOL_OPTIONS PATH=/usr/bin:/bin build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/bin/$(NAME) --version
	@env -u JAVA_HOME -u JAVA_TOOL_OPTIONS PATH=/usr/bin:/bin build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/bin/$(NAME) adr list > /dev/null
	@echo "the download runs on its own Java: $$(build/download-check/$(NAME)-$(VERSION)-$(MACHINE)/runtime/bin/java --list-modules | tr '\n' ' ')"

JAR = build/distributions/$(NAME)-$(VERSION).jar
# the same jar under a name without a version: the link to the latest release finds a file by a name that stays
LATEST_JAR := build/distributions/$(NAME).jar

jar:   ## the tool as one jar that java -jar runs on a Java 25, build/distributions/archie-<version>.jar: what ./archiew downloads; then its version, said by the jar
	@$(GRADLE) -q runnableJar
	@java -jar $(JAR) --version
	@echo "$(JAR), $$(du -h $(JAR) | cut -f1)"

##@ The decks of docs/slides/, played by the tool of this checkout: Docker is all the machine needs
# the command line of this checkout, built before a target runs it
TOOL := build/install/$(NAME)/bin/$(NAME)
tool = $(GRADLE) -q installDist && $(TOOL)
# the site GitHub Pages serves, and the path it is served under: /<repository>/
SITE := build/site
# the folder of the decks, as the tool has it when no setting names another
DECKS := docs/slides
BASE = /$(notdir $(GITHUB_REPO))/

slides-lock:   ## write $(DECKS)/package-lock.json from $(DECKS)/package.json, with the npm of the image the decks play in; after a change to package.json
	@docker run --rm -v $(CURDIR)/$(DECKS):/slides -w /slides --entrypoint npm mcr.microsoft.com/playwright:v1.64.1-noble install --package-lock-only --ignore-scripts --no-audit --no-fund

slides-up:   ## a deck in the browser, live reload and presenter notes: DECK=<deck>, default archies-journey; again after a change, to show it
	@$(tool) slidev up $(or $(DECK),archies-journey)

slides-check:   ## the decks that are up, a line each with its address, or that none is
	@$(tool) slidev check

slides-down:   ## stop the decks that are up
	@$(tool) slidev down

slides-export:   ## every deck as a PDF and a PowerPoint with editable text, under docs/generated/slides, to commit
	@$(tool) slidev export

##@ The diagrams of docs/, drawn

diagrams:   ## every diagram written as text under docs, a .puml or a .mmd file, as an SVG under docs/generated/diagrams, to commit; Kroki draws, in Docker
	@$(tool) diagrams generate

diagrams-up:   ## Kroki, answering on this machine only, on the port of the setting diagrams.port
	@$(tool) diagrams up

diagrams-check:   ## whether Kroki answers
	@$(tool) diagrams check

diagrams-down:   ## stop Kroki
	@$(tool) diagrams down

.PHONY: diagrams diagrams-up diagrams-check diagrams-down

##@ Everything of archie that runs in Docker

archie-up:   ## the deck that was changed last in the browser, and Kroki: a line each with its address
	@$(tool) up

archie-check:   ## the decks that are up, and whether Kroki answers
	@$(tool) check

archie-down:   ## stop the decks and Kroki
	@$(tool) down

.PHONY: archie-up archie-check archie-down

# the latest release, where it carries its jar: the version the page hands out, so its line never names a
# download that is not there
RELEASED = $(GH) release view --json tagName,assets --jq '(.tagName | ltrimstr("v")) as $$v | select(any(.assets[]; .name == "$(NAME)-" + $$v + ".jar")) | $$v'
# the line that gets archie into a repository, written for a page, with the version of the shell variable v
GET = curl -fsSLO https://github.com/$(GITHUB_REPO)/releases/download/v$$v/$(NAME)-$$v.jar &amp;&amp; java -jar $(NAME)-$$v.jar wrapper &amp;&amp; rm $(NAME)-$$v.jar

# .nojekyll has Pages serve the files as they are; the page at BASE has the button that copies the line that gets
# archie, and lists the decks by their titles
gh-pages-build:   ## the site GitHub Pages serves, under build/site: every deck as a static site of its own, served under /<repository>/, and a page that lists them
	@rm -rf $(SITE) && mkdir -p $(SITE) && touch $(SITE)/.nojekyll
	@$(tool) slidev build --base $(BASE)
	@v=$$($(RELEASED)); [ -n "$$v" ] || { echo "the latest release carries no $(NAME)-<version>.jar: the page would hand out a line that fails. Release first: a merge to main"; exit 1; }; \
	 { echo '<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">'; \
	   echo '<meta name="color-scheme" content="light dark"><title>archie</title>'; \
	   echo '<body style="font-family: system-ui, sans-serif; max-width: 44rem; margin: 3rem auto; padding: 0 1rem">'; \
	   echo '<pre>'; sed 's/&/\&amp;/g; s/</\&lt;/g' $(LOGO); echo '</pre>'; \
	   echo '<p><button onclick="navigator.clipboard.writeText(document.getElementById(&quot;get&quot;).textContent); this.textContent = &quot;Copied: paste it in your repository ✨&quot;" style="padding: 0.8rem 1.6rem; border: none; border-radius: 2rem; background: #2f7d4f; color: white; font: inherit; font-weight: 600; cursor: pointer">I want Archie ✨</button></p>'; \
	   echo '<pre id="get" style="white-space: pre-wrap; word-break: break-all; padding: 1rem; border: 1px solid #8884; border-radius: 0.5rem">'"$(GET)"'</pre>'; \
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

##@ The decision records of docs/adr in a pull request, with the tool of this checkout
# the branch a pull request goes to, and the numbers of the records the pull request changes
BASE_REF ?= main
CHANGED_RECORDS = $(shell git diff --name-only origin/$(BASE_REF)...HEAD -- docs/adr | sed -nE 's|.*/adr0*([0-9]+)-[^/]*\.md$$|\1|p')

adr-check:   ## red when a record the pull request changes says Draft: its author runs archie adr review, and commits
	@$(GRADLE) -q installDist
	@draft=$$($(TOOL) adr list | awk -F'\t' -v changed=" $(CHANGED_RECORDS) " '$$2 == "Draft" && index(changed, " " ($$1 + 0) " ") { print $$1 }'); \
	  [ -z "$$draft" ] || { for n in $$draft; do echo "the record $$n says Draft: archie adr review $$n, and commit"; done; exit 1; }
	@echo "the records of the pull request: $(or $(strip $(CHANGED_RECORDS)),none), none says Draft"

adr-decide:   ## the records the pull request changes become Decided, approved by APPROVER, as @<user>; nothing is committed
	@$(if $(APPROVER),,$(error APPROVER=@<user>: who approved the pull request))
	@$(if $(strip $(CHANGED_RECORDS)),$(tool) adr decide --approver $(APPROVER) -- $(CHANGED_RECORDS),echo "the pull request changes no record")

# the one who approves is the author of the commit, and whoever runs the target the one who commits it; a pipeline
# of any kind calls this target with what its event says of the approval
adr-approve: adr-decide   ## an approval as a commit on the branch of the pull request: the records it changes say Decided, approved by APPROVER, committed with APPROVER_NAME and APPROVER_EMAIL as the author, and pushed to HEAD_REF
	@$(if $(and $(APPROVER_NAME),$(APPROVER_EMAIL),$(HEAD_REF)),,$(error APPROVER_NAME, APPROVER_EMAIL, and HEAD_REF: the author of the commit, and the branch of the pull request))
	@if git diff --quiet -- docs/adr; then echo "no record changed, nothing to commit"; \
	  else git add docs/adr \
	    && GIT_AUTHOR_NAME="$(APPROVER_NAME)" GIT_AUTHOR_EMAIL="$(APPROVER_EMAIL)" git commit -q -m "adr: decided, approved by $(APPROVER)" \
	    && git push -q origin "HEAD:$(HEAD_REF)" && echo "committed and pushed to $(HEAD_REF): decided, approved by $(APPROVER)"; fi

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

git-tag:   ## tag v<RELEASE> on HEAD and push it; a tag that is there is left as it is; RELEASE defaults to the version of a tagged HEAD, else the next
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || { git tag -a v$(RELEASE) -m "release $(RELEASE)" && git push origin v$(RELEASE); }

gh-release:   ## the release v<RELEASE> on GitHub Releases, where a download is put; the tag is there, make git-tag; a release that is there is left as it is
	@$(GH) release view v$(RELEASE) > /dev/null 2>&1 || $(GH) release create v$(RELEASE) --verify-tag --title "$(NAME) $(RELEASE)" --generate-notes
	@$(GH) release view v$(RELEASE) --json url --jq '"released: \(.url)"'

# jlink cuts a Java for the machine it runs on, so the pipeline runs this once per operating system
gh-release-jar: jar   ## put the jar on the release v<RELEASE>, after it said its version; a jar that is there is put again
	@$(GH) release upload v$(RELEASE) $(JAR) --clobber
	@cp $(JAR) $(LATEST_JAR) && $(GH) release upload v$(RELEASE) $(LATEST_JAR) --clobber

gh-release-download: download-check  ## put the download of this machine on the release v<RELEASE>, after its check; a download that is there is put again
	@$(GH) release upload v$(RELEASE) $(DOWNLOAD) --clobber
	@$(GH) release view v$(RELEASE) --json url,assets --jq '"released: \(.url)", (.assets[] | "  \(.name)")'

# what stays on the machine, beside this file
-include .make.private
