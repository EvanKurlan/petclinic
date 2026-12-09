# CT417 Week 8 — API Engineering & Runtime Evolution

**Checkpoint 07**

> **Engineering question:** Can we change the inside without surprising existing clients?

> **Week 8 goal:** Add an optional `petId` filter to `GET /api/visits` for CR-02, authored and validated as an OpenAPI 3 contract before coding, without changing what existing clients see.

Work in the same persistent assigned PetClinic repository as earlier checkpoints, individually or in a pair. Pairs peer-review one focused pull request; individuals perform and record a separate bounded self-review.

The assigned change is [Week 3 CR-02 — Filter Visits by Pet](../week-03/README.md):

> Staff currently have to retrieve the full visit list and inspect it manually. They need to be able to retrieve visits for a particular pet without breaking the existing visit-list behaviour.

The intended additive design is `GET /api/visits?petId={integer}` alongside `GET /api/visits`. Reuse your team's accepted Week 3 criteria for cases that the client wording did not settle. The Week 8 technical wiki in the CT417 teaching materials explains the wider API concepts; this practical applies them to your repository.

```text
accepted previous-checkpoint main
    → reopen existing CR-02 Issue
    → inspect public and internal baseline
    → write and validate API contract
    → implement the smallest compatible change
    → verify old and new behaviour
    → review → merge → submit Checkpoint 07
```

## What this checkpoint produces

Keep evidence with normal engineering work:

1. the **existing** CR-02 GitHub Issue, with accepted criteria or open questions visible;
2. a focused `week08-api-evolution` branch and meaningful commits;
3. a validated OpenAPI 3 contract at `docs/openapi/week-08-visits.yaml`;
4. minimal implementation and focused regression checks;
5. one pull request linked to CR-02 with concise before/after compatibility evidence;
6. peer review (pairs) or recorded separate self-review (individuals), with findings resolved;
7. a green accepted revision merged to `main`; and
8. Checkpoint 07 submission tagged `checkpoint-week-08`.

Do not create a second requirements Issue, separate report, screenshot collection, full-log archive, new GitHub Project or deployment diary.

## Week 8 scope boundary

This is **API contract evolution**, not an architecture or runtime migration. Continue from the architecture your team accepted in [Week 7](../week-07/README.md), whether that uses the inherited `ClinicService` or a narrower Visit boundary. Do not redo that decision, introduce microservices, serverless, Kubernetes or cloud deployment, or modernise Spring Boot, Springfox, Java or dependencies. Week 9 owns a deeper testing and TDD programme; add only the regression coverage needed to protect this change.

Keep the established context path, response representation and access-control rules. Do not implement CR-01 or CR-03, change unrelated routes, add a new schema, or make a general search API.

## Step 0 — Confirm the assigned repository and accepted `main`

At the root of your assigned repository:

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

On Windows PowerShell, use `.\mvnw.cmd --version` and `.\mvnw.cmd --batch-mode clean verify`. Confirm this is your persistent assigned repository, not the canonical teaching template or upstream PetClinic. `main` should be clean, current, contain your accepted previous-checkpoint work and have green CI. Both Java and the Wrapper must use **JDK 11**. The inherited system is Spring PetClinic REST `v2.1.5` on Spring Boot `2.1.5.RELEASE`; see [CT417_BASELINE.md](../../CT417_BASELINE.md). Do not reset evolved `main` to the historical upstream commit. Confirm `BUILD SUCCESS` and inspect the test result **before** creating the Week 8 branch. If this before-state build fails, resolve the earlier problem through its own workflow; record the baseline result briefly in the CR-02 Issue or later PR.

> **Watch out:** If `git pull --ff-only` stops or the tree is dirty, inspect the divergence or local changes before proceeding. Do not discard them. If accepted previous-checkpoint work is missing, resolve that starting-state problem first rather than recreating it in this branch.

## Step 1 — Reopen the existing CR-02 Issue

Find the **CR-02 Issue created in Week 3**; do not open a duplicate requirements Issue. Read the client request, your team's clarification and acceptance criteria. Check that these decisions are sufficiently clear before implementation:

| Question | Check against your accepted Issue |
|---|---|
| External identity | What value identifies a pet? |
| Existing callers | What happens when `petId` is omitted? |
| Matching pet | What is returned when visits exist? |
| Known pet without visits | What status and body were agreed? |
| Unknown pet | Is it distinguishable from a known pet with no visits, and what response was agreed? |
| Malformed value | What response is agreed for an invalid pet ID? |

