# CT417 Week 6 — DevSecOps & Software Security

**Checkpoint 05**

> **Engineering question:** We can build and deploy PetClinic. What weaknesses might we be shipping?

> **Week 6 goal:** Apply a bounded, evidence-based security review to the accepted PetClinic system using source and component analysis, make owned security decisions, and verify any justified remediation without breaking inherited behaviour.

Continue in the **same persistent assigned PetClinic repository** used for the previous checkpoints. You may work individually or in a pair. Pairs use one focused branch and pull request with peer review; individuals perform the same bounded pull-request review as a separate self-review pass before merge.

In the class practical you used **SonarQube and Dependabot**. In this checkpoint you will use **Semgrep and Trivy**. The tools have changed; the engineering questions have not. Transfer the SAST/SCA reasoning rather than reproducing a particular tool workflow.

```text
Finding → Verify → Exposure / reachability → Consequence + change risk
        → Decide → Act → Retest
```

**Scanner output ≠ confirmed vulnerability.** A successful scan does not prove that PetClinic is secure. This checkpoint is not a contest to remove every finding, reach zero alerts, or make a dashboard green. Scanner severity informs a decision; it does not make one.

## What this checkpoint produces

Keep the work and its evidence in the repository: one linked Week 6 GitHub Issue; a focused `week06-security-review` branch and meaningful commits; `.github/workflows/security.yml` with separate Semgrep and Trivy jobs; a compact `docs/week-06-security-review.md`; a pull request with the initial Actions runs, decisions and any relevant retest; peer review or bounded self-review; the reviewed merge to `main`; and the Checkpoint 05 submission. Make only a **small justified remediation**, if the evidence warrants one.

Use normal GitHub Actions logs, the review document and pull-request discussion. Do not commit scanner dumps, full Actions logs, JSON/SARIF output or screenshot collections. No separate Canvas evidence upload is required.

Unlike earlier checkpoints, Week 6 does produce one durable document. Weeks 3 to 5 reject a separate report because it only restates evidence the repository already holds. A security review is different: it records triage, false-positive reasoning and the risk in **this** deployment, which pull-request discussion does not preserve. Keep it compact, and keep everything else repository-native.

## Week 6 scope boundary

Review the inherited security configuration, Java source, packaged components and container image. Distinguish a finding from a confirmed weakness and an owned risk decision. Investigate exposure and reachability before fixing, mitigating, accepting or deferring anything.

Do not add running-service attack testing, API-documentation work, architecture restructuring, API redesign/versioning, a TDD overhaul, general code-smell or maintainability work, observability, Kubernetes, cloud-security architecture, SBOM tooling, signing, broad Spring Boot modernisation, mass dependency upgrades or unrelated features. Do not change PetClinic merely to produce a scanner result. The historical upstream SHA is provenance, **not** a revision to reset your current repository to.

## Step 0 — Confirm accepted Week 5 `main`

At the root of your assigned repository, start with:

```bash
git status
git switch main
git pull --ff-only
git status
```

Confirm the working tree is clean and record the current revision with `git rev-parse HEAD`. The accepted Week 4 `.github/workflows/ci.yml` must remain present and green, and the Week 5 `Dockerfile` and `.dockerignore` must be present. The inherited provenance is Spring PetClinic REST `v2.1.5` at `2cd2f9c7a3eee55d7c6d09fa100e02341ae27070`, with Spring Boot `2.1.5.RELEASE`; your current `main` has evolved through previous checkpoints. Do **not** reset it to that upstream commit.

Confirm the Week 5 build and runtime still work. Use JDK 11 and the repository Maven Wrapper; on macOS/Linux:

```bash
java -version
./mvnw --batch-mode clean verify
test -f target/spring-petclinic-rest-2.1.5.jar
docker build --tag ct417-petclinic:week-05 .
docker run --detach --name ct417-petclinic-week06-baseline --publish 9966:9966 ct417-petclinic:week-05
docker logs ct417-petclinic-week06-baseline
curl --include http://localhost:9966/petclinic/api/owners
docker stop ct417-petclinic-week06-baseline
docker rm ct417-petclinic-week06-baseline
```

