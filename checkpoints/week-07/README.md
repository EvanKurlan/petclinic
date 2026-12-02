# CT417 Week 7 — Architecture Evolution

**Checkpoint 06**

> **Engineering question:** A new change arrives. Is the current structure helping or resisting us?

> **Week 7 goal:** Inspect PetClinic's real responsibilities and dependencies, use the accepted CR-01 clarification as change pressure, and defend one bounded internal architectural improvement while protecting inherited behaviour.

Continue in the **same persistent assigned PetClinic repository** used for the earlier checkpoints. You may work individually or in a pair. Pairs use one focused pull request with peer review; individuals perform the same bounded pull-request review in a separate self-review pass. Week 7 is the **restructure** stage of the module project. The separate FaceMash demonstration explores distributed services; this checkpoint does not ask you to reproduce it.

The practical route is:

```text
accepted main → existing CR-01 Issue → inspect source → before sketch
→ compare alternatives → decide and draft ADR → focused branch/change
→ verify behaviour → after sketch and ADR consequences
→ pull request/review → merge accepted main → submit Checkpoint 06
```

## What this checkpoint produces

Keep the evidence beside the change: one focused Week 7 GitHub Issue linked to your existing CR-01 Issue; a small before diagram and an alternatives table in the Issue or pull request; one focused branch with meaningful commits; one bounded internal change; build and affected-behaviour evidence; a small after diagram; one lightweight ADR at `docs/adr/ADR-001-week-07-architecture.md` (or your repository's established ADR numbering); a reviewed pull request; a green accepted `main`; and the Week 7 checkpoint submission.

The Issue, ADR, code, tests, pull request and CI history are sufficient. Do not create screenshots, slides, a formal architecture report, a large UML model, a separate reflection essay or a video.

An ADR is permitted where a report is not. It records the decision, the alternatives and the consequences at the moment of choosing, which the code and pull request do not preserve. Keep it lightweight.

## Week 7 scope boundary

Architecture here means **which responsibilities belong together, where their boundaries lie, and how source components depend on one another**. A clearer logical boundary can remain inside the **same Spring Boot application**. It does not imply an independently deployed service. More services are not automatically better architecture, and low coupling does not mean no dependencies.

Make **one** defensible, reviewable internal intervention. Keep PetClinic recognisably the same application. Do not rewrite the service layer, move every controller, split into microservices, create another Spring Boot application, or add service discovery, messaging, network calls between domain areas, distributed data stores, an API gateway, Kafka or Kubernetes. Do not modernise Java, Spring Boot, Maven, dependencies or repository technology, and do not implement CR-02 or CR-03.

Week 8 owns **API Engineering & Runtime Evolution**. Do not redesign or version the external REST API, replace endpoints, write OpenAPI specifications, adopt API-first development or move to serverless here. Week 9 owns **Automated Testing & TDD**: use existing tests and add only minimum regression coverage needed for this change. Keep security, quality-analysis and observability tooling in their own checkpoints. A structural refactoring should preserve externally visible behaviour unless an already accepted requirement explicitly requires otherwise.

## Step 0 — Start from accepted Week 6 `main`

At the root of your assigned repository:

```bash
git status
git switch main
git pull --ff-only
git status
git rev-parse HEAD
```

Confirm a clean working tree, the current accepted revision, and healthy checks for the previous checkpoint. Inspect the CI, container and security work your team actually merged; do not assume the canonical teaching template contains your team's Week 4–6 outputs. If previous work is unfinished, resolve it in its own workflow before beginning this branch. The inherited upstream SHA records provenance only; do not reset your evolved `main` to it.

> **Expected result:** you know which accepted revision is the before state and can distinguish a Week 7 regression from an earlier failure.

## Step 1 — Revisit your existing CR-01 Issue

Open the CR-01 Issue your team clarified in [Week 3](../week-03/README.md). Keep its original client request visible:

> Clinic staff need to know which veterinarian is responsible for each visit. A visit should be assignable to a veterinarian, and staff should be able to see that assignment when viewing visit information.

Use **your accepted clarification and open questions**, not a new lecturer-authored interpretation. Link that Issue from the Week 7 work item. This is architectural pressure: Visit responsibility and Veterinarian responsibility may need to coordinate. It is **not** an instruction to finish the entire CR-01 feature or invent its API contract this week.

## Step 2 — Create the Week 7 architecture Issue

Create one focused GitHub Issue, for example:

```text
Week 7 — Evaluate and improve an architectural boundary
```

Record the accepted CR-01 context, the architectural question it exposes, the source slice to inspect, the before diagram, observed responsibility/dependency pressure, at least two alternatives, the proposed direction, scope boundary and verification plan. Put working reasoning in this Issue; do not start another report. Pairs share one Issue and proposal.

## Step 3 — Read the current structure as source, not as a diagram to trust

Inspect `model/`, `repository/`, `service/` and `rest/` under `src/main/java/org/springframework/samples/petclinic/`. A useful **hypothesis** is:

```text
REST controller → ClinicService → ClinicServiceImpl → repositories → persistence
```

Confirm each arrow in your accepted revision. The inherited `ClinicService` comment says it is “Mostly used as a facade so all controllers have a single point of entry”. Its interface exposes Pet, Visit, Vet, Owner, PetType and Specialty operations. `ClinicServiceImpl` receives six corresponding repository dependencies in its constructor and also holds transaction and cache responsibilities. `VisitRestController`, `VetRestController`, `OwnerRestController` and `PetRestController` all depend on the broad interface. Those are observations, **not** a verdict that the service must be split.

A **responsibility** is the coherent reason a component exists. Ask what `ClinicService`, its implementation and each controller are responsible for, and whether a Visit change would require unrelated parts to change. A dependency is visible in source, for example in `VisitRestController`:

```java
@Autowired
private ClinicService clinicService;
```

The controller knows that interface. The implementation's constructor knows `VisitRepository`, `VetRepository` and four other repositories. **Coupling** is the extent to which components know about or rely on one another; this shared entry point may simplify controllers while also widening what they depend upon. **Cohesion** asks how closely a component's responsibilities belong together; a broad interface is a reason to investigate, not proof of low cohesion. Small classes are not automatically cohesive, and necessary dependencies are not defects.

An architectural **boundary** decides what belongs together and what communicates across an interface. A focused boundary could be another interface or component **inside this same application**; it need not become a microservice or separate deployment. The question is which future changes become safer and what extra wiring or migration cost a new boundary introduces.

> **Watch out:** A source dependency from `ClinicServiceImpl` to `VetRepository` does not mean every Visit request calls that repository. Distinguish the dependencies a class has from the calls made by one request.

## Step 4 — Trace the Visit/Vet slice under CR-01 pressure

Inspect at least these actual files in your accepted revision:

```text
rest/VisitRestController.java
rest/VetRestController.java
service/ClinicService.java
service/ClinicServiceImpl.java
repository/VisitRepository.java
repository/VetRepository.java
model/Visit.java
model/Vet.java
```

Follow relevant repository implementations and other code named by your own CR-01 analysis. The inherited `Visit` has a Pet relationship but no Vet relationship; confirm whether that remains true on your `main`. The Visit controller calls Visit operations on `ClinicService`; the Vet controller calls Vet operations on that same abstraction. `ClinicServiceImpl` routes those operations to the corresponding repositories. The repository package also contains alternate persistence implementations, so check which route your accepted configuration uses and what else a proposed interface change would affect.

Ask: What is `ClinicService` responsible for? What would a Visit-related change touch? Where should behaviour coordinating a Visit and a Veterinarian live? Why does `VisitRestController` know an interface that also exposes Owner, Pet, PetType, Specialty and Vet operations? What does the broad entry point make simpler, and what does it make harder? Do not decide by class count or fashionable terminology.

## Step 5 — Draw a bounded before sketch

Place a small Mermaid diagram in the Week 7 Issue or pull-request description **before editing code**. Show only the slice relevant to your decision. This form is illustrative; correct it against your source:

```mermaid
flowchart LR
    VC[VisitRestController] --> CS[ClinicService]
    VEC[VetRestController] --> CS
    CS --> CSI[ClinicServiceImpl]
    CSI --> VR[VisitRepository]
    CSI --> VER[VetRepository]
```

Label the meaning of each arrow. Add, remove or qualify nodes so the diagram matches your actual revision. A simple sketch and repository navigation are enough; no specialist architecture-analysis tool or complete UML model is required. Before editing, also record the current result of one relevant Visit/Vet test or request through your established local run route, including its status and meaningful response facts. Repeat the same check after the change; do not assume every request returns HTTP 200.

> **Expected result:** another engineer can follow the chosen source dependencies and understand where CR-01 would put pressure, without mistaking the drawing for a runtime call trace.

## Step 6 — Compare at least two credible alternatives

Record a compact comparison in the Issue. **Retaining the existing `ClinicService` boundary is a legitimate option.** Other possible categories are a narrower responsibility boundary, a focused internal service abstraction, moving behaviour to a more cohesive component, narrowing a controller's dependency surface, or retaining the shared entry point while isolating new behaviour elsewhere. These are categories to evaluate, not class names to copy or a prescribed answer.

| Option | Benefit | Cost | Effect on coupling | Effect on cohesion | Risk |
|---|---|---|---|---|---|
| Existing boundary | Fill from source evidence | Fill in | Which dependencies stay? | Which responsibilities stay together? | What future change remains awkward? |
| Credible alternative | Fill from source evidence | Fill in | Which dependency is removed, narrowed or introduced? | What belongs together now? | What migration or regression risk appears? |

For **each** option, state what becomes easier, what becomes harder, what new dependency appears and what existing dependency is removed or narrowed. “Cleaner”, “best practice”, “modern”, “SOLID” or “microservices” is not a sufficient reason without a concrete engineering consequence. A trade-off is not a scorecard: a new abstraction can reduce one dependency while creating another.

## Step 7 — Choose a provisional direction and create the branch

Record the proposed decision and why it best addresses the CR-01 pressure **before implementation**. The chosen work must be one small internal improvement. You may retain the broad `ClinicService` if your justified improvement lies elsewhere in the relevant slice; do not split it merely because its interface is broad. If investigation supports no safe improvement, revisit the options rather than manufacture a cosmetic refactoring.

Create the focused branch from accepted `main`:

```bash
git switch -c week07-architecture
git status
```

Use an established equivalent branch convention if your repository already has one. Keep unrelated feature and later-week work off this branch.

## Step 8 — Draft the ADR before changing code

Create `docs/adr/ADR-001-week-07-architecture.md`, or use your repository's existing ADR numbering convention. An **architecture decision record (ADR)** is the durable account of a choice and its trade-offs. Draft its context, alternatives and proposed decision now; update its consequences after verification. It is not a justification written after the code is finished.

```markdown
# ADR — <decision>

## Context
What change pressure exposed the architectural question? Link CR-01 and the Week 7 Issue.

## Decision
What one bounded internal change is proposed, and why?

## Alternatives considered
Which other credible options, including retaining the current boundary, were compared?

## Consequences
What becomes easier? What becomes harder?
What coupling or complexity is introduced? What dependency is removed or narrowed?
```

Keep this short. The Issue holds the working diagram and comparison; the ADR records the decision that should remain understandable after the pull request closes.

## Step 9 — Make one bounded architectural intervention

Change only the source needed to test the chosen boundary decision. Keep the diff small enough to review in one pull request. Preserve existing externally visible REST paths, request/response behaviour and inherited application capabilities unless an already accepted requirement explicitly demands a change. CR-01 motivates the decision; it is not a licence to invent assignment rules or finish the feature in this checkpoint.

Do not rewrite all services or controllers, add a new framework, replace repository technology or introduce distributed deployment. If a proposed refactoring shifts complexity into a worse place, adjust or abandon that proposal on this branch and choose a defensible bounded improvement. “Refactoring” does not itself justify changed behaviour.

## Step 10 — Verify structure **and** behaviour

With JDK 11 selected, run the established Maven Wrapper verification from the repository root. On macOS/Linux:

```bash
./mvnw --batch-mode clean verify
```

On Windows PowerShell:

```powershell
.\mvnw.cmd --batch-mode clean verify
```

Inspect the actual test summary and `BUILD SUCCESS`, not only the exit code. Review the existing `VisitRestControllerTests`, `VetRestControllerTests` and relevant `AbstractClinicServiceTests` methods for the paths you changed. They cover Visit/Vet controller responses and service behaviour; use them where they protect your refactoring. Add only the smallest regression test needed if an affected behaviour is not covered. Do not turn this into a new test-suite or TDD exercise.

Compare at least one affected Visit/Vet behaviour with the **same request, data, profile and security setting** before and after the change, using your established local run route. The controllers expose `/api/visits` and `/api/vets` beneath the configured `/petclinic/` context; inspect their methods and select the request that actually exercises your changed slice. Record the before/after status and meaningful response facts in the pull request. A green Maven result supports behavioural correctness, but does not prove that the new responsibility boundary is worthwhile.

> **Watch out:** A structural improvement and preserved behaviour are separate claims. Give evidence for both; do not treat “tests green” as an architecture judgement.

## Step 11 — Draw the after sketch and finish the ADR

Create an after Mermaid diagram in the Issue or pull request with **the same scope** as your before diagram. Compare the two: Which dependency changed? Which responsibility is clearer? Did coupling decrease, move or change form? Did cohesion improve? What extra wiring, duplication or migration cost appeared? Was the change worth it?

Complete the ADR's consequences with the result you actually observed. It is acceptable to conclude that the improvement is marginal or that the original boundary was preferable. If so, revise the proposal and its ADR honestly before merge; do not keep a worse refactoring merely to produce a larger diff.

## Step 12 — Use AI as an inspection and review aid

AI can help explain the dependency structure, locate callers of `ClinicService` methods, map Visit-related dependencies, suggest alternatives, challenge an ADR, sketch **confirmed** source edges, plan a small refactor or review a diff for scope expansion. Ask bounded questions such as “Which controllers call these Visit methods, and where are they implemented?” or “What dependency did this diff remove, and what new one did it introduce?” Check every answer in the repository.

**AI may propose an architecture. You or your pair must inspect the code, choose the boundary, verify the change and defend the trade-off.** An AI-generated refactoring is not an architectural justification.

## Step 13 — Commit and open the focused pull request

Inspect the diff before staging. Stage the ADR, the chosen internal change and only any small regression test needed for it:

```bash
git status
git diff
git add -p
git add docs/adr/ADR-001-week-07-architecture.md
git status
git diff --staged
git commit -m "Clarify a PetClinic architecture boundary"
git push -u origin week07-architecture
```

Use `git add -p` to select only relevant changes in tracked files. If your intervention creates new untracked source or test files, stage only their actual paths with `git add`; if you followed a pre-existing ADR numbering convention, stage that ADR path instead. Open one pull request into `main` linked to the Week 7 Issue and existing CR-01 Issue. In the PR, link the before/after diagrams, alternatives, ADR, tests, before/after behaviour and relevant CI run. Do not paste a formal report into the PR.

## Step 14 — Review and merge the accepted change

- **Pairs:** the student who did not author the change reviews the architecture diff and ADR before merge.
- **Individuals:** perform the same bounded pull-request checklist in a separate self-review pass and record the result in the PR.

Ask: Does the code match the ADR? Is one responsibility actually clearer? Did a dependency narrow, or did coupling just move elsewhere? Is anything moved only to make the diff appear architectural? Did external behaviour change unintentionally? Is the scope still one decision? Would retaining the original structure have been simpler? Are Week 8 API work and Week 9 test overhaul absent?

Resolve findings on the same proposal and inspect the final Week 4 CI and any Week 6 checks your repository has established. Merge only the reviewed, green revision. Then:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** clean accepted `main`, the small architectural change and ADR present, existing public behaviour protected, and no distributed-deployment or unrelated work added.

## Step 15 — Submit Checkpoint 06

Submit only after the reviewed architectural change is merged to `main` and the checks for that accepted revision are healthy.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **07**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 07
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 06**; the workflow week selector is **07**.

The expected tag is:

```text
checkpoint-week-07
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-07` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that the checks are healthy for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 07** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-07` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used the persistent assigned PetClinic repository and started from clean, accepted Week 6 `main`.
- [ ] I revisited my team's existing CR-01 Issue and kept its accepted clarification as the change pressure.
- [ ] One focused Week 7 Issue records the before sketch, architectural pressure, two credible alternatives, proposed decision, scope and verification plan.
- [ ] I inspected the actual Visit/Vet/controller/service/repository/model slice and distinguished source dependencies from runtime calls.
- [ ] I assessed responsibilities, coupling, cohesion and internal boundaries without assuming that more services or a microservice split is better.
- [ ] I drafted the ADR before implementation and completed its consequences after comparing before and after.
- [ ] One bounded internal architectural improvement, and only necessary regression coverage, is on the focused branch.
- [ ] JDK 11 Maven Wrapper `clean verify` passed; affected Visit/Vet behaviour was compared before and after; accepted CI remains healthy.
- [ ] The after sketch uses the same scope as the before sketch and explains changed dependencies, responsibility, complexity and trade-offs.
- [ ] The ADR, Issue, PR and code agree; peer review or a separate bounded self-review is recorded and findings are resolved.
- [ ] No unintended REST API change, CR-02/CR-03 work, distributed deployment, broad rewrite or later-week work entered `main`.
- [ ] The reviewed change is merged to clean `main` with healthy checks.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 07** on `main`.
- [ ] `checkpoint-week-07` identifies the submitted `main` revision recorded by Classroom50.