Add any clarification to the **same Issue**. Do not invent an unresolved response in code. For example, unknown pet → `404` and known pet with no visits → `200 []` is one possible team contract, **not** a universal course requirement. If a response remains unauthorised, keep it visible and obtain the normal client/course clarification before implementing that case. Link this Issue from the Week 8 PR.

## Step 2 — Create the focused branch

```bash
git switch -c week08-api-evolution
git status
```

Use an agreed equivalent name if your team has one, and substitute it in later commands. Keep CR-02, its contract and its evidence in one proposal. The branch should start clean.

## Step 3 — Observe the inherited visits API before editing

With JDK 11 active, start the accepted application in one terminal:

```bash
./mvnw --batch-mode spring-boot:run
```

On Windows PowerShell, use `.\mvnw.cmd --batch-mode spring-boot:run`. Wait for completed startup. The controlled baseline uses profiles `hsqldb,spring-data-jpa`, port `9966` and context path `/petclinic/`. In another terminal:

```bash
curl.exe --include http://localhost:9966/petclinic/api/visits
```

In PowerShell use `curl.exe`, since `curl` may be an alias. Note the status, content type, JSON shape and visit/pet IDs present in **your current data**. The inherited non-empty collection returns `200` with JSON. `VisitRestController.getAllVisits()` deliberately returns **`404 NOT_FOUND` when the full collection is empty**. Preserve that unfiltered rule; changing it to `200 []` is not an automatic improvement here.

Choose an observed visit ID and inspect the existing individual route:

```bash
curl.exe --include http://localhost:9966/petclinic/api/visits/YOUR_CONFIRMED_VISIT_ID
```

Replace the final segment with a real visit ID. `GET /api/visits/{visitId}` already means **retrieve a visit by visit ID**. It cannot be replaced by `GET /api/visits/{petId}` without breaking clients.

> **Expected result:** You can state the old collection and individual-visit behaviour before deciding on the new one. If startup fails, check JDK 11, active profiles and whether port 9966 is in use. If your accepted Week 7 repository differs from the template, record the difference rather than assuming the template is your current state.

## Step 4 — Trace the public and internal path

Read the accepted versions of:

```text
src/main/java/org/springframework/samples/petclinic/rest/VisitRestController.java
src/main/java/org/springframework/samples/petclinic/service/ClinicService.java
src/main/java/org/springframework/samples/petclinic/service/ClinicServiceImpl.java
src/main/java/org/springframework/samples/petclinic/repository/VisitRepository.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitSerializer.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitDeserializer.java
src/main/java/org/springframework/samples/petclinic/security/DisableSecurityConfig.java
src/main/resources/application.properties
src/test/java/org/springframework/samples/petclinic/rest/VisitRestControllerTests.java
```

Follow any narrower service boundary accepted in Week 7. The inherited template's `getAllVisits()` calls `findAllVisits()` and returns `404` for an empty collection; `getVisit(visitId)` is a separate route. Both GET operations have a `@PreAuthorize` rule. The custom serializer shapes the visit JSON; inspect the deserializer as part of the inherited representation boundary. The inherited `application.properties` sets `petclinic.security.enable=false`. Check the actual setting on your accepted branch and distinguish the controller annotation from the security behaviour that is active at runtime. Existing controller tests cover unfiltered success/empty and individual lookup.

Identify the **externally visible boundary**: method, path, optional parameters, security, status, content type, JSON shape and meaning. Record the relevant before-change facts briefly in the CR-02 Issue or draft PR. A green build alone does not prove an old client sees the same behaviour.

## Step 5 — Find the inherited pet-specific lookup

Before designing persistence work, inspect the actual service and repository. The inherited template already has:

```java
Collection<Visit> findVisitsByPetId(int petId);
List<Visit> findByPetId(Integer petId);
```

`ClinicServiceImpl.findVisitsByPetId` delegates to `VisitRepository.findByPetId`. Your Week 7 work may expose that capability through another **in-process** Visit service. Reuse the existing repository query through the accepted boundary; do not restore an obsolete controller dependency, duplicate the query, filter all visits in memory or change the schema.

> **Watch out:** A visit query returning no rows does not itself distinguish an unknown pet from a known pet with no visits. If the accepted CR-02 contract distinguishes them, identify the smallest justified existence check. Do not add one merely to impose a status rule the team never agreed.

## Step 6 — Inspect existing generated documentation

The running inherited baseline exposes Springfox/Swagger 2-generated documentation at these **verified** local URLs:

```text
http://localhost:9966/petclinic/swagger-ui.html
http://localhost:9966/petclinic/v2/api-docs
```

Open the UI and inspect `/api/visits` and `/api/visits/{visitId}`. You may request the generated JSON:

```bash
curl.exe --include http://localhost:9966/petclinic/v2/api-docs
```

On PowerShell, use `curl.exe`. `/v2/api-docs` names the generated **Swagger 2** document; it does not version the visits route. `ApplicationSwaggerConfig` configures it. **OpenAPI is the contract specification; Swagger Editor and UI are tooling.** This checkpoint also requires a small authored OpenAPI 3 document; do not add a new Spring Boot documentation dependency or migrate Springfox.

After recording these baseline observations, return to the terminal running PetClinic and press **Ctrl+C**. Confirm it has stopped before changing or restarting the application; otherwise later requests may still reach the old process or port 9966 may be occupied.

## Step 7 — Settle the additive design

Record the intended public design in the existing CR-02 Issue:

```http
GET /api/visits
GET /api/visits?petId={integer}
```

The first request retains its full-list path and semantics. The optional query parameter identifies a pet for the second. The existing `/api/visits/{visitId}` identifies a **visit**, so it is not an alternative pet filter. Do not make `petId` mandatory.

Before editing Java, write down the agreed status, body and content type for: no parameter; valid pet with visits; known pet with none; unknown pet; malformed input. Preserve the inherited `404` for an empty **unfiltered** collection. Use the accepted Issue for the new cases rather than copying the unfiltered status automatically. If your team proposes an equivalent alternative design, use it only where the wiki and accepted Issue explicitly permit that choice, and justify its compatibility effect.

## Step 8 — Author the OpenAPI contract before coding

Create `docs/openapi/week-08-visits.yaml` on this branch **before modifying the controller** (create the `docs/openapi/` directory if it does not yet exist). It must be a valid OpenAPI **3** YAML document containing:

- `openapi` version and `info`;
- local `servers` URL `http://localhost:9966/petclinic`, with paths beginning `/api/visits` so the context path is not repeated;
- `GET /api/visits` with optional integer `petId` query parameter, its meaning and omission behaviour;
- successful collection response schema based on the **observed** visit JSON;
- inherited unfiltered status/response semantics and the team's agreed filtered, empty, unknown and malformed cases;
- enough description to show that a caller without `petId` keeps its existing contract.

Describe `/api/visits/{visitId}` where needed to make the route distinction clear. Do not specify a mandatory filter or promise unagreed error responses. This is the **proposed public contract**, not an implementation or a replacement for legacy generated Swagger 2.

> **Expected result:** The contract file exists and is reviewable before any controller diff. If a status or schema is uncertain, return to the Issue and source observation rather than inventing it in YAML.

## Step 9 — Validate the OpenAPI document

