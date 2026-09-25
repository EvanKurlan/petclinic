# CT417 Week 2 — Team Workflow, Git & Inherited Software

**Checkpoint 01**

Week 1 was setup and readiness only; it was not an assessed checkpoint. Week 2 is the first assessed PetClinic checkpoint.

> **Engineering question:** Can a team take controlled ownership of an inherited working system?

Complete this sequence in order. Your team will synchronise the accepted baseline, isolate one documentation change on a meaningful branch, trace an inherited request through the source, and move the resulting audit through pull request review into accepted shared state.

## What this checkpoint is about

The application already works. This checkpoint establishes whether the team can understand a bounded part of that inherited system and control how a change enters shared history.

The workflow is:

```text
work item
    ↓
branch
    ↓
change
    ↓
commit
    ↓
push
    ↓
pull request
    ↓
peer/self-review
    ↓
merge
    ↓
main
```

This week your team is **not changing application behaviour**. The only intended repository content change is:

```text
docs/week-02-system-audit.md
```

Do not modify Java source, tests, configuration, dependencies or build files. Formal requirements and change-management work begin in Week 3.

## Starting state

Begin from the accepted Week 1 baseline in your assigned persistent private PetClinic repository supplied through Classroom50. Classroom50 generates that repository from the canonical teaching template:

```text
CS-UniversityOfGalway-Teaching/ct417-2627-petclinic
```

Use this same assigned repository throughout Weeks 2–11.

The inherited teaching baseline is:

| Item | Baseline |
|---|---|
| Upstream application | Spring PetClinic REST `v2.1.5` |
| Locked upstream commit | `2cd2f9c7a3eee55d7c6d09fa100e02341ae27070` |
| Spring Boot | `2.1.5.RELEASE` |
| CT417 runtime | JDK 11 |
| Accepted shared branch | `main` |

Week 1 should already have established that Java 11 is active, the inherited build and tests run, PetClinic starts, and the known owners endpoint responds. If that baseline is not healthy, complete the [Week 1 setup and readiness guide](../week-01/README.md) before beginning this checkpoint.

> **Watch out:** Do not mix environment repair with Week 2 Git and team-workflow changes. When both are in flight, a failure no longer tells you which one caused it.

## Step 0 — Confirm Classroom50 repository access and membership

Open a terminal at the root of your assigned repository and observe what this copy is connected to:

```bash
git remote -v
git status
```

`git remote -v` reports the configured remote addresses. `git status` reports the current branch, working tree and staging area. Neither command changes history.

> **Expected result:** You are working in the persistent private PetClinic repository assigned through Classroom50 rather than the upstream Spring PetClinic repository. If you are working as a pair, both students can read and push to the assigned repository. In all cases, `main` represents accepted shared state.

The assigned Classroom50 repository was generated from `CS-UniversityOfGalway-Teaching/ct417-2627-petclinic` and is the repository you will continue to use through Week 11. Do not work directly against the canonical teaching template or upstream Spring PetClinic repository.

## Step 1 — Establish the Week 2 work item

Make the work visible before starting it, using the tracker or work-item route confirmed by the module team. Record the checkpoint goal, name an owner and keep the item small.

The work item should cover only:

- orienting the team in the inherited repository;
- tracing `GET /api/visits` from observable behaviour to source;
- writing `docs/week-02-system-audit.md`; and
- reviewing and merging the audit.

If your team has not been given a tracker, use a short written item agreed by the team. Do not invent a process the module has not adopted, and do not turn the item into a formal requirements specification. Requirements and change management belong to Week 3.

## Step 2 — Synchronise the accepted shared state

Establish where you are and obtain the team's current accepted history **before** creating a branch:

```bash
git status
git switch main
git pull --ff-only
git status
```

`git status` observes state. `git switch main` selects the accepted branch. `git pull --ff-only` obtains remote commits and integrates them only when local `main` can move directly forward without an unexpected local merge. The second `git status` confirms the result.

> **Expected result:** The working tree is clean and local `main` reflects the accepted team state.

### Troubleshooting synchronisation

- If the working tree is not clean, do not discard the changes blindly. Run `git diff` and establish what the local edits are and who owns them before deciding whether to keep, record or abandon them.
- If `git pull --ff-only` stops because local and remote histories have diverged, inspect the divergence with your team before continuing. Do not hide it with an unplanned merge.

## Step 3 — Create the Week 2 working branch

Isolate the audit from accepted shared state:

```bash
git switch -c week02-inherited-system
git status
```

The branch begins at the current `main` commit. New commits advance this branch rather than accepted `main`.

> **Expected result:** `git status` reports that you are on `week02-inherited-system` with a clean working tree.

## Step 4 — Orient yourself in the inherited repository

