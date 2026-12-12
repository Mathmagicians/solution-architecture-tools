# Discovery, release 0.2.0

The maps of the features in [the catalog](release-0.2.0.md).

## The decision records are mirrored from a pipeline, with the status of the change

**Goal:** a GitOps repository runs the tool in its pipeline: on a pull request the architecture decision records
of the change are mirrored to Confluence and show that they are in review, and a push to `main` shows them as
decided. themathmagician, 2026-12-12.

- A page carries a status, the one of Confluence at its top: what the row `| Status | <status> |` of its file
  says, and the default status of the settings where the file has no such row.
- The statuses the tool knows, with their colours: Draft, Ready for review, In review, In progress, Approved,
  Decided.
- A variable of the environment wins over `.archie`, so a pipeline needs no file of tokens.
- A command ends red when it does not do what it was asked, so a job fails with it.

**Story:** Archie Diagnome wants to change a decision record in a pull request, and sees her colleagues read it in
Confluence as in review before it is merged and as decided after, so that the page never says more than the
repository has agreed.

### Rule: The status of a page follows the change it comes from

- a push from a developer's machine, no status named: the page shows what its file says, Draft where it says
  nothing
- the pipeline of a pull request: the decision records of the pull request show In review
- the pipeline of a push to `main`: the decision records show Decided

### Rule: The pipeline moves a record with the tool

themathmagician, 2026-12-12: once a record is in a pull request it is in review, once merged it is decided, and
the pipeline calls the tool for both.

- the pipeline of a pull request runs `archie adr review`: a record that is Draft says In review
- the pipeline of a merge to `main` runs `archie adr decide`: a record that is Draft or In review says
  Decided, with who approved it
- a record that is Decided: `review` leaves it as it is
- the approver, no `--approver` named: the line `ADR_APPROVER` of the person's own `.archie`, how they want
  their name spelled, as `@themathmagician`; without the line, the user of GitHub, `@<user>`
- the approver is a person's own, and is in no file that is committed
- `archie init`, at a terminal: asks how the name is spelled in an approval, and writes the answer into
  `.archie`, for its owner only; a `.archie` that is there stays as it is; without a terminal it asks
  nothing
- a setting `archie.yaml` leaves out: the value of the tool's own defaults; a setting it names wins

### Rule: The author commits the status, and an approval is a commit by the one who approves

themathmagician, 2026-12-12. The status of a record is in its file in git, and people take it from the
repository; a command changes the file, and a person or the pipeline commits it.

- the author, before the pull request: `archie adr review`, and the commit; the record says In review
- a pull request with a record that says Draft: the check of the pull request ends red, and names the record and
  the command
- a pull request is approved: the pipeline runs `archie adr decide --approver @<the one who approved>` on the
  records the pull request changes, and commits to its branch with that person as the author of the commit
- the merge: `main` has the record as Decided, with who approved it
- a pull request from a fork: the pipeline has no right to write to its branch, and the approval commits nothing

Parked for a later release, themathmagician, 2026-12-12: one person works on the repository, so `main` asks for
no approving review, and the approving team is no named team of GitHub. With a team: `main` requires one
approving review, and a `CODEOWNERS` file names who approves `docs/adr`.

### Rule: The tool runs in a pipeline without a file of tokens

- a job with the account and its tokens as variables of the environment, `archie atlassian confluence push`:
  the pages are mirrored, and the job's log holds no token
- a page a colleague edited in Confluence: the job ends red and names the page

**Questions**

1. Where the status of the change comes from. Answered, themathmagician, 2026-12-12: the pipeline calls the
   tool, `archie adr review` and `archie adr decide`. The row `| Status |` of the file is committed: by the
   author for In review, and by the pipeline in the name of the one who approves for Decided, themathmagician,
   2026-12-12.
2. A pull request writes the page that is live: its text is on the page before the merge, marked In review, as
   drawn; or a pull request writes a copy of the page, and the page that is live changes at the merge?
3. Which pages a run of the pipeline takes: the folder of the decision records, as drawn; or the files the
   change touched; or every page?
4. Two pull requests that change the same decision record: the last run of a pipeline wins, as drawn?
5. A pull request that is closed without a merge: the page goes back to what `main` says, by a run on the close,
   as drawn; or it stays?
6. How a pipeline gets the tool: the download of the release, as drawn; or an action of GitHub of its own?
7. The words of the statuses, Draft, In review, Decided. Answered, themathmagician, 2026-12-12: the tool's
   defaults, and `archie.yaml` names another word with `adr.draft`, `adr.in-review`, `adr.decided`.