On Windows PowerShell, run `.\mvnw.cmd --batch-mode clean verify`, use `Test-Path .\target\spring-petclinic-rest-2.1.5.jar`, and use `curl.exe --include http://localhost:9966/petclinic/api/owners`. Docker commands may be entered on one line. Wait for completed startup before judging the request. Expect successful Maven tests, an image build, PetClinic listening on `9966` at `/petclinic/`, and HTTP 200 with a JSON owners collection. If this baseline fails, investigate it before adding Week 6 analysis. This is a bounded behaviour check, not a new security scan.

## Step 1 — Create one focused Week 6 Issue

Use the GitHub Issues/Projects process already established in your repository. A suitable title is:

```text
Week 6 — Perform bounded PetClinic security review
```

Record the review scope, inherited security-configuration inspection, Semgrep source analysis, Trivy image/component analysis, selection and investigation of findings, owned decisions, any justified remediation and retest, and explicit exclusions. Link this Issue from the Week 6 pull request. Do not add another tracker.

## Step 2 — Create the Week 6 branch

```bash
git switch -c week06-security-review
git status
```

Keep the branch focused on the security workflow, durable review record and only any small defensible correction. Pairs share this proposal; individuals use the same proposal for a separate self-review pass.

## Step 3 — Inspect inherited security configuration before scanning

Read the current versions of:

```text
src/main/resources/application.properties
src/main/java/org/springframework/samples/petclinic/security/DisableSecurityConfig.java
src/main/java/org/springframework/samples/petclinic/security/BasicAuthenticationConfig.java
```

Find the current `petclinic.security.enable` value and compare the `@ConditionalOnProperty` condition on each class. Locate `permitAll()`, `authenticated()`, `httpBasic()`, `csrf().disable()` and `@EnableGlobalMethodSecurity(prePostEnabled = true)` in the actual files. Check **your accepted revision** rather than assuming the inherited configuration is unchanged.

Determine which configuration is active by default, which property selects it, and whether method/role annotations are enabled in that active configuration. Explain what that means for the local CT417 deployment and how the judgement would change for a publicly deployed service. Record at least **one human/contextual observation** grounded in these files. Do not equate “disabled security” with a confirmed vulnerability without a deployment and exposure argument.

## Step 4 — Add the separate GitHub Actions security workflow

Create `.github/workflows/security.yml`. Keep the Week 4 `.github/workflows/ci.yml` intact. Use the same CT417 first-party action majors: `actions/checkout@v7` and `actions/setup-java@v6`. Use **two jobs** on a standard GitHub-hosted Ubuntu runner: `sast` and `image-security`. Run the workflow for pull requests and pushes to `main`:

```yaml
name: Security Review

on:
  pull_request:
  push:
    branches: [main]

permissions:
  contents: read

jobs:
  sast:
    runs-on: ubuntu-latest
    steps:
      - name: Check out the repository
        uses: actions/checkout@v7

      - name: Scan Java source with Semgrep
        run: |
          docker run --rm \
            --volume "$GITHUB_WORKSPACE:/src:ro" \
            semgrep/semgrep:1.176.0 \
            semgrep scan --config p/java --metrics=off /src/src/main/java

  image-security:
    runs-on: ubuntu-latest
    steps:
      - name: Check out the repository
        uses: actions/checkout@v7

      - name: Set up Java 11
        uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '11'

      - name: Verify the application JAR
        run: |
          ./mvnw --batch-mode clean verify
          test -f target/spring-petclinic-rest-2.1.5.jar

      - name: Build the Week 6 candidate image
        run: docker build --tag ct417-petclinic:week-06 .

      - name: Scan the built image with Trivy
        run: |
          docker run --rm \
            --volume /var/run/docker.sock:/var/run/docker.sock \
            aquasec/trivy:0.74.0 \
            image --scanners vuln --severity HIGH,CRITICAL --format table \
            ct417-petclinic:week-06
```

The Semgrep container is pinned, uses the Java Community rules `p/java`, disables metrics, and mounts the checked-out source read-only. The Trivy container is pinned and scans **the image built in this job**. On the GitHub-hosted Ubuntu runner, its Docker-socket mount lets Trivy inspect that locally built image. This is not a registry publication step. Neither command needs a Semgrep account, `SEMGREP_APP_TOKEN`, another secret, an uploaded scan format, or a GitHub security feature. Do not add `continue-on-error` or a shell suffix that hides execution failures.

## Step 5 — Explain the workflow before relying on it

