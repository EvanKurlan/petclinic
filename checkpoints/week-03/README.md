# CT417 Week 3 — Requirements & Change Management

**Checkpoint 02**

> **Engineering question:** A client asks for a change. How do we turn what they said into something we can implement and verify?

> **Sprint goal:** Turn the Visit Management Upgrade into an engineering-ready change backlog.

Complete this practical in the same persistent PetClinic repository used for the earlier checkpoints. You may work individually or in a pair.

- **Pairs:** divide the initial analysis, then peer-review items first drafted by the other student.
- **Individuals:** complete the same review checklist as a separate bounded self-review pass.

This week changes the team's understanding of the requested work. **Do not implement CR-01, CR-02 or CR-03.** Do not change application source, APIs, tests, configuration, dependencies, Docker, CI or build files.

## What you will produce

The evidence for this practical stays lightweight and close to the work:

1. one GitHub Issue for CR-01;
2. one GitHub Issue for CR-02;
3. one GitHub Issue for CR-03;
4. all three Issues in a GitHub Project/backlog;
5. clarified requirements, acceptance criteria, assumptions/open questions, likely impact and out-of-scope boundaries in the Issues;
6. review/discussion and revision of the backlog items, recorded in the Issue comments;
7. an honest final maturity status for each item; and
8. a successful Checkpoint 02 submission identified by `checkpoint-week-03`.

The Issues and Project carry the requirements evidence. Do not create a formal requirements specification, a change register, a separate report or screenshots.

The Week 3 flow is:

```text
Raw request
    ↓
Clarified
    ↓
Ready for Engineering
```

Movement represents reduced, reviewed uncertainty. **Ready for Engineering** means another engineer can reasonably begin without silently inventing important behaviour. It does not mean implemented, tested or deployed.

## Step 0 — Confirm the repository and Week 3 boundary

Open a terminal at the root of your assigned PetClinic repository:

```bash
git remote -v
git status
```

Confirm that this is the same persistent repository used for Checkpoint 01. If the Week 2 work is incomplete, finish the [Week 2 practical](../week-02/README.md) before continuing.

Do not discard working-tree changes you do not understand. Keep unfinished work separate from this checkpoint.

## Step 1 — Synchronise accepted `main`

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** local `main` is current and the working tree is clean.

## Step 2 — Create the Week 3 Project

On GitHub, create a small Project for the Visit Management Upgrade. A suitable name is:

```text
CT417 Week 3 Change Backlog
```

Use a table or board and configure the Project's status field with these values:

```text
Raw request
Clarified
Ready for Engineering
```

Do not build an elaborate project-management workflow. You may add priority or ordering if it helps the team, but it is optional and must remain separate from readiness.

GitHub's interface labels can vary. Use the equivalent Project, field and view controls available to your repository. If GitHub Projects is unavailable or you do not have permission to create or edit the Project, tell the module team rather than substituting a different tracker.

## Step 3 — Create or import the three change-request Issues

Create one Issue for each change request. Preserve the client wording exactly.

### CR-01 — Assign a Veterinarian to a Visit

> Clinic staff need to know which veterinarian is responsible for each visit. A visit should be assignable to a veterinarian, and staff should be able to see that assignment when viewing visit information.

### CR-02 — Filter Visits by Pet

> Staff currently have to retrieve the full visit list and inspect it manually. They need to be able to retrieve visits for a particular pet without breaking the existing visit-list behaviour.

### CR-03 — Visit Lifecycle Status

> Clinic staff need to distinguish visits that are scheduled, completed, or cancelled. The system should prevent obviously invalid changes to a visit's status.

Use this concise structure for each Issue, replacing the identifier, title and source wording:

```markdown
# CR-01 — Assign a Veterinarian to a Visit

## Client request

<original wording>

## User / value

As ...
I want ...
So that ...

## Clarified requirement

...

## Acceptance criteria

- ...
- ...

## Assumptions / open questions

- ...

## Likely impact

- ...

## Out of scope

- ...
```

A user story is useful when it clarifies the user and value; it does not replace the rules, criteria or open questions. Keep the original request visible so that later readers can distinguish what the client said from the team's interpretation.

Add all three Issues to the Week 3 Project and place them in **Raw request** while the first analysis is being prepared. Assign an initial owner so that responsibility is visible.

## Step 4 — Distribute the initial analysis

If you are working in a pair, divide responsibility for the first drafts. Make sure every Issue will later be reviewed by the person who did not write its first version.

If you are working individually, draft all three Issues, then carry out a separate self-review pass in Step 10. Do not treat writing and reviewing as the same pass.

## Step 5 — Clarify each request

For every Issue, distinguish the client request from the behaviour the system is being asked to provide. Write the clarified requirement in terms of behaviour or outcome rather than a preferred code design.

Use these PetClinic questions to expose decisions that would otherwise be made silently:

### CR-01 prompts

- Is one veterinarian assigned, or can there be several?
- Is assignment mandatory?
- Who may assign or reassign a veterinarian?
- What should happen for an unknown veterinarian?
- How should existing unassigned visits behave?

### CR-02 prompts

- How is the pet identified externally?
- What should happen for an unknown pet?
- What should happen for malformed input?
- How should a known pet with no visits differ from an unknown pet?
- What must happen when no filter is supplied?

The central compatibility boundary is part of the original request: the existing full visit-list behaviour must remain available. An existing internal pet-specific lookup may support feasibility, but it does not settle the external contract.

### CR-03 prompts

- What initial state applies to new visits and to historical visits?
- Can a completed visit be cancelled or reopened?
- Who may change the status?
- What should happen when the same status is requested again?

Do not invent stakeholder answers. Record decisions supported by the source or an authorised discussion, and leave unresolved decisions visible.