Locate these artefacts. You are finding them and recording what they establish, not learning every implementation detail or changing them.

| Artefact | What to notice |
|---|---|
| `CT417_BASELINE.md` | The teaching baseline and inherited upstream history. |
| `pom.xml` | The Maven build and dependency definition. Build automation returns in Week 4. |
| `src/main/java` | Application source, including REST, service and repository packages. |
| `src/main/resources` | Runtime configuration and data resources. |
| `src/main/resources/application.properties` | Active profiles, port `9966`, context path `/petclinic/` and other inherited settings. |
| `src/test/java` | Existing automated tests that provide bounded behavioural evidence. Testing and TDD return in Week 9. |
| `.travis.yml` | Inherited legacy continuous-integration configuration. Continuous integration returns in Week 4. |

Then locate the files needed for the visit trace:

| Role | Repository path |
|---|---|
| REST entry point | `src/main/java/org/springframework/samples/petclinic/rest/VisitRestController.java` |
| Service contract | `src/main/java/org/springframework/samples/petclinic/service/ClinicService.java` |
| Service implementation | `src/main/java/org/springframework/samples/petclinic/service/ClinicServiceImpl.java` |
| Persistence boundary | `src/main/java/org/springframework/samples/petclinic/repository/VisitRepository.java` |
| Relevant controller test | `src/test/java/org/springframework/samples/petclinic/rest/VisitRestControllerTests.java` |

Record paths rather than copying whole files. Spring architecture belongs to Week 7; today you only need to navigate far enough to verify this request path.

## Step 5 — Start from observable behaviour

Orientation starts with something the running system actually does, not with a file listing.

If PetClinic is not running, start the accepted baseline in its own terminal.

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell or Command Prompt:

```powershell
.\mvnw.cmd spring-boot:run
```

Leave that terminal running. In a second terminal, request the inherited visits collection.

On macOS or Linux:

```bash
curl --include http://localhost:9966/petclinic/api/visits
```

On Windows PowerShell:

```powershell
curl.exe --include http://localhost:9966/petclinic/api/visits
```

> **Expected result:** An HTTP success response and a JSON body containing visit data.

> **Evidence boundary:** This proves that the currently running baseline exposes this behaviour. It does not explain how the behaviour is implemented or prove that every visits behaviour works.

### Troubleshooting the visits request

- If the connection is refused, check the terminal running PetClinic.
- If the route is not found, check port `9966`, the `/petclinic/` context path and the `/api/visits` route before changing any configuration.
- If the accepted Week 1 baseline no longer starts, stop and diagnose that baseline problem separately. Do not edit application source as part of this checkpoint.

## Step 6 — Trace the request inward

Now answer the question that the HTTP response cannot: which code produced it? Open each file yourself and confirm every link before writing it down.

1. **Controller:** Open `VisitRestController.java`. Find the class-level request mapping and `getAllVisits`. Confirm which request enters here and which service method the controller calls.
2. **Service contract:** Open `ClinicService.java` and find `findAllVisits`. The controller depends on this interface rather than a specific implementation; that distinction is enough for Week 2.
3. **Service implementation:** Open `ClinicServiceImpl.java`, find `findAllVisits` and identify the repository call it makes.
4. **Repository:** Open `VisitRepository.java` and find `findAll`. Stop at this boundary. How persistence is implemented is not a Week 2 question.
5. **Test:** Open `VisitRestControllerTests.java` and read `testGetAllVisitsSuccess`. Establish exactly what the test exercises.

The inherited trace is:

```text
GET /api/visits
→ VisitRestController#getAllVisits
→ ClinicService#findAllVisits
→ ClinicServiceImpl#findAllVisits
→ VisitRepository#findAll
```

The relevant inherited test is:

```text
VisitRestControllerTests#testGetAllVisitsSuccess
```

The test stubs `ClinicService#findAllVisits`, performs the collection request and expects HTTP 200, JSON content and representative visit fields.

> **Evidence boundary:** This supports controller behaviour under a mocked-service test setup. It does not prove live persistence or every visits behaviour. Your audit must preserve that distinction.

## Step 7 — Optional AI-assisted orientation

If you use an assistant to orient yourself, ask it for a trace, not a change:

> Trace the request flow for `GET /api/visits` in this repository. Identify the controller, service and repository involved. Do not modify any files.

**AI can accelerate orientation. The repository remains the source of truth.** Open every named file. Verify the route annotation, each method call and the relevant test. Correct the explanation wherever the source disagrees. Do not use AI to generate application changes or an unverified audit in Week 2.

## Step 8 — Create the inherited-system audit

Create `docs/week-02-system-audit.md`. If the `docs` directory is not present yet, create it as part of creating this file. Fill the scaffold from the repository work you have just completed and use your own words.

