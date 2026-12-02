# CT417 Week 9 — Automated Testing & TDD

**Checkpoint 08**

> **Engineering question:** How do we change behaviour confidently without breaking what already works?

> **Week 9 goal:** Add the agreed CR-03 visit lifecycle to your accepted Week 8 PetClinic system through small **Red → Green → Refactor** cycles, then prove that status survives persistence and appears correctly at the HTTP boundary while earlier behaviour remains intact.

Work in the same persistent assigned PetClinic repository, individually or in a pair. This checkpoint continues your accepted [Week 8 work](../week-08/README.md); it does not reset the application to the teaching template. Pairs peer-review the focused pull request. Individuals complete the same review as a separate bounded self-review pass.

The original [CR-03 — Visit Lifecycle Status](../week-03/README.md) request is:

> Clinic staff need to distinguish visits that are scheduled, completed, or cancelled. The system should prevent obviously invalid changes to a visit's status.

The Week 9 technical wiki develops this into a small Visit-owned lifecycle, a service operation that coordinates persistence, and one status HTTP operation. Start with your team's existing CR-03 Issue and accepted criteria. If they conflict with the wiki's teaching contract below, make the conflict visible and obtain an authorised resolution **before** writing tests; do not silently replace an accepted stakeholder decision.

```text
accepted Week 8 main
    → confirm CR-03 behaviour
    → inspect current code and tests
    → test one behaviour Red
    → implement only enough for Green
    → Refactor with tests Green
    → repeat across model, persistence, service and HTTP
    → verify Week 8 regression and running container
    → review → merge → submit Checkpoint 08
```

## What this checkpoint produces

Keep evidence in normal repository work:

1. the **existing** CR-03 GitHub Issue, updated with the resolved lifecycle and acceptance criteria;
2. a focused `week09-tdd` branch and coherent Green commits;
3. the bounded Visit status model, persistence, service and HTTP changes required by the accepted contract;
4. focused JUnit 4 lifecycle, service, controller and representative HSQLDB save/reload tests;
5. one linked pull request with concise Red → Green → Refactor and regression evidence;
6. recorded peer review (pairs) or a separate bounded self-review (individuals), with findings resolved;
7. a reviewed, green revision merged to `main`; and
8. Checkpoint 08 submission tagged `checkpoint-week-09`.

Do not create a second CR-03 requirements Issue, a separate test report, screenshot collection, pasted full logs or a new CI pipeline. The Exam Registry is a separate instructor demonstration, not another PetClinic deliverable.

## Scope boundary

Keep PetClinic one application with its accepted Week 7 internal boundaries and Week 8 CR-02 filtering. The Week 9 wiki places the transition rule in `Visit`, coordination in the accepted Visit service, and HTTP translation in `VisitRestController`. Do not create a workflow engine, state-machine framework, extra service, new deployment, unrelated feature, or broad refactoring. Do not change CR-01 or CR-02 behaviour. Use the inherited JDK 11, Maven Wrapper, JUnit 4, Spring Test, MockMvc and Mockito stack; do not upgrade it. Week 10 owns systematic coverage, quality metrics and technical debt, so there is no test-count or coverage-percentage target here.

## Step 0 — Confirm the assigned repository and accepted Week 8 `main`

At the root of **your assigned** repository:

```bash
git remote -v
git status
git switch main
git pull --ff-only
git status
java -version
./mvnw --version
./mvnw --batch-mode clean verify
```

On Windows PowerShell, use `.\mvnw.cmd --version` and `.\mvnw.cmd --batch-mode clean verify`. Confirm a clean tree, JDK 11, accepted Week 8 CR-02 filtering, and green local verification and CI. Check that the controller uses the service boundary accepted in **your** Week 7/8 work. The original wiki assumes a focused `VisitService`; if your approved architecture differs, trace its actual route rather than rebuilding the old broad `ClinicService` façade or discarding prior work.

> **Expected result:** the before-change suite passes. A pre-existing compilation, fixture or CI failure is a starting-state problem, **not** a Week 9 Red test. Resolve it through the appropriate earlier-work process before using its output as TDD evidence. If `git pull --ff-only` stops or the tree is dirty, inspect the cause; do not discard existing work.

## Step 1 — Reopen CR-03 and establish the expected behaviour

