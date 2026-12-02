# CT417 Week 10 — Software Quality & Technical Debt

**Checkpoint 09**

> **Engineering question:** How do we measure maintainability and decide what should be improved?

> **Week 10 goal:** Use the quality evidence already available in your accepted PetClinic repository to identify, justify and make **one bounded maintainability improvement**, then show that observable behaviour is unchanged and compare the evidence before and after.

Continue in the same persistent assigned repository, individually or in a pair. Begin from your accepted [Week 9 checkpoint](../week-09/README.md), which added the agreed CR-03 visit lifecycle and tests to the earlier [Week 8 CR-02 API work](../week-08/README.md). Your Week 7 architecture decision and earlier delivery work remain part of that repository. Do not replace it with the untouched teaching template.

The Week 10 technical wiki sets this sequence:

```text
accepted Week 9 main
    → measure → inspect changed code → prioritise
    → refactor one concern → verify behaviour → compare like with like
    → review → merge → submit Checkpoint 09
```

## What this checkpoint produces

Keep the work and its evidence in normal engineering artefacts:

1. one focused Week 10 GitHub Issue containing the baseline observations, a shortlist of **two or three** concerns, the chosen improvement and its expected benefit;
2. a `week10-quality-improvement` branch with one proportionate, behaviour-preserving refactor and focused commits;
3. concise before/after quality and test evidence in the Issue or linked pull request;
4. a separate technical-debt Issue **only if** a deferred concern has a specific future cost and reason to revisit it;
5. peer review (pairs) or a recorded separate bounded self-review (individuals), resolved findings and a green accepted merge to `main`; and
6. Checkpoint 09 submission identified by `checkpoint-week-10`.

The JaCoCo HTML report is generated locally under `target/` and is not a deliverable. Record the relevant observations in the Issue or PR; do not add screenshots, a quality diary, scanner dumps, a separate report or extra Markdown evidence files.

## Scope boundary

This is a maintainability decision about code changed in Weeks 7–9 and its direct neighbours. It is **not** a second CR-03 implementation, a new feature, a repeat of Week 6 security work or a Week 11 observability task. Keep the accepted CR-02 API contract, CR-03 lifecycle, other external behaviour, persistence semantics and runtime route unchanged. Do not upgrade Spring Boot, JUnit, Java or JaCoCo, add a quality gate or new CI workflow, introduce a mandatory pattern, or clean the whole repository.

Coverage and static-analysis results help locate questions. They do not prove correctness or automatically justify a refactor. This checkpoint sets **no coverage percentage, smell count or quality-score target**.

## Step 0 — Confirm the assigned repository and accepted Week 9 `main`

At the root of your **assigned** PetClinic repository:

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

On Windows PowerShell, use `.\mvnw.cmd --version` and `.\mvnw.cmd --batch-mode clean verify`. Confirm JDK **11** is used by both Java and the Maven Wrapper. `main` should be clean, current and contain your reviewed Week 9 changes: accepted CR-03 behaviour, its relevant JUnit 4 tests, and the earlier CR-02 filtering/contract work. Confirm the existing CI checks for that revision are green.

> **Expected result:** `BUILD SUCCESS` and an unchanged accepted baseline. This `clean verify` run also produces the **before** JaCoCo report used in Step 3; do not change code between the run and recording the baseline. If the build fails, investigate the prior state before treating any coverage result as evidence. If the tree is dirty or `git pull --ff-only` stops, inspect the cause rather than discarding work. Do not reset to upstream PetClinic.

## Step 1 — Open the focused Week 10 Issue

Create one Issue with the goal: **use available quality evidence to identify, justify and perform one bounded maintainability improvement without changing observable behaviour**. Record the accepted Week 9 commit or PR you started from, the intended inspection area and the boundary against features and broad cleanup. Add the measurements and shortlist in later steps; do not decide the refactor before looking at the evidence.

This is a new Week 10 quality work item, **not** a duplicate CR-02 or CR-03 requirements Issue.

## Step 2 — Create a focused branch

```bash
git switch -c week10-quality-improvement
git status
```

Use an agreed equivalent focused name if your team has one, and substitute it in later commands. Make no source edits until the baseline observations are recorded.

## Step 3 — Generate and locate the baseline JaCoCo evidence