```markdown
# Week 2 — Inherited System Audit

## Baseline
- Repository:
- Runtime:
- Build/test state:

## Request traced
- Request:
- Controller:
- Service contract:
- Service implementation:
- Repository:

## Behavioural evidence
- Relevant test:
- What this test supports:
- What it does not establish:

## Repository orientation
- Build definition:
- Runtime configuration:
- REST code:
- Tests:
- Inherited CI:

## Initial engineering observations
- Observation:
  - Evidence:
- Observation:
  - Evidence:
```

Each observation needs the repository evidence that supports it. These observations are breadcrumbs for later weeks; do not fix anything you notice and do not convert the audit into a formal requirements document.

> **Content boundary:** This audit is the only intended repository content change for Checkpoint 01. Do not modify application code, tests, `pom.xml`, runtime configuration or dependencies to make an observation neater.

## Step 9 — Inspect the proposed change before staging

```bash
git status
git diff
```

`git status` shows changed and untracked files. `git diff` shows unstaged changes to tracked files. Because a newly created audit is untracked, it may not appear in `git diff`; read the file directly now, then inspect its full contents after staging.

> **Expected result:** `docs/week-02-system-audit.md` is the only meaningful project change.

### Troubleshooting an unexpected diff

If application source, tests, build files or configuration appear in the change set, stop and inspect them before continuing. Do not blindly delete somebody else's work. Establish what changed and why, then resolve it with the person who made it. The Week 2 proposal must remain documentation-only.

## Step 10 — Stage deliberately

Stage only the audit:

```bash
git add docs/week-02-system-audit.md
git status
```

`git add` does not save the file; it selects content for the proposed next commit.

## Step 11 — Inspect the staged proposal

```bash
git diff --staged
```

This command answers the question that matters immediately before recording history: **what exactly would I commit now?**

> **Expected result:** The staged diff contains the completed audit and nothing else. If it contains more, correct the staged selection before committing.

## Step 12 — Commit the coherent change

```bash
git commit -m "Document inherited system baseline"
```

Inspect the recorded history:

```bash
git log --oneline -5
```

The commit records the staged snapshot. Its message states the outcome so a future reader does not have to reconstruct the intent from the diff.

> **Expected result:** The branch contains one meaningful commit for the completed inherited-system audit, with no application changes included.

## Step 13 — Push the branch

```bash
git push -u origin week02-inherited-system
```

The commit already exists locally. Push shares the branch with the remote so that the pull request can be reviewed.

> **Expected result:** `week02-inherited-system` becomes visible in the assigned team repository.

## Step 14 — Open the pull request

In the repository browser:

1. Locate the newly pushed `week02-inherited-system` branch.
2. Open a pull request with **base** set to `main` and **compare** set to `week02-inherited-system`.
3. Give it a meaningful title that names the outcome rather than merely naming the file.
4. Reference the Week 2 work item if your team is using one.
5. In the description, identify what the team inspected, the request it traced and the documentation that changed.
6. Confirm that the Files changed view contains only `docs/week-02-system-audit.md`.
7. Create the pull request. For paired work, request review from the other student. For individual work, continue to the same bounded review as a self-review.

A pull request is a proposal to integrate one branch into another. It is part of the assessed engineering evidence, not merely a merge button.

## Step 15 — Review the pull request

The pull request must receive a bounded review before merge:

- **Paired work:** the other student performs the peer review.
- **Individual work:** the author performs the same bounded self-review in the pull request before merging.

Open **Files changed**, read the actual diff and use this checklist:

- Does the audit describe this repository rather than a generic Spring application?
- Does it preserve the exact request path from `VisitRestController#getAllVisits` through `VisitRepository#findAll`?
- Are the file, class and method names accurate?
- Does it name `VisitRestControllerTests#testGetAllVisitsSuccess` and describe the mocked-service evidence boundary correctly?
- Is every initial engineering observation supported by repository evidence?
- Is the change documentation-only and focused?
- Does the commit describe one coherent change?
- Does the audit avoid claims that its evidence cannot establish?

Complete the review only when you understand the proposal and find it acceptable. For paired work, the reviewer records the peer-review outcome through the pull request. For individual work, inspect the pull request with the same discipline and correct anything the self-review identifies before merge. Review is an engineering judgement that the proposed shared state is sound.

## Step 16 — Correct the same branch if required

If peer review or self-review identifies a correction, make it on `week02-inherited-system`. Do not open a new branch or pull request for each review correction.

Inspect the local correction:

```bash
git status
git diff
```

Stage only the audit, inspect the exact staged correction, record it and push it:

```bash
git add docs/week-02-system-audit.md
git diff --staged
git commit -m "Cite repository call and REST test in trace"
git push
```