Open [Swagger Editor](https://editor.swagger.io/) and paste or import `docs/openapi/week-08-visits.yaml`. Confirm it parses as OpenAPI 3 **without validation errors**. Inspect the rendered collection GET: `petId` is a query parameter, integer and `required: false`. Check response statuses and schemas against Step 7. Correct the file and repeat until valid.

Record the result briefly in the Issue or later PR; no screenshot is needed. A valid specification proves its structure, **not** that PetClinic already implements it.

## Step 10 — Implement the smallest authorised API change

Only after Steps 7–9, change the accepted Visit route. The controller decision is:

```text
petId absent  → existing full-list route and status behaviour
petId present → existing pet-specific lookup through the accepted service boundary
```

An optional nullable parameter can represent omission; check Spring MVC binding and the accepted malformed-input contract. Preserve the collection route's `@PreAuthorize` rule, media type and serializer. Leave `getVisit(visitId)` and unrelated operations alone. If Week 7 introduced a focused Visit service, extend that boundary minimally; if not, use the actual accepted service. This checkpoint does not prescribe a new architecture or persistence mechanism.

Inspect the diff after each small edit. The contract drives implementation, rather than being rewritten afterwards to disguise a mismatch.

## Step 11 — Add focused regression checks and verify the build

Start from `VisitRestControllerTests` and its existing test double; if Week 7 changed the injected service, follow your accepted test arrangement. Keep the unfiltered success, unfiltered empty-list `404` and individual-visit checks. Add only cases needed to protect:

1. a valid filter returning visits whose `pet.id` matches the requested pet;
2. omission still returning the full collection;
3. agreed known-empty, unknown and malformed semantics, as applicable; and
4. `GET /api/visits/{visitId}` remaining an individual lookup.

Use a pet ID **created by the test fixture**. A mocked fixture does not prove that ID exists in the running HSQLDB data. Where the response rule needs a pet-existence distinction, test it explicitly.

Run focused tests, then the Week 4 full verification route:

```bash
./mvnw --batch-mode test -Dtest=VisitRestControllerTests
./mvnw --batch-mode clean verify
```

On Windows:

```powershell
.\mvnw.cmd --batch-mode test -Dtest=VisitRestControllerTests
.\mvnw.cmd --batch-mode clean verify
```

> **Expected result:** Both commands pass under JDK 11. If a test fails, inspect the mock, route, status and Issue; do not weaken an old assertion solely to make new code green. These tests protect selected behaviour, not every possible client interaction.

## Step 12 — Verify old and new requests against real data

Restart the changed application with the Step 3 Maven command. Repeat the **same unfiltered request** and compare status, JSON shape and collection meaning with Step 3:

```bash
curl.exe --include http://localhost:9966/petclinic/api/visits
```

Find a confirmed pet ID in that response or the active local pet data. The existing `GET /api/pets` route and active HSQLDB data can help distinguish a known pet with no visits from an unknown pet. Do not assume a slide, wiki or test-fixture ID exists in your evolved repository. Substitute a confirmed value:

```bash
curl.exe --include "http://localhost:9966/petclinic/api/visits?petId=YOUR_CONFIRMED_PET_ID"
```

Check **every** returned visit's `pet.id`, not merely status or count. Repeat the original unfiltered request and confirm the full collection remains available. Use an observed **visit ID** for the individual route:

```bash
curl --include http://localhost:9966/petclinic/api/visits/YOUR_CONFIRMED_VISIT_ID
```

Use a deliberately malformed filter value to check the agreed error behaviour:

```bash
curl --include "http://localhost:9966/petclinic/api/visits?petId=not-a-number"
```

In PowerShell use `curl.exe` for these requests. Compare the malformed response with your accepted Issue rather than assuming a universal status; also check its known-empty and unknown-pet cases. Note exact requests and responses. If results surprise you, inspect startup logs, `/petclinic/`, port `9966`, IDs, binding errors and security configuration before changing the contract. Do not disable accepted access control for a passing demo.

> **Expected result:** Filtered results belong to the selected pet; old collection and individual routes retain their observable behaviour. Compilation alone is not compatibility evidence.

## Step 13 — Check the established Week 5 runtime route

After `clean verify`, confirm the fresh executable JAR exists at the path used by your accepted [Week 5 Dockerfile](../week-05/README.md). The inherited build produces `target/spring-petclinic-rest-2.1.5.jar`; check that this is still the actual artefact and that your Dockerfile copies it. Stop the local Maven application before using port 9966 again. From the repository root, reuse the accepted pre-built-JAR Dockerfile:

```bash
docker build --tag ct417-petclinic:week-08 .
docker image inspect ct417-petclinic:week-08
docker run --detach --rm \
  --name ct417-petclinic-week08 \
  --publish 127.0.0.1:9966:9966 \
  ct417-petclinic:week-08
docker logs ct417-petclinic-week08
```

On PowerShell, enter `docker run` on one line if convenient. Wait for completed startup, then repeat the unfiltered, confirmed filtered and agreed error-case requests from Step 12 (`curl.exe` in PowerShell). Check status and JSON, not just `docker ps`. Finish with:

```bash
docker stop ct417-petclinic-week08
```

> **Watch out:** If the Docker build cannot find the JAR, compare the accepted `Dockerfile` and `.dockerignore` with the freshly produced artefact; do not silently rebuild PetClinic inside the image. If port 9966 is occupied, stop the earlier local instance. If your accepted repo lacks the Week 5 runtime definition, resolve that prerequisite through the earlier checkpoint workflow; do not invent a new deployment design under CR-02.

## Step 14 — Compare contract, generated view and observed behaviour

During the changed local or container run in Steps 12–13, inspect `swagger-ui.html` and `v2/api-docs` again. If you have already stopped both instances, restart one briefly for this check. Confirm the generated collection GET shows `petId` as an **optional integer query parameter** and still shows `/{visitId}` separately. If needed, use only the minimal description correction supported by inherited Springfox; do not install OpenAPI 3 libraries in the application.

Compare **Issue → authored OpenAPI 3 → controller/tests → generated Swagger 2 → local/container requests**. Check method, route, parameter, status, content type, JSON meaning and old-client behaviour. Legacy generated Swagger 2 may express fewer details than authored OpenAPI 3; record a genuine tooling limit, but do not leave a misleading parameter definition. If implementation and agreed contract disagree, fix the mismatch and rerun affected checks. Stop any remaining local process when finished.

## Step 15 — Inspect the full diff

```bash
git status
git diff --check
git diff
```

The intended diff contains `docs/openapi/week-08-visits.yaml`, the smallest CR-02 route/service change in your accepted architecture, and focused tests. `git diff` does not show the content of an **untracked** new file, so open the contract separately before staging.

Check the old route, unfiltered empty `404`, individual route, access annotations and unrelated JSON fields. Remove accidental dependency, workflow, security, schema, Dockerfile, other-API, Week 7 architecture or Week 9 testing changes. Do not commit built artefacts or local logs.

## Step 16 — Commit and push focused work

```bash
git add docs/openapi/week-08-visits.yaml
git add -p
git diff --cached --check
git diff --cached
git commit -m "Add compatible visit filtering for CR-02"
git push -u origin week08-api-evolution
```

Substitute your branch name if different. Stage any intended new source/test file by exact path if `git add -p` omits it, then inspect `git diff --cached` again. The commit should describe one compatible API change.

## Step 17 — Open the linked PR and record compatibility evidence

Open one focused PR into `main` and link the **existing** CR-02 Issue. Include the agreed decision, OpenAPI file and validation result, JDK 11 Maven commands/results, and a compact matrix with `Request/case`, `Before or agreed contract`, `After observed` and `Evidence`. Cover:

- original unfiltered request before/after, including the empty-full-collection rule;
- filtered request with confirmed pet ID and returned `pet.id` values;
- agreed known-empty, unknown and malformed outcomes;
- unchanged `/{visitId}` lookup;
- generated documentation and container runtime observations.

Name the data IDs you actually used. Short statuses and response excerpts suffice; do not paste complete logs or create screenshots. Explain a genuine difference between legacy generated Swagger 2 and authored OpenAPI 3. Close with what changed internally, which client expectations stayed stable and any limit of the evidence. A green build is one evidence layer, not the whole compatibility argument.

## Step 18 — Review and resolve findings

For **pairs**, the other student reviews. For **individuals**, perform a separate bounded self-review and record it in the PR. Ask:

- Does the Issue authorise every new response decision?
- Was OpenAPI written and validated before controller changes?
- Is `petId` optional and `/{visitId}` untouched?
- Does no-filter behaviour, including inherited empty-list `404`, remain unchanged?
- Are filtered visits genuinely associated with the requested pet?
- Do agreed malformed, known-empty and unknown outcomes match the Issue?
- Are access control, JSON and unrelated routes preserved?
- Do tests, generated docs and real requests support the claims?
- Is the diff limited to CR-02 rather than Week 7 restructuring or Week 9 TDD?

Resolve findings on the same PR. Rerun focused/full verification and affected requests after corrections. Record the final review outcome before merge.

## Step 19 — Merge the accepted revision

Merge only after review is complete, findings resolved and checks green. Then:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** Clean `main` contains the reviewed OpenAPI contract and minimal CR-02 change. Old collection and individual routes remain compatible, filtering meets the accepted Issue and CI is green. If CI fails after merge, correct it through the normal focused branch/PR route before submission.

## Step 20 — Submit Checkpoint 07

Submit only after the reviewed CR-02 change is merged to `main` and the checks for that accepted revision are healthy.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **08**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 08
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 07**; the workflow week selector is **08**.

The expected tag is:

```text
checkpoint-week-08
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-08` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that the checks are healthy for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 08** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-08` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used the persistent assigned repository and clean, accepted previous-checkpoint `main` with JDK 11.
- [ ] I reopened the Week 3 CR-02 Issue; missing decisions were resolved or explicitly escalated.
- [ ] I recorded inherited unfiltered and `/{visitId}` behaviour before coding.
- [ ] I inspected the accepted Visit route and reused existing pet-specific repository capability.
- [ ] I inspected the verified local Swagger UI and generated Swagger 2 document.
- [ ] My `petId` design is additive/optional; unfiltered empty-list `404` is preserved.
- [ ] I authored and validated `docs/openapi/week-08-visits.yaml` **before** editing the controller.
- [ ] I made only the authorised CR-02 change and added focused regression checks.
- [ ] Focused tests and JDK 11 `clean verify` passed.
- [ ] A confirmed pet ID returns only its visits; the old request still returns the full list.
- [ ] Agreed error/empty cases and `/{visitId}` behave as documented.
- [ ] Authored contract, generated view, tests and checked runtime do not contradict one another.
- [ ] The linked PR contains concise before/after evidence and recorded peer/self-review.
- [ ] Findings are resolved; focused work is merged to clean, green `main`.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 08** on `main`.
- [ ] `checkpoint-week-08` identifies the submitted `main` revision recorded by Classroom50.