The inherited `pom.xml` already declares `org.jacoco:jacoco-maven-plugin` version `0.8.2`. `prepare-agent` attaches coverage collection to tests; the `report` goal is bound to `prepare-package`. The `clean verify` command in Step 0 reaches that phase and should produce:

```text
target/site/jacoco/index.html
target/site/jacoco/jacoco.xml
target/site/jacoco/jacoco.csv
```

Check that `target/site/jacoco/index.html` exists and has a current timestamp. If it is missing or stale, run `./mvnw --batch-mode clean verify` on macOS/Linux or `.\mvnw.cmd --batch-mode clean verify` on PowerShell **before editing**, then inspect the Maven output for JaCoCo's report goal and test failures. Running `mvnw test` alone does not reach the configured report phase. Do not add another coverage plugin or upgrade the inherited one.

> **Watch out:** `target/` is ignored build output, and later `clean verify` will replace this report. Record the small set of baseline values and observations you need in the Week 10 Issue now; do not commit the generated report or try to compare it from memory later. Your team's Week 9 changes may alter test counts and coverage, so do not compare its totals with the frozen template.

## Step 4 — Read the report at the relevant level

Open the local report:

On macOS use `open target/site/jacoco/index.html`; on Linux use `xdg-open target/site/jacoco/index.html`; on Windows PowerShell use `Start-Process .\target\site\jacoco\index.html`.

Drill from package to class and, where helpful, the highlighted source lines. Record the exact package/class/method and the observed covered or missed instructions, lines and branches relevant to your candidate code. **Instruction coverage** counts executed bytecode instructions; **line coverage** concerns source lines; **branch coverage** shows whether alternatives such as both outcomes of a decision were exercised. JaCoCo also reports complexity counters. A missed branch is a prompt to inspect its importance, not a command to write a test solely to raise a number.

> **Expected result:** you can explain one specific gap or executed area in code you may maintain. A high percentage cannot establish that assertions are strong or that the team's requirements are complete.

## Step 5 — Focus on Weeks 7–9 changes and direct neighbours

Use your accepted GitHub PRs, commits and code to identify the actual changed slice. Depending on your team's work, inspect relevant parts of:

```text
src/main/java/org/springframework/samples/petclinic/model/Visit.java
src/main/java/org/springframework/samples/petclinic/rest/VisitRestController.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitSerializer.java
src/main/java/org/springframework/samples/petclinic/rest/JacksonCustomVisitDeserializer.java
src/main/java/org/springframework/samples/petclinic/service/
src/test/java/org/springframework/samples/petclinic/
docs/openapi/week-08-visits.yaml
```

The service classes, tests and API contract present in **your** accepted repository are the authority; the untouched teaching template does not contain every later checkpoint change. Include Week 7 architecture work, CR-02 filtering, CR-03 lifecycle/status, supporting tests and only the smallest directly adjacent code needed to understand them. Do not expand the investigation into a repository-wide cleanup.

## Step 6 — Inspect several quality signals together

Use the JaCoCo report, source and tests, relevant change/review history and your own code reading. Look for an important untested decision, unnecessary branching, genuinely duplicated logic, repeated conditionals, misleading names, responsibility spread or code difficult to isolate. Ask **which likely future change becomes harder or riskier** because of the concern.

Static evidence comes from reading or analysing code without executing it; dynamic evidence includes test results and coverage from running it. Neither replaces the other. A code smell is a reason to inspect, not proof of a defect. Technical debt is a specific compromise that carries future change cost, not every unpleasant line.

If AI helps find candidates, open every cited location yourself and check the claimed future cost. Do not choose work solely to increase a dashboard score.

## Step 7 — Use SonarQube only if an approved local route is already ready

The **core** route is JaCoCo plus source, tests and review; it is sufficient for this checkpoint. If an instructor-prepared local SonarQube Community Build route is already available and works with your environment, you may use its maintainability, duplication, complexity and debt-estimate signals. Record which route and configuration produced the baseline, and use the **same** route after the refactor.

If setup requires substantial troubleshooting, a new account, cloud service, JDK migration or pipeline change, skip it. Do not create SonarCloud or paid accounts, publish the repository, add a scanner to CI, or turn tool setup into the practical. A default quality-gate result is not an authorised course threshold.

## Step 8 — Shortlist two or three concerns

Add a compact table to the Week 10 Issue. Use exact code locations and observed evidence rather than a scanner dump:

| Exact code | Signal | Likely future cost | Scope/risk | Decision |
|---|---|---|---|---|
| File, type, method | Report, test or source observation | Change made harder | Size and behaviour risk | Fix now / record as debt / accept / ignore |

Distinguish a defect (wrong behaviour now) from a maintainability concern. Classify each candidate as **fix now**, **record as debt**, **accept** or **ignore as non-actionable**. State why a metric or smell matters here; its presence alone is not a decision.

## Step 9 — Select one bounded improvement

Choose **one** candidate with a plausible future maintenance benefit, limited scope and a reliable way to show that existing behaviour survives. Different teams may choose different refactors. A candidate could involve naming, responsibility placement, genuine duplication or an unnecessary branch **only where your evidence supports it**. Do not pick an item merely because a coverage or SonarQube number is likely to rise.

If none of the first candidates is justified, inspect another concern in the same changed-code slice and explain the decision in the Issue. Do not manufacture an arbitrary edit to satisfy a metric.

## Step 10 — State the expected benefit and safety check before editing

In the Issue, name the exact structure to change and the future task it should make easier, safer or more contained. Explain the present cost and expected improvement in concrete terms. “Cleaner” or “best practice” alone is insufficient.

Identify the existing tests that protect the affected behaviour, including CR-02 or CR-03 where relevant. If an important existing behaviour lacks a check and the refactor would otherwise be unsafe, add only the smallest regression test needed **before** changing its structure. This protects an accepted behaviour; it does not introduce a new requirement or repeat the Week 9 TDD exercise. If the test exposes a pre-existing behavioural defect, keep that separate from this behaviour-preserving refactor and resolve its scope before proceeding.

## Step 11 — Make one small behaviour-preserving refactor

Change the internal structure needed to address the selected concern. Keep the operation, inputs, outputs, HTTP status and JSON meaning, persistence result and access-control behaviour as accepted. Do not alter the CR-03 transition rules or CR-02 filtered/unfiltered contract. Avoid a service-layer rewrite, design-pattern exercise, framework upgrade or new feature.

Keep edits small enough to review in one PR. If the change grows beyond the selected concern, stop and narrow it rather than relabelling a rewrite as refactoring.

## Step 12 — Run the smallest relevant tests

Choose the **actual** test class or classes in your repository that protect the edited code. Run them through the existing Maven Wrapper or IDE. For example, after replacing the placeholder with a real class name:

```bash
./mvnw --batch-mode -Dtest=ACTUAL_TEST_CLASS test
```

On Windows PowerShell use `.\mvnw.cmd --batch-mode -Dtest=ACTUAL_TEST_CLASS test`.

`ACTUAL_TEST_CLASS` is not a class supplied by this guide. If the focused test fails, determine whether the refactor changed behaviour, the test arrangement is stale, or the problem predates the edit. Do not weaken an accepted assertion merely to regain Green.

## Step 13 — Run full regression verification

```bash
./mvnw --batch-mode clean verify
```

On Windows PowerShell use `.\mvnw.cmd --batch-mode clean verify`.

Confirm `BUILD SUCCESS`, relevant test results and the accepted Week 8/9 behaviour, including CR-02 filtering and CR-03 lifecycle/status, remain Green. The earlier API contract and existing visit routes remain the compatibility boundary. If an affected external outcome is not adequately protected by automated tests, perform the smallest relevant request check already established in Weeks 8–9 and record its result in the PR; do not redesign the API or repeat their whole practical.

## Step 14 — Regenerate the **same** quality evidence

The full `clean verify` run has regenerated `target/site/jacoco/index.html`. Open the same package/class/method views you recorded before editing. If you used an optional local static-analysis route at baseline, rerun that **same** route and configuration now. Do not compare unlike tools, changed scopes or an old cached report.

Record the after values and observations in the Week 10 Issue or PR. A metric may stay the same or even move unfavourably while the refactor still improves a well-explained maintenance concern; explain the result rather than hiding it.

## Step 15 — Compare the result honestly

Use a concise before/after table in the Issue or PR:

| Question | Before | After / evidence |
|---|---|---|
| Exact internal structure | Where was the concern? | What changed? |
| Future maintenance cost | What change was awkward or scattered? | Is that change now easier to understand, make, test or contain? |
| Quality signal | Relevant JaCoCo/static observation | Same measurement and its limits |
| Behaviour | Accepted tests and API outcomes | Focused/full tests and any bounded request check |