Read the YAML you created and be able to explain:

- Semgrep sees `src/main/java` because that source is checked out and mounted read-only. It does not inspect the running service.
- Trivy sees the verified JAR **inside** the Week 5-style image. A fresh GitHub-hosted runner does not contain your laptop's local image, so the job must run JDK 11 `clean verify` and `docker build` again.
- The two jobs inspect different evidence: source patterns versus image OS and packaged components. Trivy's build is necessary to obtain its input; it does not replace or rewrite Week 4 CI.
- Both jobs write findings to ordinary Actions logs. Findings, including HIGH/CRITICAL Trivy results, do **not** automatically reject a proposal. Tool execution errors still fail the job normally.
- `contents: read` is enough because the workflow only reads this repository. It requires no scanner login/token and no GitHub Security dashboard or paid code-scanning feature.

The engineering chain is source → checked build → image; Semgrep inspects source, Trivy inspects the image, and **students judge** the resulting evidence. Zero Semgrep findings does not mean zero weaknesses.

## Step 6 — Commit, push and open the first pull request

Inspect and commit the workflow without changing the Week 4 CI file:

```bash
git status
git diff
git add .github/workflows/security.yml
git diff --staged
git commit -m "Add Week 6 security review workflow"
git push -u origin week06-security-review
```

Open a pull request from this branch into `main` and link the Week 6 Issue. Opening the pull request triggers the first security workflow run; a later push to the open pull request triggers another. A feature-branch push alone does not match the workflow's `push` filter, which is limited to `main`. **Do not merge yet.**

## Step 7 — Inspect the first Actions run

Open the pull request's Actions/checks and inspect execution, not just the green tick. Identify the workflow, `sast` and `image-security` jobs, event and triggering revision, Semgrep command and result, JDK 11 Maven build/test result, Docker image build, and Trivy command and findings. Follow the links to the specific run in your pull-request discussion.

A green security run means the tools executed successfully for that revision. It does **not** mean the application has no findings or that the findings are harmless. A scanner execution or image-build failure needs diagnosis; do not suppress the failing exit code. Check that the existing Week 4 CI workflow also remains healthy.

## Step 8 — Select and investigate a bounded set

Select **no more than four meaningful automated findings in total** across the two jobs; fewer is fine when fewer meaningful findings exist. Do not invent a quota or copy a historical example CVE. Add at least **one independent human/contextual observation** from Step 3 even if an automated scan reports nothing.

For every selected finding or observation, follow the same chain:

```text
Finding → exact evidence → verify the underlying condition
        → exposure / reachability → consequence and context
        → uncertainty → Fix | Mitigate | Accept | Defer
```

Check the exact source path, rule, package and version, configuration, or relevant code path as appropriate. Distinguish a scanner finding, a confirmed vulnerability and the risk in **this** deployment. A false positive or not-applicable result needs a reason. HIGH/CRITICAL severity is evidence to investigate, **not** an automatic engineering rejection.

## Step 9 — Write the durable security review

Create `docs/week-06-security-review.md` with this compact structure. Use your current Actions results and revision; do not paste the entire logs:

```markdown
# Week 6 — Security Review

## Scope
- Revision reviewed:
- Runtime/deployment assumption:
- Source scope:
- Image/component scope:
- Explicit exclusions:

## Security workflow
- Workflow:
- SAST tool/version:
- SCA/image tool/version:
- Initial Actions run:
- What a successful workflow run establishes:
- What it does not establish:

## Inherited security configuration
- Selected configuration:
- Evidence:
- Context:
- Human/contextual observation:

## Finding / observation: <concise identifier>
- Source or tool:
- Exact evidence:
- Classification:
- Exposure / reachability:
- Risk / context:
- Uncertainty:
- Decision: Fix | Mitigate | Accept | Defer
- Rationale:
- Action:
- Retest:
```

Repeat the final section only for selected meaningful items. Link the relevant Actions run and identify its revision. Keep evidence concise and repository-native; do not commit raw scanner output or screenshots.

## Step 10 — Make only justified changes

Do **not** force a code or dependency change to demonstrate activity. For each selected item, justify Fix, Mitigate, Accept or Defer from verified condition, exposure, likely consequence, uncertainty and **change risk**. Where a safe correction is warranted, make the smallest defensible change and explain compatibility with inherited behaviour. A reasoned decision to mitigate, accept or defer is valid; a scanner's severity alone is not a decision.

