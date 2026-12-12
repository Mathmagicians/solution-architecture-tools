# solution-architecture-tools: arch-tool, a command line for a solution architect. `make` lists the targets,
# `make check` is the CI gate, `make install` puts the command line on this machine.

# the name of the command line
NAME := arch-tool
GRADLE := ./gradlew
# Gradle's version and the next one, evaluated once, on first use
VERSION = $(eval VERSION := $(shell $(GRADLE) -q :version))$(VERSION)
RELEASE = $(eval RELEASE := $(shell $(GRADLE) -q :nextVersion))$(RELEASE)
# the logo, the one the tool's help prints
LOGO := src/main/resources/dk/mathmagicians/archtool/logo.txt
# where make install puts the command line: PREFIX/lib/arch-tool, and its launcher linked as PREFIX/bin/arch-tool
PREFIX ?= $(HOME)/.local
# gh without its pager: a target prints and ends
GH := GH_PAGER= gh
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test format clean version next-version install run uninstall git-tag gh-init gh-settings gh-main-protection gh-check gh-settings-check gh-main-protection-check gh-pages gh-pages-check
.PHONY: gh-release slides-lock slides-up slides-check slides-down slides-export pages-build pages-publish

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
install:   ## build arch-tool from this checkout and put it under PREFIX, default ~/.local: PREFIX/lib/arch-tool, and PREFIX/bin/arch-tool, which is to be on the path
	@$(GRADLE) -q installDist
	@mkdir -p $(PREFIX)/lib $(PREFIX)/bin
	@rm -rf $(PREFIX)/lib/$(NAME)
	@cp -R build/install/$(NAME) $(PREFIX)/lib/$(NAME)
	@ln -sf $(PREFIX)/lib/$(NAME)/bin/$(NAME) $(PREFIX)/bin/$(NAME)
	@echo "$(PREFIX)/bin/$(NAME)"

run:       ## install arch-tool, then run it: ARGS='<command>', the help without
	@$(MAKE) --no-print-directory install > /dev/null
	@$(PREFIX)/bin/$(NAME) $(ARGS)

uninstall:   ## remove what make install put under PREFIX
	@rm -rf $(PREFIX)/lib/$(NAME) $(PREFIX)/bin/$(NAME)

##@ The decks of slides/, played by the tool of this checkout: Docker is all the machine needs
# the command line of this checkout, built before a target runs it
TOOL := build/install/$(NAME)/bin/$(NAME)
tool = $(GRADLE) -q installDist && $(TOOL)
# the site GitHub Pages serves, and the path it is served under: /<repository>/
SITE := build/site
BASE = /$(notdir $(GITHUB_REPO))/

slides-lock:   ## write slides/package-lock.json from slides/package.json, with the npm of the image the decks play in; after a change to package.json
	@docker run --rm -v $(CURDIR)/slides:/slides -w /slides --entrypoint npm mcr.microsoft.com/playwright:v1.64.1-noble install --package-lock-only --ignore-scripts --no-audit --no-fund

slides-up:   ## a deck in the browser, live reload and presenter notes: DECK=<deck>, default archies-journey; again after a change, to show it
	@$(tool) slidev up $(or $(DECK),archies-journey)

slides-check:   ## the decks that are up, a line each with its address, or that none is
	@$(tool) slidev check

slides-down:   ## stop the decks that are up
	@$(tool) slidev down

slides-export:   ## every deck as a PDF and a PowerPoint with editable text, under build/slides/export
	@$(tool) slidev export