State which dependencies or responsibilities changed, which observable outcomes did **not** change, and whether the improvement was worth its added complexity. An unchanged coverage number does not invalidate a justified refactor; a higher number does not prove one.

## Step 16 — Record only meaningful deferred debt

For a shortlisted concern you deliberately defer, create a concise GitHub debt Issue **only if** you can name its exact location, likely future cost, reason for deferral and trigger for reconsideration. Link it from the Week 10 Issue or PR. Do not create an Issue for every JaCoCo gap or code smell. “Accept” and “ignore as non-actionable” may be honest outcomes without another work item.

## Step 17 — Inspect the bounded diff

```bash
git status
git diff --check
git diff
```

Confirm the diff matches the chosen internal improvement and any minimum protective test. Remove unrelated cleanup. Generated `target/` reports should remain out of the commit. Check any new untracked test file directly; `git diff` does not show its content until it is staged.

## Step 18 — Commit, push and open the linked PR

When the focused and full checks are Green:

```bash
git add -A
git diff --staged --check
git diff --staged
git commit -m "Refactor one bounded maintainability concern"
git push -u origin week10-quality-improvement
```

Use your branch name if different. Review the staged paths before committing so ignored reports or unrelated files do not slip in. Open one PR linked to the Week 10 Issue. Include the shortlist decision, exact code and future cost, intended benefit, baseline/after evidence, focused and full test results, behaviour-preservation check, and any justified deferred-debt link. Keep this concise; the PR and Issue are the evidence, not a separate report.

## Step 19 — Review, resolve findings and merge

For **pairs**, the other student reviews the refactor and evidence. For **individuals**, perform the same bounded review as a separate pass and record it in the PR. Ask:

- Is the selected concern real and relevant to code changed in Weeks 7–9?
- Is the claimed future maintenance cost and expected benefit concrete?
- Did only one proportionate concern change, without hidden feature or contract work?
- Are the baseline and after measurements from the same scope and tool route?
- Are coverage, complexity or smell numbers interpreted rather than chased?
- Do focused tests, full verification and relevant API checks support unchanged behaviour?
- Are any deferred-debt Issues specific and worth keeping?

Resolve findings on the same PR and rerun affected focused tests plus `clean verify`. Merge only when review is complete and the existing CI for the final revision is Green. Then:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** clean `main` contains the accepted Week 9 behaviour and one reviewed internal improvement; the Issue/PR retain the baseline, shortlist, before/after comparison and review evidence. If CI fails after merge, correct it through the normal focused branch/PR/review route before submission. This Green state is the Week 11 starting point.

## Step 20 — Submit Checkpoint 09

Submit only after the reviewed change is merged to `main` and CI is Green.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **10**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 10
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 09**; the workflow week selector is **10**, not `09`.

The expected tag is:

```text
checkpoint-week-10
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-10` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that CI is Green for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 10** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-10` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used the same assigned PetClinic repository and began from clean, accepted Week 9 `main` with green CI.
- [ ] I preserved the accepted Week 8 CR-02 contract and Week 9 CR-03 lifecycle behaviour.
- [ ] I created one focused Week 10 Issue and branch.
- [ ] JDK 11 `clean verify` passed before editing and produced the baseline JaCoCo report.
- [ ] I recorded relevant instruction/line, branch and complexity observations for exact changed code rather than relying on a global percentage.
- [ ] I inspected Weeks 7–9 changed code and direct neighbours using coverage, source, tests and review history.
- [ ] I used SonarQube only if a ready local route existed, and kept the same route for comparison.
- [ ] I shortlisted two or three concerns with future cost, scope/risk and an explicit decision for each.
- [ ] I chose one bounded improvement and stated its expected benefit before editing.
- [ ] I confirmed existing tests protected the behaviour or added only the minimum missing regression check.
- [ ] I made one internal refactor without changing public behaviour or introducing a feature.
- [ ] Focused tests and the full Maven verification remained Green after the change.
- [ ] I regenerated the same report and recorded an honest before/after comparison.
- [ ] I created a deferred-debt Issue only for a specific meaningful future cost, if any.
- [ ] The diff, linked PR and review evidence are focused; pair peer review or individual bounded self-review is recorded and findings are resolved.
- [ ] The final revision is merged into clean `main` and the existing CI is Green.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 10** on `main`.
- [ ] `checkpoint-week-10` identifies the submitted `main` revision recorded by Classroom50.