Use the **CR-03 Issue created in Week 3**, not a duplicate. Read its client wording, accepted criteria, open questions and review discussion. Week 3 explicitly asked about the initial status for new and historical visits, allowed and forbidden transitions, who may change status, and repeating the same status. An allowed change must become observable; a rejected change must leave the previous state unchanged.

The original Week 9 wiki specifies this teaching contract:

| Current status | Requested status | Wiki outcome |
|---|---|---|
| New visit | — | `SCHEDULED` initially |
| `SCHEDULED` | `COMPLETED` or `CANCELLED` | Accepted |
| `COMPLETED` or `CANCELLED` | A different status | Rejected; previous status unchanged |
| Any status | Same status | No-op |

The wiki also treats missing, malformed or unsupported status input as invalid. It proposes `PUT /api/visits/{visitId}/status` with a JSON `status` property, returning `200` for accepted/no-op changes, `400` for invalid input, `404` for a missing visit, and `409` for a forbidden transition. The existing visit representation exposes status.

**Reconcile this with your accepted CR-03 Issue before implementation.** In particular, do not assume the wiki's initial state, terminal rules, same-state rule, endpoint or response codes supersede a different authorised decision already recorded by your team. Record the agreed contract and the reason for any deviation in the same Issue. If a material decision is unresolved, seek the normal client/lecturer clarification and leave that decision open until authorised. Check the status-change authorisation against the accepted access-control rules; do not weaken them.

## Step 2 — Create the focused branch

```bash
git switch -c week09-tdd
git status
```

Use an agreed equivalent branch name if your team has one; substitute it in later commands. Keep the branch about CR-03 and its verification.

## Step 3 — Inspect the accepted implementation and choose test boundaries

Read the versions on **your branch** of:

```text
src/main/java/org/springframework/samples/petclinic/model/Visit.java
src/main/java/org/springframework/samples/petclinic/repository/VisitRepository.java
src/main/java/org/springframework/samples/petclinic/rest/VisitRestController.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitSerializer.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitDeserializer.java
src/main/resources/db/hsqldb/initDB.sql
src/main/resources/db/hsqldb/populateDB.sql
src/test/java/org/springframework/samples/petclinic/rest/VisitRestControllerTests.java
src/test/java/org/springframework/samples/petclinic/service/clinicService/ClinicServiceSpringDataJpaTests.java
```

Also inspect your accepted visit service, its tests, and the Week 8 CR-02 regression checks; its package and name depend on the Week 7 decision. The inherited teaching template has no `VisitService.java` or lifecycle status yet, because each assigned repository evolves through the checkpoints. The inherited `Visit` is a JPA entity with custom JSON handling; the HSQLDB `visits` table and seed rows have no status. `ClinicServiceSpringDataJpaTests` shows the JUnit 4 Spring/HSQLDB profile and its inherited abstract tests show transactional examples.

Use the smallest boundary that observes each claim: a plain model test for the transition rule; a focused service test for lookup/delegation/save; one real HSQLDB test for persistence; MockMvc for HTTP status, body and error mapping; and the existing suite for regressions. A mock-only test cannot prove that status survives a database reload. Green tests alone do not prove the chosen rule was the right requirement.

## Step 4 — Select one first example and observe Red

Create `src/test/java/org/springframework/samples/petclinic/model/VisitLifecycleTests.java` using the repository's JUnit 4 conventions. Start with one behaviour from the **resolved** contract, such as “a new visit starts `SCHEDULED`” when that initial state was accepted. Construct a `Visit` and assert its observable status. Run just that test:

```bash
./mvnw --batch-mode test -Dtest=VisitLifecycleTests
```

On Windows PowerShell, use `.\mvnw.cmd --batch-mode test -Dtest=VisitLifecycleTests`. The original wiki's first Red is the missing status type or accessor: this directly identifies the missing capability. A failure caused by a typo, broken JDK, unrelated compilation, missing fixture or test setup does not count. Read the failure before changing production code. Record the test name, command and **why** it failed in brief notes for the PR.

> **Watch out:** Do not ask AI to generate the test and implementation together, then describe the result retrospectively as TDD. AI can suggest cases or explain a failure; you choose the oracle from the accepted requirement and observe Red yourself.

## Step 5 — Make the first test Green, then inspect the design

Add only the agreed status type and the minimum `Visit` state/accessor needed by the first example. For the wiki's contract, the values are `SCHEDULED`, `COMPLETED` and `CANCELLED`. Rerun `VisitLifecycleTests`. The intended result is Green for the behaviour just specified. Do not implement persistence, all transitions and HTTP in this first pass.

