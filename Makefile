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
# owner/name of the repository on GitHub, read from the remote origin
GITHUB_REPO = $(eval GITHUB_REPO := $(shell git remote -v 2>/dev/null | awk '/^origin.*\(fetch\)/ { print $$2 }' | sed -E 's|.*github.com[:/]||; s|\.git$$||'))$(GITHUB_REPO)

.DEFAULT_GOAL := help
.PHONY: help check build test format clean version next-version install run uninstall git-tag gh-init gh-settings gh-main-protection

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

##@ Repository, git tags and GitHub settings
# The repository on GitHub is created once, by hand, and no target does it:
#   git init -b main
#   gh repo create Mathmagicians/solution-architecture-tools --public --source=. --remote=origin
gh-init: gh-settings gh-main-protection   ## the settings of the repository on GitHub and the protection of main, after the first push; run again, it applies them again

gh-settings:   ## apply .github/repository.json to the repository on GitHub: how a pull request merges, what the repository offers
	@gh api --method PATCH repos/$(GITHUB_REPO) --input .github/repository.json --jq .full_name

gh-main-protection:   ## apply .github/branch-protection.json to main; main is on GitHub, after the first push
	@gh api --method PUT repos/$(GITHUB_REPO)/branches/main/protection --input .github/branch-protection.json --jq .url

git-tag:   ## tag v<RELEASE> on HEAD and push it; a tag that is there is left as it is; RELEASE defaults to the version of a tagged HEAD, else the next
	@git rev-parse -q --verify refs/tags/v$(RELEASE) > /dev/null || { git tag -a v$(RELEASE) -m "release $(RELEASE)" && git push origin v$(RELEASE); }

# what stays on the machine, beside this file
-include .make.private