# .nojekyll has Pages serve the files as they are; the page at BASE has the button to the download of the latest
# release, and lists the decks by their titles
pages-build:   ## the site GitHub Pages serves, under build/site: every deck as a static site of its own, served under /<repository>/, and a page that lists them
	@rm -rf $(SITE) && mkdir -p $(SITE) && touch $(SITE)/.nojekyll
	@$(tool) slidev build --base $(BASE)
	@{ echo '<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">'; \
	   echo '<meta name="color-scheme" content="light dark"><title>arch-tool</title>'; \
	   echo '<body style="font-family: system-ui, sans-serif; max-width: 44rem; margin: 3rem auto; padding: 0 1rem">'; \
	   echo '<pre>'; sed 's/&/\&amp;/g; s/</\&lt;/g' $(LOGO); echo '</pre>'; \
	   echo '<p><a href="https://github.com/$(GITHUB_REPO)/releases/latest" style="display: inline-block; padding: 0.8rem 1.6rem; border-radius: 2rem; background: #2f7d4f; color: white; font-weight: 600; text-decoration: none">I want Archie ✨</a></p><ul>'; \
	   for d in slides/*.md; do n=$$(basename $$d .md); echo "<li><a href=\"$$n/\">$$(sed -n 's/^title: *//p' $$d | sed -n 1p)</a></li>"; done; \
	   echo '</ul><p><a href="https://github.com/$(GITHUB_REPO)">The source</a></p></body></html>'; } > $(SITE)/index.html
	@echo "$(SITE)"

# a commit of build/site on top of the branch, made without a checkout; a site that is the same is left as it is
pages-publish: pages-build   ## publish build/site as the content of the branch gh-pages on origin, which GitHub Pages serves; no branch is checked out
	@git fetch -q origin gh-pages 2>/dev/null || true
	@cd $(SITE) && export GIT_DIR=$(CURDIR)/.git GIT_WORK_TREE=. GIT_INDEX_FILE=$$(mktemp -u) \
	  && git add -A -f . && tree=$$(git write-tree) && rm -f $$GIT_INDEX_FILE \
	  && parent=$$(git rev-parse -q --verify origin/gh-pages || true) \
	  && if [ -n "$$parent" ] && [ "$$tree" = "$$(git rev-parse "$$parent^{tree}")" ]; then echo "the branch gh-pages holds the site already"; \
	     else commit=$$(git commit-tree $$tree $${parent:+-p $$parent} -m "site: published from $$(git rev-parse --short HEAD)") \
	       && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is at $$commit"; fi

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
# checkout, and make pages-publish puts the site on top
gh-pages:   ## have GitHub Pages serve the branch gh-pages, as .github/pages.json says, and start the branch, empty, where origin has none; then print where the site is
	@git ls-remote --exit-code -q origin gh-pages > /dev/null 2>&1 || { tree=$$(git hash-object -w -t tree /dev/null) \
	  && commit=$$(git commit-tree $$tree -m "site: the branch GitHub Pages serves") \
	  && git push -q origin $$commit:refs/heads/gh-pages && echo "the branch gh-pages is on origin, empty"; }
	@$(GH) api --silent --method POST repos/$(GITHUB_REPO)/pages --input .github/pages.json 2>/dev/null || $(GH) api --silent --method PUT repos/$(GITHUB_REPO)/pages --input .github/pages.json
	@$(MAKE) --no-print-directory gh-pages-check

gh-pages-check:   ## where GitHub Pages serves the site, and from which branch; red when Pages is off
	@$(GH) api repos/$(GITHUB_REPO)/pages --jq '"pages: \(.html_url)", "  branch: \(.source.branch)", "  folder: \(.source.path)", "  status: \(.status)"'

gh-check: gh-settings-check gh-main-protection-check gh-pages-check   ## the settings and the protection of main as GitHub holds them, a line each; nothing is changed

gh-settings-check:   ## the settings of the repository as GitHub holds them, a line each
	@$(GH) api repos/$(GITHUB_REPO) --jq '"$(GITHUB_REPO), \(.visibility)", "  description: \(.description)", "  wiki: \(.has_wiki)", "  projects: \(.has_projects)", "  squash merge: \(.allow_squash_merge)", "  merge commit: \(.allow_merge_commit)", "  rebase merge: \(.allow_rebase_merge)", "  auto merge: \(.allow_auto_merge)", "  delete branch on merge: \(.delete_branch_on_merge)"'

gh-main-protection-check:   ## the protection of main as GitHub holds it, a line each; red when main is not protected
	@$(GH) api repos/$(GITHUB_REPO)/branches/main/protection --jq '"main is protected", "  required checks: \(.required_status_checks.contexts | join(", "))", "  branch up to date before merge: \(.required_status_checks.strict)", "  admins included: \(.enforce_admins.enabled)", "  approving reviews: \(.required_pull_request_reviews.required_approving_review_count)", "  linear history: \(.required_linear_history.enabled)", "  force push: \(.allow_force_pushes.enabled)", "  deletions: \(.allow_deletions.enabled)"'

git-tag:   ## tag v<RELEASE> on HEAD and push it; a tag that is there is left as it is; RELEASE defaults to the version of a tagged HEAD, else the next
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || { git tag -a v$(RELEASE) -m "release $(RELEASE)" && git push origin v$(RELEASE); }

# the download is Gradle's distribution of the tagged commit: the jars and the launcher, for a machine with Java
gh-release:   ## the release v<RELEASE> on GitHub Releases, with the download of the tool, arch-tool-<RELEASE>.zip and .tar; the tag is there, make git-tag; a release that is there gets its download again
	@$(GRADLE) -q distZip distTar
	@$(GH) release view v$(RELEASE) > /dev/null 2>&1 || $(GH) release create v$(RELEASE) --verify-tag --title "$(NAME) $(RELEASE)" --generate-notes
	@$(GH) release upload v$(RELEASE) build/distributions/$(NAME)-$(RELEASE).zip build/distributions/$(NAME)-$(RELEASE).tar --clobber
	@$(GH) release view v$(RELEASE) --json url,assets --jq '"released: \(.url)", (.assets[] | "  \(.name)")'

# what stays on the machine, beside this file
-include .make.private