Refactor only if a small improvement is evident, then rerun the same test. If there is nothing useful to simplify, move on. A Refactor step preserves observable behaviour; it is not a licence to change the contract.

## Step 6 — Drive an allowed transition through another Red → Green loop

Add one model test for an accepted transition, such as `SCHEDULED → COMPLETED` under the wiki contract. Assert the status **after** the operation. Run `VisitLifecycleTests` and identify the relevant missing transition operation or incorrect state. Implement the minimum Visit-owned behaviour that makes this example Green, then rerun it.

The wiki permits a temporary implementation that accepts too much while the first allowed-transition example becomes Green. That temporary state is **not** the final invariant; the next Red must expose the forbidden path. Keep deliberate Red states local, not merged into `main`.

## Step 7 — Drive rejection and unchanged state

Add a model test for a forbidden transition, such as `COMPLETED → SCHEDULED`. It should fail because the temporary implementation accepts what the resolved contract rejects. Implement a small domain-specific lifecycle exception or equivalent accepted rejection signal and a guard in `Visit`. Check both the rejection **and that the Visit still has its previous status**. An exception-only assertion does not establish unchanged state.

Repeat short Red → Green cycles for the remaining meaningful cases in the agreed lifecycle: the other allowed path, forbidden terminal changes, same-state requests and invalid/null status as applicable. Do not copy the same whole transition matrix into every layer. Keep one owner for the invariant; the service and controller should not independently reimplement it.

> **Expected result:** each new test is Red for a known missing behaviour, then Green after the smallest relevant change. Refactor a repeated rule only while all focused tests stay Green.

## Step 8 — Persist status and update the active HSQLDB fixtures

Write a focused test for the persistence behaviour before completing that layer. Under the wiki contract, persist `VisitStatus` as a readable JPA enum name rather than its ordinal. Inspect how `Visit` is mapped, then add the status column to `src/main/resources/db/hsqldb/initDB.sql` and make existing seed visits have an agreed initial state in `populateDB.sql`.

> **Watch out:** the inherited `populateDB.sql` uses positional `INSERT INTO visits VALUES (...)` rows. Adding a column to `initDB.sql` without adjusting those rows, or changing the inserts to an explicit column list, will break startup. Keep the schema/data edit limited to status. Check any other active profiles in your accepted repository before claiming they are covered.

For the representative real-database test, follow the inherited JUnit 4 Spring Data JPA/HSQLDB profile and transactional rollback pattern. Use a confirmed visit fixture, change its status, save it, **flush and clear the JPA persistence context or otherwise force a genuine reload**, then assert the reloaded status. Merely fetching the same managed object again can give a false persistence result. One save/reload example is enough; model tests own the transition matrix. If the first Red is a schema/fixture failure caused by an incomplete new migration, fix the test environment and then observe a failure that actually expresses the missing persistence behaviour.

## Step 9 — Drive focused service coordination

Against the accepted service boundary, write one focused test for finding the visit, invoking its lifecycle rule and saving an accepted state. Add the smallest service operation needed, conceptually `changeVisitStatus(visitId, requestedStatus)`. In the wiki's Week 8 design this belongs on `VisitService`/`VisitServiceImpl`. Use your actual accepted service if it differs, and record the boundary choice in the PR.

Test a missing visit and a rejected transition without duplicating every model example. The service must not save a rejected state. If the repository-backed rejection path is tested, verify by a real reload that the stored status remains unchanged. Keep `Visit` responsible for validity; the service coordinates lookup and persistence.

## Step 10 — Drive the HTTP boundary with MockMvc

Write focused controller tests **before** the controller change, using the patterns in `VisitRestControllerTests` and the accepted service test double. Under the wiki contract, add `PUT /api/visits/{visitId}/status` with a small JSON request containing `status`. Prove an accepted change and returned visit, a forbidden change, malformed/missing/unsupported status input, and a missing visit as required by the resolved Issue. Test the HTTP status and response body, not merely that a service method was called.

Then implement the thinnest controller translation. The wiki maps accepted or same-state changes to `200`, invalid input to `400`, absent visit to `404` and the lifecycle conflict to `409`. Keep the existing authorisation annotation, JSON conventions and unrelated visit routes. If your accepted CR-03 contract differs, use and justify its approved outcomes rather than inventing new ones.

## Step 11 — Keep visit JSON round-tripping coherent