When the required behaviour is substantially clearer, move the item from **Raw request** to **Clarified**. Moving the card does not itself resolve any question.

## Step 6 — Write observable acceptance criteria

Add criteria that another person could use to decide whether the agreed behaviour was satisfied. Cover the main success case and the important boundary or compatibility cases that are already agreed.

Use the original PetClinic application as your guide:

- **CR-01:** an agreed valid assignment is visible with the visit; refusal, reassignment and unassigned-record behaviour need criteria once their rules are agreed.
- **CR-02:** retrieving a specified pet's visits works, while retrieving the full list without the filter preserves the existing behaviour; unresolved error and empty-result cases remain open questions.
- **CR-03:** an allowed transition makes the new status observable; a prohibited transition is refused and leaves the previous status unchanged once the transition and refusal rules are agreed.

Avoid implementation details such as field names, classes, database columns or framework choices. Scenario syntax is optional; use it only when it makes the behaviour clearer.

## Step 7 — Record assumptions and open questions

List every important assumption and unresolved question in the relevant Issue. Identify who could authorise an answer where that is known.

An open question is valid engineering evidence. A request can be **Clarified** without being **Ready for Engineering**. Do not force an item into the final status to make the board look complete.

## Step 8 — Identify likely impact

Use the Week 2 system audit and bounded repository inspection to identify where evidence should be sought later. Possible areas include the domain model, persistence, service behaviour, REST representation, existing tests and documentation or API contracts.

Label this as likely impact, not a promised design or file-change list. Impact analysis identifies where the team may need to investigate; it does not mean every named area must change.

Do not edit any of those areas during Week 3.

## Step 9 — Define out-of-scope boundaries

State what this request does not include. Use the source request and the decisions already recorded; do not expand the scope to make the item seem more complete.

At minimum, every Issue must respect the Week 3 boundary: no domain, service, API or test implementation belongs in this checkpoint.

## Step 10 — Review the backlog items

Review the three Issues and their Project status directly. There is no pull request this week: the backlog itself is the thing under review.

For each item, ask:

- Is the intended behaviour clear?
- Is the user and value clear?
- Have implementation details been written as requirements?
- Are the acceptance criteria observable and verifiable?
- Are hidden assumptions and unresolved decisions visible?
- Is existing behaviour protected where required?
- Has the scope expanded beyond the client request?
- Could another developer begin without guessing important behaviour?

Record specific findings with the relevant Issue, using Issue comments where the discussion concerns that request.

- **Pairs:** the student who did not write the first version reviews the Issues and the backlog, and records the review findings in the relevant Issue comments. Say clearly where an item still requires correction.
- **Individuals:** reread the three Issues in a separate bounded pass and record the review outcome in the relevant Issue comments, stating which checks were completed and whether corrections are required.

## Step 11 — Revise the same backlog items

Correct the existing Issue bodies and Project entries. Keep decisions and useful discussion visible in Issue comments. Do not create replacement Issues simply because review found a problem.

After corrections, the pair reviewer confirms the result in the Issue. An individual repeats the bounded self-review and records the final outcome in the same Issue comments.

## Step 12 — Assign the final maturity state

For each Issue, choose the status supported by its current content:

| Status | Meaning |
|---|---|
| **Raw request** | The need is recorded, but the required behaviour is still too unclear to engineer responsibly. |
| **Clarified** | The behaviour and current boundaries are clearer, but unresolved decisions still prevent engineering work from starting. |
| **Ready for Engineering** | Another engineer could begin without silently inventing important behaviour. |

Move an item to **Ready for Engineering** only after the review supports that judgement. In paired work, this requires agreement from the student who did not write the first version. In individual work, apply the same test during the bounded self-review.

A justified **Raw request** or **Clarified** result is acceptable when an authorised answer is still missing. The status must reflect the evidence in the Issue.

The three change-request Issues remain open. This checkpoint specifies and reviews the requested work; it does not implement it.

## Step 13 — Submit Checkpoint 02

Submit once the three Issues, the Project and the review are complete. Week 3 changes no repository file, so there is nothing to merge: the submission tags the current accepted `main`, and the requirements evidence lives in the Issues, the Project and their review history.

In the assigned PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **03**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 03
→ main
→ Run workflow
```

The expected tag is:

```text
checkpoint-week-03
```

> **Expected result:** `checkpoint-week-03` exists and Classroom50 records the tagged commit as the Week 3 submission.

### Resubmission before the deadline

If corrections are needed, update the existing Issues and Project, repeat the bounded review, and run **Submit CT417 Checkpoint** for Week 03 again. The existing `checkpoint-week-03` tag moves to the latest submitted `main` commit, and Classroom50 records that tagged commit as the updated submission.

## Final checkpoint checklist

- [ ] The same persistent assigned PetClinic repository is in use.
- [ ] CR-01, CR-02 and CR-03 each have one GitHub Issue.
- [ ] Each Issue preserves the original client wording.
- [ ] Each Issue identifies the user/value and a clarified requirement.
- [ ] Each Issue contains observable acceptance criteria.
- [ ] Each Issue records assumptions/open questions, likely impact and out-of-scope boundaries.
- [ ] All three Issues are in the Week 3 GitHub Project.
- [ ] Each Project status honestly reflects the Issue content.
- [ ] Every Issue received peer review in paired work or bounded self-review in individual work.
- [ ] Review findings were addressed in the same backlog items.
- [ ] An item was moved to **Ready for Engineering** only when review supported it.
- [ ] No formal requirements specification, change register, report or screenshots were created.
- [ ] The three change-request Issues remain open for later implementation.
- [ ] No application source, API, tests, configuration, dependency, Docker, CI or build file changed.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 03** on `main`.
- [ ] `checkpoint-week-03` identifies the submitted `main` commit.