The open pull request updates automatically because it represents the branch proposal rather than a fixed snapshot. The example correction message is appropriate only when it describes the correction actually made; otherwise use a concise message that truthfully describes your change.

## Step 17 — Merge the reviewed proposal

Merge the reviewed pull request using the repository's agreed merge method. Do not choose or prescribe a different merge strategy solely for this checkpoint.

Update or close the related work item through the confirmed team process. After the merge, `main` represents the newly accepted shared state.

## Step 18 — Synchronise local `main`

Return the local repository to accepted shared state:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** Local `main` contains `docs/week-02-system-audit.md` and the working tree is clean.

A documentation-only change does not require rerunning every Week 1 runtime command. If application source or configuration changed unexpectedly, that is a review failure: investigate it rather than absorbing it into `main`.

## Step 19 — Submit Checkpoint 01

Submit the accepted Week 2 state from your assigned Classroom50 PetClinic repository:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **02**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 02
→ ensure main is selected
→ Run workflow
```

> **Expected result:** `checkpoint-week-02` exists and Classroom50 records the tagged commit as the Week 2 submission.

### Resubmission before the deadline

If corrections are needed, make them through the same branch and pull-request workflow, merge the corrected work into `main`, and run **Submit CT417 Checkpoint** for Week 02 again. The existing `checkpoint-week-02` tag moves to the latest submitted `main` commit, and Classroom50 records that tagged commit as the updated submission.

## Verification

Each team member should be able to answer these questions from the completed work:

1. Which repository and branch represent accepted shared state?
2. What was isolated on `week02-inherited-system`?
3. What changed locally before anything was shared remotely?
4. What did the pull request and peer/self-review add beyond the Git commit?
5. What evidence shows that the required peer review or bounded self-review was completed?
6. What did the `GET /api/visits` trace establish about PetClinic?
7. What does the mocked controller test support, and what does it leave unknown?
8. Why is a formal change request or feature implementation outside Week 2?

## Required repository state

At the end of Checkpoint 01:

- `docs/week-02-system-audit.md` exists on `main`;
- the audit records the inherited baseline, exact request trace, relevant test, repository orientation and initial evidence-grounded observations;
- application source, tests, `pom.xml`, dependencies and runtime configuration remain unchanged;
- the Week 2 work is visible in meaningful branch and commit history;
- the pull request received peer review for paired work or the same bounded self-review for individual work;
- any required correction was made on the same branch and remained visible in the pull request;
- the reviewed proposal was merged using the repository's agreed merge method;
- local `main` is synchronised and the working tree is clean;
- the **Submit CT417 Checkpoint** workflow completed successfully for Week 02 against `main`;
- `checkpoint-week-02` identifies the submitted commit; and
- that tagged commit is the final submitted `main` state recorded by Classroom50.

## Evidence and submission boundary

The repository itself should provide the evidence. Do not create screenshots, a separate report, presentation slides, copied Git logs or a long reflection document.

The expected evidence is:

- `docs/week-02-system-audit.md`;
- the Week 2 pull request and associated commit history;
- peer review for paired work or the bounded pull-request self-review for individual work;
- the merged state on `main`;
- a successful **Submit CT417 Checkpoint** workflow run for Week 02;
- the `checkpoint-week-02` tag; and
- the final submitted `main` commit identified by that tag and recorded by Classroom50.

No application implementation is part of Checkpoint 01. Week 3 introduces formal requirements and change management; do not begin that work here.

## Final checkpoint checklist

- [ ] Week 1 setup and readiness are complete.
- [ ] Every team member is using the assigned CT417 team repository.
- [ ] The bounded Week 2 work item has an owner.
- [ ] Local `main` was clean and synchronised before branching.
- [ ] The audit was created on `week02-inherited-system`.
- [ ] The exact `GET /api/visits` request trace was verified against the inherited source.
- [ ] `VisitRestControllerTests#testGetAllVisitsSuccess` was inspected and its evidence boundary recorded.
- [ ] `docs/week-02-system-audit.md` is the only repository content change.
- [ ] The staged diff was inspected before committing.
- [ ] The branch contains a meaningful commit and was pushed to `origin`.
- [ ] A pull request proposed the branch into `main`.
- [ ] The pull request received peer review for paired work or the same bounded self-review for individual work.
- [ ] Any corrections were made on the same branch and reviewed again where necessary.
- [ ] The reviewed proposal was merged using the repository's agreed merge method.
- [ ] Local `main` contains the audit and the working tree is clean.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 02** against `main`.
- [ ] `checkpoint-week-02` exists and identifies the final submitted `main` commit recorded by Classroom50.
- [ ] No Java source, tests, build configuration, dependencies or application behaviour changed.