The inherited `Visit` uses `JacksonCustomVisitSerializer` and `JacksonCustomVisitDeserializer`, so adding a JPA field alone will **not** put status into the public representation. Add a focused JSON/controller assertion first. Under the wiki contract, the serializer emits the status name in the existing visit JSON; the deserializer handles a supplied supported status and preserves the accepted default when an older representation omits it. Preserve all existing visit fields.

Check how malformed status values are rejected rather than silently treated as a valid default. Avoid broad changes to POST, PUT or other routes beyond what status round-tripping requires. Re-run the relevant controller and JSON tests.

## Step 12 — Run focused tests, then full regression verification

Run the lifecycle test and whichever service/integration classes you actually created, plus the inherited controller class. For example, **only if all four classes exist with these names**:

```bash
./mvnw --batch-mode test -Dtest=VisitLifecycleTests,VisitServiceTests,VisitServiceSpringDataJpaTests,VisitRestControllerTests
./mvnw --batch-mode clean verify
```

PowerShell equivalents start with `.\mvnw.cmd`. If you placed the save/reload example in an existing integration class, use **its real class name** in the focused command. Read the failing test and Surefire report if a check fails; do not remove a regression test to make the build Green.

The full verification must cover the accepted Week 8 CR-02 filtered and unfiltered visit behaviour, existing `GET /api/visits/{visitId}`, and inherited tests. In the template, `VisitRestControllerTests` already exercises several visit routes; your evolved tests may cover more. A Green lifecycle model test does not prove HTTP or persistence, and a Green Maven build alone does not prove the lifecycle contract is correct.

## Step 13 — Verify the running Week 5 container route

After `clean verify` produces the checked JAR, reuse your accepted Week 5 Dockerfile. Do not redesign the image. From the repository root:

```bash
docker build --tag ct417-petclinic:week-09 .
docker image inspect ct417-petclinic:week-09
docker run --detach --rm \
  --name ct417-petclinic-week09 \
  --publish 127.0.0.1:9966:9966 \
  ct417-petclinic:week-09
docker logs ct417-petclinic-week09
```

Wait for completed startup. If the container or port name is already in use, inspect it before removing anything. Use a confirmed seeded visit ID and check its current status. The inherited HSQLDB seed has visit ID `1`, but confirm that your accepted data still does. For the wiki's contract, a fresh scheduled visit can be exercised with:

```bash
curl --include http://localhost:9966/petclinic/api/visits/1
curl --include --request PUT \
  --header "Content-Type: application/json" \
  --data '{"status":"COMPLETED"}' \
  http://localhost:9966/petclinic/api/visits/1/status
curl --include --request PUT \
  --header "Content-Type: application/json" \
  --data '{"status":"SCHEDULED"}' \
  http://localhost:9966/petclinic/api/visits/1/status
```

Use `curl.exe` in PowerShell; the PUT requests may be written on one line. In Windows PowerShell 5.1, escape the inner quotes: `--data '{\"status\":\"COMPLETED\"}'`. PowerShell 7.3 or later works as written; check with `$PSVersionTable.PSVersion`. Under the wiki contract, observe status in the GET representation, `200` for the first transition and `409` for the return attempt. Fetch the same visit again to confirm it remains `COMPLETED` after the rejected request. These claims depend on the resolved contract and a fresh compatible seed; if your accepted fixture begins in another state, choose a valid fresh visit and follow your approved cases.

Also repeat the Week 8 unfiltered and filtered GET requests using a **confirmed** pet ID from your current data:

```bash
curl --include http://localhost:9966/petclinic/api/visits
curl --include 'http://localhost:9966/petclinic/api/visits?petId=YOUR_CONFIRMED_PET_ID'
docker stop ct417-petclinic-week09
```

Substitute the real pet ID; quote the URL so the shell does not interpret `?`. Confirm the filtered subset and original unfiltered behaviour remain as accepted. The HSQLDB container is disposable, so the runtime requests support behaviour in this instance, not a claim that data survives container removal.

## Step 14 — Inspect the complete diff and record TDD evidence

```bash
git status
git diff --check
git diff
```

The diff should be limited to the agreed lifecycle model, minimal schema/fixtures, accepted service boundary, thin HTTP route/JSON handling and tests. Preserve Week 8 CR-02 and other existing behaviour. Remove unrelated cleanup and any deliberate failing experiments before committing.

In the PR description, record a compact table or short sequence for at least the first domain loops and the persistence/HTTP checks:

| Behaviour | Red observed and why | Green result | Refactor/recheck |
|---|---|---|---|
| New visit state | Test name, command, relevant failure | Focused result | What changed, or none |
| Allowed/rejected transition | Test name, relevant failure | Focused result | Suite remained Green |
| Persistence/HTTP | Relevant first failure | Save/reload or MockMvc result | Regression result |

This is concise evidence of **test-first order**, not a full terminal transcript. Include the final `clean verify` result, container outcomes and Week 8 regression checks. A final test file alone cannot show that the test was written and run before implementation. Do not commit or push deliberately broken Red states solely for a screenshot or timeline.

## Step 15 — Commit coherent Green work and open the linked PR

After focused and full checks are Green:

```bash
git add -A
git diff --staged --check
git diff --staged
git commit -m "Implement visit lifecycle status test-first"
git push -u origin week09-tdd
```

If your branch has a different name, use it in the push command. Open **one focused PR** linked to the existing CR-03 Issue. State the resolved behaviour, chosen service boundary, tests observed Red then Green, persisted save/reload evidence, HTTP outcomes, Week 8 regression result and scope boundaries. Keep commits coherent and Green; local Red observations belong in the PR evidence.

## Step 16 — Review, resolve findings and merge

For **pairs**, the other student reviews the code, tests and PR evidence. For **individuals**, perform the same bounded review as a separate pass and record it in the PR. Ask:

- Do the tests express the accepted CR-03 criteria independently of the implementation?
- Is each claimed Red caused by the intended missing behaviour?
- Does `Visit` own the rule, while the service coordinates and the controller translates HTTP?
- Does a forbidden change leave in-memory and stored status unchanged?
- Does the HSQLDB test genuinely reload, and do the seed rows match the schema?
- Are malformed input, missing visit, allowed and forbidden results handled as agreed?
- Do existing visits JSON, authorisation, CR-02 filtering and other visit routes still work?
- Did any implementation, dependency, workflow or test-count work stray beyond Week 9?

Resolve findings **on the same PR**, rerun affected focused checks and `./mvnw --batch-mode clean verify` (or PowerShell equivalent), and wait for the existing CI to be Green. Merge only the reviewed, accepted Green revision. Then:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** clean `main` contains Week 8 behaviour plus the reviewed CR-03 lifecycle, status representation, persistence and tests. This accepted Green state becomes the Week 10 starting point. If CI fails after merge, correct it through the normal focused branch/PR/review route before submission.

## Step 17 — Submit Checkpoint 08

Submit **only after** review is complete, changes are merged to `main`, and CI for the accepted revision is Green.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **09**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 09
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 08**; the workflow week selector is **09**, not `08`.

The expected tag is:

```text
checkpoint-week-09
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-09` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that CI is Green for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 09** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-09` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used the same persistent assigned repository and began from clean, accepted Week 8 `main` with CR-02 and green CI.
- [ ] I reopened the existing CR-03 Issue and resolved any conflict between its criteria and the Week 9 wiki contract before coding.
- [ ] I inspected the accepted Visit/service/controller path, custom JSON handling, HSQLDB scripts and existing tests.
- [ ] I used a focused `week09-tdd` branch or an agreed equivalent.
- [ ] I observed meaningful Red, minimum Green and behaviour-preserving Refactor in small cycles.
- [ ] Domain tests cover agreed initial, allowed, forbidden, same-state and invalid cases; rejected changes leave status unchanged.
- [ ] Status is persisted readably; HSQLDB schema and seed rows agree.
- [ ] One repository-backed test genuinely reloads a saved status.
- [ ] Service and controller tests check coordination and agreed HTTP responses without repeating the whole domain matrix.
- [ ] Existing visit JSON and access-control behaviour remain coherent.
- [ ] Focused tests and the full JDK 11 Maven Wrapper verification pass.
- [ ] The accepted Week 8 unfiltered/filtered visit behaviour and existing visit routes still work.
- [ ] The Week 5 container route was rebuilt from the checked JAR and bounded runtime status/CR-02 checks were inspected.
- [ ] The linked PR contains concise test-first, persistence, HTTP and regression evidence.
- [ ] Pair peer review or a recorded separate individual self-review is complete; findings are resolved.
- [ ] The final diff is focused, reviewed, merged and CI Green on clean `main`.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 09** on `main`.
- [ ] `checkpoint-week-09` identifies the submitted `main` revision recorded by Classroom50.
