---
theme: default
title: archie, the user guide
info: The areas of archie, with the commands to type - the settings, the decision records and how one is decided, the nuggets, the drawings, Confluence and Jira, and the decks.
transition: slide-left
layout: cover
---

# archie ✨

The user guide, for architects who would rather type than click

```
          /\
         /* \
        /_<3_\
      8d[0]-[0]b8    Hello, I am Archie Diagnome.
      8  \ uu /  8   Press space. I will explain.
```

---
transition: slide-up
---

# The shape of every command

```bash
archie <command> <subcommand> [flags] [--] [<file>...]
```

<v-clicks>

- It reads as `gh` reads. If your fingers know `git`, they know this.
- Results go to standard output, opinions to standard error. So it pipes: `archie adr list | grep Draft`
- It ends with `0` when it did the thing, `1` when it refused, `2` when it has no idea what you typed.
- `--help` works after everything. Archie has never met a flag she did not document.

</v-clicks>

---

# 🛠️ Settings: `archie init`

```bash
archie init          # writes archie.yaml, every setting under a comment
```

<v-clicks>

- `archie.yaml` is committed. It holds your site, and no secret. Reviewers may look.
- `.archie` is yours alone: your tokens, and how you spell your name. `chmod 600`, never committed.
- A setting you leave out has the value the tool brings. You name what differs, and nothing else.
- A pipeline sets variables of the environment, and needs no file at all.

</v-clicks>

<div v-click class="mt-6 text-sm opacity-70">

Archie's law: a token in a repository is a token on the internet.

</div>

---

# 📜 Decision records: `archie adr`

```bash
archie init adr                       # the template, to make your own
archie adr add We dig upwards         # adr001-we-dig-upwards.md, numbered for you
archie adr list                       # number, status, date, title
archie adr review                     # Draft becomes In review, before the pull request
archie adr decide                     # ... becomes Decided, approved by you: the pipeline, on an approval
archie adr diff 1                     # what changed since it was decided
archie adr update 1 we dig sideways   # back in review, with a line in its changelog
```

<v-clicks>

- A record is a Markdown file in `docs/adr`. Its history is `git log`, its review a pull request.
- Every record opens with the impact at a glance: five qualities, scored before and after.
- Nobody numbers a record by hand. Nobody argues about the next number in a meeting.

</v-clicks>

---

# 📜 A record is decided in a pull request

<div class="text-sm mt-6">

<!-- nugget: README.md#adr-review -->

</div>

---

# 📜 An approval is a commit

<v-clicks>

<!-- nugget: README.md#adr-approval -->

</v-clicks>

---

# 📜 A decision that changes is decided again

<div class="text-sm mt-6">

<!-- nugget: README.md#adr-update -->

</div>

---

# 📜 More than one set of records: `--records`

<!-- nugget: README.md#adr-records -->

---

# 💎 Nuggets: `archie nugget`

A nugget is a named part of a file, small enough for a slide.

```markdown
<!-- nugget: the-decision -->
We dig upwards, because the way out is up.
<!-- /nugget -->
```

```bash
archie nugget docs/adr/adr001-we-dig-upwards.md                  # the nuggets of a file
archie nugget docs/adr/adr001-we-dig-upwards.md#the-decision     # that nugget
```

<v-clicks>

- A slide or a page asks for a nugget by its address, `<file>#<nugget>`, and never copies it.
- Change the record, and the slide changes. Copy and paste is how architectures drift.

</v-clicks>

---

# 💎 A nugget lives in any file, marked with its comment

<div class="text-sm mt-6">

<!-- nugget: README.md#nugget-comments -->

</div>

---

# 🖍️ Drawings: `archie diagrams`

<!-- nugget: README.md#diagrams-commands -->

<div class="text-sm">

<v-clicks>

<!-- nugget: README.md#diagrams-rules -->

</v-clicks>

</div>

---

# 📚 Confluence and Jira: `archie confluence`, `archie jira`

```bash
archie confluence render page.md    # the page as Confluence gets it, nothing sent
archie jira render issue.md         # the issue as Jira gets it, nothing sent
```

<v-clicks>

- Your pages and your issues are Markdown in your repository. A folder is a page with children.
- The flow is git's: `status` shows the plan, `pull` brings in what colleagues edited, `push` carries it out.
- A push creates, updates, and moves. It removes nothing, ever.

</v-clicks>

---

# 🎤 Slideware: `archie slidev`

```bash
archie slidev list                # the decks, a line each with its title
archie slidev up user-guide       # this deck, in your browser, with live reload
archie slidev check               # what is up, and where
archie slidev down                # stop it
archie slidev export              # a PDF, and a PowerPoint with editable text
archie slidev build               # a static site, as GitHub Pages serves this one
```

<v-clicks>

- A deck is a Markdown file. You need Docker, and Archie takes it from there.
- A line `<!-- nugget: <file>#<nugget> -->` in the deck is replaced by the nugget before Slidev sees it.
- The steering committee gets its PowerPoint. You never opened PowerPoint.

</v-clicks>

---
layout: center
class: text-center
transition: fade-out
---

# That is the tool ✨

```bash
archie help
```

Records, pages, issues, and slides: Markdown in your repository, and one command line.

<a href="https://github.com/Mathmagicians/solution-architecture-tools/releases/latest" target="_blank" class="inline-block my-6 px-6 py-2 rounded-full bg-green-700 !text-white font-semibold !no-underline !border-none">I want Archie ✨</a>

[Archie's journey](../archies-journey/) · [The source](https://github.com/Mathmagicians/solution-architecture-tools)
