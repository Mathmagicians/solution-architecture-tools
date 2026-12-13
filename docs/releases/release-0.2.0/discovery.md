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

### Rule: The author commits the status, and an approval is a commit by the one who approves

In [release 0.1.1](../archived/release-0.1.1/release-0.1.1.md): `archie adr review` and `decide`, who approved,
and the three make targets a pipeline calls. Open: an approval by a second person has not been played.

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