Do not mass-upgrade dependencies, modernise Spring Boot, restructure the application, redesign the API or rewrite security configuration just to make logs quieter. Commit any justified correction to the **same Week 6 branch**, alongside the review document.

## Step 11 — Retest through the same workflow

After a justified correction, push the same branch and let the open pull request run `.github/workflows/security.yml` again. Compare the relevant before/after Semgrep or Trivy evidence at the two exact revisions; record the result in `docs/week-06-security-review.md` and the pull request. Also confirm normal Week 4 CI remains green and the known owners behaviour has not regressed. If no change is justified, record that decision and its evidence; do not manufacture a correction or a retest result.

The sequence is proposal → security evidence → decision → change → **the same security evidence again**. Do not create a separate permanent scanner route or duplicate Maven CI beyond the image job's necessary build.

## Step 12 — Review the pull request

The pull request must link the Issue and show the scope, security workflow, review document, initial run, selected findings and contextual observation, decisions, any bounded remediation and corresponding retest, existing CI/build status, and exclusions.

- **Pairs:** the other student performs the pull-request review before merge.
- **Individuals:** perform the same bounded checklist in a separate self-review pass and record it in the pull request.

Ask: Did both jobs actually run? Was scanner output confused with a confirmed vulnerability? Does each selected item have source/component evidence and an exposure/reachability assessment? Is the decision justified and any remediation bounded? Was the **same** workflow rerun after a change? Is normal CI healthy, and is later-week or unrelated work absent? Resolve findings on the same proposal before merging.

## Step 13 — Merge and return to accepted `main`

Merge only after the focused review is complete, findings are resolved, the final security workflow run has executed successfully, the Week 4 CI check is healthy, and any justified remediation has been retested. Then:

```bash
git switch main
git pull --ff-only
git status
```

Expected: clean `main` with `.github/workflows/ci.yml`, the accepted Week 5 `Dockerfile` and `.dockerignore`, new `.github/workflows/security.yml`, `docs/week-06-security-review.md`, and only any small justified correction. The repository history should retain the Week 6 Issue, branch commits, pull request, initial Actions evidence, relevant retest and peer/self-review. No scanner dump or screenshot collection belongs on `main`.

## Step 14 — Submit Checkpoint 05

Submit only the reviewed, accepted `main` revision.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **06**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 06
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 05**; the workflow week selector is **06**.

The expected tag is:

```text
checkpoint-week-06
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-06` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that the security workflow and normal CI are healthy for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 06** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-06` tag to the latest submitted `main` commit. Do not create a differently named replacement tag or upload separate Canvas evidence.

## Final checklist

- [ ] I used the same assigned PetClinic repository and started from clean, accepted Week 5 `main` without resetting to the upstream SHA.
- [ ] Week 4 CI is present and green; the Week 5 Dockerfile/image can still be built; the owners endpoint still returns expected HTTP/JSON behaviour.
- [ ] One focused Week 6 Issue is linked from the pull request; a focused branch and commits carry the work.
- [ ] I inspected `application.properties`, `DisableSecurityConfig` and `BasicAuthenticationConfig` in my actual revision and recorded at least one contextual observation.
- [ ] `.github/workflows/security.yml` runs on pull requests and pushes to `main` with `contents: read` and two jobs.
- [ ] Pinned Semgrep scans Java source read-only; pinned Trivy scans the freshly built Week 6 candidate image after JDK 11 `clean verify`.
- [ ] Scanner findings are visible in Actions logs without becoming an automatic severity gate; genuine tool failures still fail.
- [ ] I inspected the initial run's revision, both jobs, build, image and scanner results.
- [ ] I selected at most four meaningful automated findings, verified their evidence and exposure, and did not copy a historical CVE.
- [ ] `docs/week-06-security-review.md` records scope, workflow, inherited configuration, selected evidence, uncertainty, decisions and any retest.
- [ ] Any remediation is small, justified and checked again by the **same** security workflow; normal CI and inherited behaviour remain healthy.
- [ ] The focused pull request was peer-reviewed or separately self-reviewed; all findings were resolved and the final change merged to clean `main`.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 06** on `main`.
- [ ] `checkpoint-week-06` identifies the submitted `main` revision recorded by Classroom50.
