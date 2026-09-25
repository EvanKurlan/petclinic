# CT417 Week 4 — Build Automation & Continuous Integration

**Checkpoint 03**

> **Engineering question:** Can a clean, independent environment reproduce the inherited PetClinic build and reject a known failing revision?

> **Week 4 goal:** Introduce a reproducible CI verification workflow for the inherited PetClinic build.

Complete this practical in the same persistent PetClinic repository used for the earlier checkpoints. You may work individually or in a pair.

- **Pairs:** work on the same focused Week 4 proposal and use peer review before merge.
- **Individuals:** perform the same bounded pull-request review as a separate self-review before merge.

This practical migrates one inherited CI assumption to a minimal GitHub Actions verification workflow. It does not change PetClinic behaviour.

The sequence is:

```text
accepted Week 3 main
        ↓
GitHub Issue → branch → local green
        ↓
inherited Travis evidence → CI contract → workflow
        ↓
pull request → independent green
        ↓
controlled red → diagnosis → corrected green
        ↓
peer/self-review → merge final green → accepted main
        ↓
submit Checkpoint 03
```

## What this checkpoint produces

Evidence must stay close to the engineering work:

1. one focused Week 4 GitHub Issue/work item for the CI migration;
2. a focused `week04-build-ci` branch and meaningful commits;
3. the versioned workflow at `.github/workflows/ci.yml`;
4. a migration pull request linked to the Week 4 Issue;
5. local Maven Wrapper evidence;
6. interpretation of the inherited `.travis.yml` assumptions;
7. an initial green CI run, one controlled red run and a corrected green run;
8. diagnosis of the intended failure in the CI log;
9. peer review for paired work or bounded pull-request self-review for individual work;
10. the final clean, green revision merged to `main`; and
11. a successful Checkpoint 03 submission identified by `checkpoint-week-04`.

Use the GitHub Issue, branch and commits, pull-request discussion, Actions run history, and final workflow on `main` as the evidence. **Do not create screenshot collections, a separate report, a CI diary, a build report or another Markdown evidence document.**

## Week 4 scope boundary

Week 4 performs build and verification only. Do not add:

- Docker or containerisation;
- deployment, hosting, release automation or continuous deployment;
- artefact upload or publication merely to retain the JAR;
- security scanning;
- application feature or behaviour changes;
- CR-01, CR-02 or CR-03 implementation;
- architecture restructuring;
- new permanent tests; or
- dependency, Spring Boot or build modernisation.

The only test edit in this practical is one temporary, controlled assertion change used to prove that CI detects a known failure. It must be restored before merge. Week 5 owns Containers & Deployment.

## Step 0 — Confirm the repository and start from accepted Week 3 `main`

Open a terminal at the root of your assigned PetClinic repository:

```bash
git remote -v
git status
git switch main
git pull --ff-only
git status
```

Confirm that this is the same persistent assigned repository used for Checkpoints 01 and 02, not the canonical teaching template or the upstream Spring PetClinic repository.

Week 4 begins from the shared state accepted in Week 3, not from a private copy. `git pull --ff-only` stops instead of creating an unexpected local merge. If it stops because histories have diverged, inspect and resolve the divergence before continuing.

> **Expected result:** local `main` is current, the working tree is clean, and the accepted Week 3 work is visible. Do not discard working-tree changes that you do not understand.

## Step 1 — Create the Week 4 GitHub Issue

Use the GitHub Issues/Projects workflow established in Week 3. Create **one** focused GitHub Issue for this migration. Add it to the established CT417 Project/backlog where that is part of your current repository workflow; do not create a new Project or a new project-management process.

A suitable title is:

```text
Week 4 — Introduce reproducible CI verification
```

The Issue should record:

- the problem: the inherited CI file assumes Travis CI and Oracle JDK 8;
- the goal: introduce a reproducible CI verification workflow for the inherited PetClinic build;
- the intended check: Temurin JDK 11 plus the repository Maven Wrapper running `clean verify`;
- the evidence to inspect: local green, initial independent green, one controlled red, diagnosis, corrected green and review; and
- the boundary: build and verification only, with no deployment, publishing, application change or Week 5 work.

Assign an owner. If you are working in a pair, both students use this same Issue and pull request rather than creating parallel versions of the migration.

## Step 2 — Create the focused Week 4 branch

Create the branch from the accepted `main` state:

```bash
git switch -c week04-build-ci
git status
```

If your repository already has an agreed equivalent naming convention, use it consistently and substitute that name in later commands.

> **Expected result:** the working tree is clean and `git status` reports the focused Week 4 branch.

Keep unrelated backlog implementation out of this branch. In particular, do not implement the Week 3 change requests here.

## Step 3 — Identify the locked inherited baseline

Record the revision from which this Week 4 branch started and confirm the active Java tools:

```bash
git rev-parse HEAD
java -version
javac -version
```

Both Java tools must report version 11. If they do not, select the JDK 11 environment established in Week 1 and repeat the checks before proceeding.

The inherited application provenance is:

| Item | Historical or controlled baseline |
|---|---|
| Upstream application | Spring PetClinic REST `v2.1.5` |
| Locked upstream commit | `2cd2f9c7a3eee55d7c6d09fa100e02341ae27070` |
| Spring Boot | `2.1.5.RELEASE` |
| CT417 controlled runtime | JDK 11 |

The tag and SHA identify the inherited upstream provenance. **Your current `HEAD` is expected to have evolved through the earlier checkpoints and does not need to equal the upstream SHA. Do not reset current `main` to that commit.**

The upstream tag came from a Java 8-era project. JDK 11 is the controlled CT417 runtime for this preserved baseline; it was not the original upstream target.

Do not upgrade Spring Boot, change dependency versions or modernise the inherited build to make CI easier. This week changes the verification infrastructure around that build.

## Step 4 — Inspect `pom.xml`

Read `pom.xml`. Keep this inspection bounded to the build route:

- project identity: `org.springframework.samples:spring-petclinic-rest:2.1.5`;
- Spring Boot parent: `2.1.5.RELEASE`;
- properties that affect the build;
- declared dependencies; and
- plugins where they affect compilation, testing, packaging or verification.

Do not turn this into a general Maven or dependency analysis. Do not edit `pom.xml`.

The POM describes the project and its build configuration. The next step identifies the repository-controlled entry point used to execute that build.

## Step 5 — Inspect the Maven Wrapper and existing tests

Locate and inspect:

```text
mvnw
mvnw.cmd
.mvn/
.mvn/wrapper/maven-wrapper.properties
src/test/
```

Read `.mvn/wrapper/maven-wrapper.properties` and identify the selected Maven distribution. In the inherited baseline it selects Maven `3.3.3`.

Confirm the Wrapper and the Java runtime it uses.

On macOS or Linux:

```bash
./mvnw --version
```

On Windows:

```powershell
mvnw.cmd --version
```

> **Expected result:** Maven reports the Wrapper-selected Maven version and reports Java 11 as its runtime. If `java -version` reports 11 but the Wrapper reports another Java version, correct the environment selection before building.

The Wrapper matters because an arbitrary system Maven installation is an undeclared input. The versioned `mvnw`, `mvnw.cmd` and `.mvn/` files give developers and CI the same repository-controlled Maven entry point.

Now inspect `src/test/java/`. Locate:

```text
src/test/java/org/springframework/samples/petclinic/model/ValidatorTests.java
```

Read `shouldNotValidateWhenFirstNameEmpty`. Its fixture creates a person with an empty first name and its assertions check the resulting validation failure. Do not edit it yet. This known test will provide the source of the later controlled failure.

## Step 6 — Establish the local JDK 11 build baseline

Before adding an independent check, prove that the current inherited build passes locally.

On macOS or Linux:

```bash
./mvnw --batch-mode clean verify
```

On Windows:

```powershell
mvnw.cmd --batch-mode clean verify
```

Inspect and record in the Week 4 Issue or later pull-request discussion:

- whether the command returned a successful or failed exit result;
- the test summary;
- the application artefact produced under `target/`; and
- the branch revision checked.

For the unchanged locked application build, the verified reference result is 169 tests with zero failures, errors or skips, followed by `BUILD SUCCESS`, with the application JAR at:

```text
target/spring-petclinic-rest-2.1.5.jar
```

Record what your current accepted revision actually reports; do not copy the reference result without reading the output.

This command is deliberate:

- `clean` removes old generated output so stale local files cannot make the result appear healthier than it is;
- `verify` runs the Maven lifecycle through the configured verification point and produces the application artefact;
- `--batch-mode` avoids interactive output; and
- the repository Maven Wrapper keeps the Maven entry point shared between the developer machine and CI.

A successful process exit is the build result; the log explains what ran. If the baseline fails, diagnose the environment—Java selection first—rather than editing application source to make the failure disappear.

## Step 7 — Inspect and interpret the inherited `.travis.yml`

Open `.travis.yml`. It contains:

```yaml
language: java
jdk: oraclejdk8
```

Do not delete or edit this file. It remains historical evidence in the final accepted state.

Interpret the file before replacing its capability:

- `language: java` explicitly asks Travis CI to use its Java-language conventions;
- `jdk: oraclejdk8` explicitly records an Oracle JDK 8 environment assumption;
- the trigger, default Maven behaviour, hosted environment image and other provider conventions remain implicit in these two lines;
- it therefore records a historical Java 8-era CI assumption that does not match CT417's controlled JDK 11 runtime; and
- inherited automation is part of the maintained software system because providers, hosted images, runtime distributions and supported automation versions change around long-lived source code.

Record this interpretation in the Week 4 Issue or pull-request discussion. The inherited file shows that the project previously had CI through Travis; it does not provide the explicit, student-ready JDK 11 verification contract required here.

## Step 8 — Define the replacement CI contract

Before writing YAML, use this contract to define what the reviewer will judge:

- run automatically for pull requests;
- run automatically for pushes to `main`;
- use a GitHub-hosted runner;
- explicitly provision Eclipse Temurin JDK 11;
- use the repository Maven Wrapper;
- run `./mvnw --batch-mode clean verify`;
- expose success or failure independently of a developer laptop;
- use only the minimum required token permission; and
- perform build and verification only.

The workflow must not deploy, publish a release, upload or publish the application artefact merely for retention, build a Docker image, add security scanning, introduce Week 5 functionality or modify application behaviour.

The workflow proves that the checked revision can produce the JAR. Because the workflow does not upload or publish the JAR, that file disappears when the temporary runner is discarded. The durable evidence is the workflow definition, run record and logs—not a retained application artefact.

## Step 9 — Add `.github/workflows/ci.yml`

Create this file at the exact repository path:

```text
.github/workflows/ci.yml
```

Use the following bounded workflow:

```yaml
name: CI

on:
  pull_request:
  push:
    branches: [main]

permissions:
  contents: read

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Check out the repository
        uses: actions/checkout@v7

      - name: Set up Java 11
        uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: '11'

      - name: Build and test
        run: ./mvnw --batch-mode clean verify
```

As checked against the official first-party release pages on 10 September 2026, the current majors required here are [`actions/checkout@v7`](https://github.com/actions/checkout/releases/latest) and [`actions/setup-java@v6`](https://github.com/actions/setup-java/releases/latest). No third-party action is required.

Action majors are maintained infrastructure rather than timeless facts. The current majors above replace historical examples such as `checkout@v2` and `setup-java@v2`.

## Step 10 — Inspect the workflow line by line

Read the file you created and compare it with the Step 8 contract:

- `pull_request` checks proposed integrations;
- `push.branches: [main]` checks changes accepted into shared `main`;
- `permissions.contents: read` gives the workflow token read-only repository content access;
- `ubuntu-latest` requests a GitHub-hosted Ubuntu runner;
- `actions/checkout@v7` places the triggering revision in the runner workspace;
- `actions/setup-java@v6` provisions the explicit `temurin` JDK 11 runtime; and
- the final step runs the same Wrapper command used locally.

YAML indentation expresses structure. Each step's `uses`, `with` or `run` key must align under that step's `name`. Confirm that there is one focused, read-only build job and no publishing or deployment step.

The trigger sequence is intentional:

| Repository action | Expected workflow behaviour |
|---|---|
| Push the feature branch before opening its pull request | No run from the `push` trigger, because that trigger is limited to `main`. |
| Open the pull request | The `pull_request` event requests the first independent check. |
| Push a later revision to the open pull-request branch | The pull request is updated and requests another check. |
| Merge the final proposal into `main` | The resulting push to `main` requests the accepted-state check. |

Do not broaden the triggers merely to make the first feature-branch push run.

## Step 11 — Commit and push the workflow branch

Inspect and stage only the new CI workflow:

```bash
git status
git diff
git add .github/workflows/ci.yml
git diff --staged
git commit -m "Add CI verification workflow"
git push -u origin week04-build-ci
```

> **Expected result:** the remote Week 4 branch contains the minimal workflow and no application change. This feature-branch push does not match the workflow's `push` filter because it is not a push to `main`.

### Troubleshooting the workflow push

If the push is rejected with a message ending `without 'workflow' scope`, the credential Git is using on your machine is not permitted to write files under `.github/workflows/`. Nothing you pushed in Weeks 2 or 3 required that permission, so it was never granted.

Grant it once, then repeat the push:

```bash
gh auth refresh -h github.com -s workflow
git push -u origin week04-build-ci
```

`gh auth status` should then list `workflow` among the token scopes.

This is the Step 8 least-privilege principle applied to your own credential rather than to the workflow's token: the permission to modify automation is withheld until it is actually needed. A repository cloned over SSH does not show this, because SSH keys do not carry OAuth scopes.

## Step 12 — Open the CI migration pull request

On GitHub, open a pull request from `week04-build-ci` into `main`. Link the Week 4 Issue using the repository's established link or a closing reference such as `Closes #<issue-number>`.

The pull-request description must make clear:

- which inherited CI assumption is being replaced;
- what the new workflow checks;
- why Temurin JDK 11 is explicit;
- why the repository Maven Wrapper is used;
- why `clean verify` is the selected command;
- the local Maven Wrapper result, test summary and artefact path;
- the interpretation of `.travis.yml`;
- the initial green, controlled red and corrected green evidence as those runs become available;
- the diagnosis of the controlled failure; and
- the explicit boundary that deployment, publishing and unrelated work are absent.

For paired work, request review from the other student. For individual work, leave the pull request open for the bounded self-review in Step 19.

**Do not merge yet.** Opening the pull request requests the first independent check. You must inspect that green run, demonstrate one controlled red run, restore green and complete review first.

## Step 13 — Inspect the first independent green run

Open the pull request's checks, or find the corresponding run in the repository's **Actions** tab. Do not stop at the green icon.

Inspect and identify:

1. the `pull_request` event and the pull request that requested the run;
2. the triggering branch/head and base state;
3. the exact revision GitHub checked;
4. the **CI** workflow;
5. the `build` job;
6. the repository checkout step;
7. the Java setup step and its Temurin JDK 11 evidence;
8. the Maven verification step and its exact Wrapper command; and
9. the test summary and `BUILD SUCCESS` evidence in the log.

For an unmodified `pull_request` workflow, checkout normally uses GitHub's temporary pull-request merge revision: the proposed branch combined with its base. Inspect the checkout log and associate that revision with the current pull-request head/base state.

Add the run link and a concise statement of what it checked to the pull-request discussion.

> **Key point:** a green result belongs to a specific revision. It is not a permanent property of a branch or repository.

If no run appears, inspect the event, workflow path, YAML syntax, merge conflicts and any repository-required workflow approval. The absence of a run is not a pass.

## Step 14 — Create one controlled red state

The initial green run shows that the configured checks pass. Now demonstrate that the same check rejects one small, understood failing condition.

Open:

```text
src/test/java/org/springframework/samples/petclinic/model/ValidatorTests.java
```

In `shouldNotValidateWhenFirstNameEmpty`, change only the expected count from `1` to `2`:

```java
// Inherited assertion
assertThat(constraintViolations.size()).isEqualTo(1);

// Temporary Week 4 demonstration
assertThat(constraintViolations.size()).isEqualTo(2);
```

Replace the inherited line with the temporary line; do not place both assertions in the test. The fixture still produces one violation, so the deliberately wrong expectation should fail.

Run the same verification locally and confirm that this assertion is the reason for the failure before pushing.

On macOS or Linux:

```bash
./mvnw --batch-mode clean verify
```

On Windows:

```powershell
mvnw.cmd --batch-mode clean verify
```

> **Expected result:** the local build is red because `shouldNotValidateWhenFirstNameEmpty` expected two violations but observed one. If another failure occurs first, diagnose it separately; it is not the intended demonstration evidence.

Change one understood assertion only. Do not introduce a realistic application defect, modify business behaviour or edit the workflow to force red. Do not create any additional artificial failure.

## Step 15 — Push the controlled failure and inspect the red run

Inspect, stage and commit only the temporary assertion change:

```bash
git diff
git add src/test/java/org/springframework/samples/petclinic/model/ValidatorTests.java
git diff --staged
git commit -m "Demonstrate CI rejecting a controlled assertion failure"
git push
```

This push updates the open pull request and requests a new `pull_request` run.

Open the new run and confirm:

- it belongs to the updated pull-request revision;
- the `build` job is red;
- the Maven verification step failed; and
- the intended test assertion is the cause.

Add the failed run link to the pull-request discussion. **Do not merge the red revision.**

If the run is green, check that the intended edit was committed and that the test executed. If the run is red for an unrelated reason, that run does not demonstrate that the controlled assertion experiment worked.

## Step 16 — Diagnose the intended failure from the CI log

Work from the run evidence rather than from memory:

1. open the failed `build` job;
2. locate the first failed step;
3. read from the start of the Maven failure rather than only the final non-zero exit message;
4. identify the earliest useful diagnostic evidence;
5. identify `ValidatorTests.shouldNotValidateWhenFirstNameEmpty`;
6. explain that the fixture produced one constraint violation while the temporary assertion expected two; and
7. distinguish this intended test failure from runner, checkout, Java setup, dependency resolution, compilation or workflow-configuration failure.

Record the diagnosis beside the red run link in the pull-request discussion. State one evidence-based cause, not merely “CI failed.”

A red pipeline is useful information when it rejects the known failing revision for the intended reason. This one result does not prove that the test suite can detect every possible defect.

## Step 17 — Restore the assertion and prove local green

Restore only the demonstration change:

```java
assertThat(constraintViolations.size()).isEqualTo(1);
```

Do not take this opportunity to change any other test or application file.

On macOS or Linux:

```bash
./mvnw --batch-mode clean verify
```

On Windows:

```powershell
mvnw.cmd --batch-mode clean verify
```

> **Expected result:** the command returns successfully, Maven reports `BUILD SUCCESS`, and the test summary matches the Step 6 baseline.

## Step 18 — Push the correction and prove green CI again

Inspect, stage and commit the restored assertion:

```bash
git diff
git add src/test/java/org/springframework/samples/petclinic/model/ValidatorTests.java
git diff --staged
git commit -m "Restore baseline test assertion"
git push
```

Open the new run requested for the updated pull request. Inspect the workflow, job and Maven log again rather than relying only on the green icon. Confirm that it belongs to the corrected revision and add its link to the pull-request discussion.

> **Expected result:** an independent green run on the corrected revision. The pull request now has an initial green → controlled red → corrected green history.

The runner produced the JAR again during `verify` and discarded it with the temporary runner. The workflow retains the run record and logs; it does not upload or publish the application artefact.

## Step 19 — Review the final workflow and evidence

Review the actual final pull-request diff, discussion and run history against the Step 8 contract—not against personal preferences.

- **Pairs:** the student who did not author the proposal performs the pull-request review and records the outcome before merge.
- **Individuals:** perform the same checklist in a separate bounded self-review pass and record the outcome in the pull request before merge.

The reviewer or self-reviewer must ask:

- Does CI check pull requests and pushes to `main`?
- Is Eclipse Temurin JDK 11 explicit rather than inherited from the runner default?
- Does the workflow use the repository Maven Wrapper?
- Does it run `./mvnw --batch-mode clean verify`?
- Are current first-party action majors used: `actions/checkout@v7` and `actions/setup-java@v6`?
- Are permissions limited to `contents: read`?
- Did the controlled red run fail for the intended assertion reason?
- Is the final green revision free of the demonstration failure?
- Does `.travis.yml` remain unchanged as historical evidence?
- Are deployment, publishing, artefact upload, Docker, scanning, application changes and unrelated work absent?
- Do the issue, commits, pull-request discussion and run history provide the required evidence without a duplicate report?

Also use the original Week 4 reflection prompts during review:

- Which hidden local assumption was most plausible?
- Which log line carried the most diagnostic value?
- What is now versioned that was previously implicit?
- What still prevents perfect reproducibility?

Record specific findings in the pull request. If review finds a problem, correct the **same** branch, commit and push the focused correction, inspect the new CI run, and repeat review as required. All findings must be resolved before merge.

## Step 20 — Merge only the reviewed final green revision

Merge only when:

- peer review or bounded self-review is complete;
- all findings are resolved;
- the deliberate failure has been removed;
- the final pull-request diff is clean and focused; and
- the current pull-request revision has a successful CI check.

If the proposal or base changed after the green check, inspect the up-to-date integration evidence before merging. The controlled red revision must never become accepted `main`.

Merge using the repository's agreed merge method. The merge creates a push to `main`, which requests the workflow's accepted-state run. Open that run and confirm that the merged `main` revision is green before submitting the checkpoint.

Close or update the linked Week 4 Issue through the established GitHub workflow. Do not create another work-item process.

## Step 21 — Return to accepted `main`

Return the local repository to the accepted shared state:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected final state:**
>
> - the working tree is clean;
> - `.github/workflows/ci.yml` exists on `main`;
> - `.travis.yml` remains on `main` as historical evidence;
> - no deliberate failing assertion remains;
> - no application functionality has changed; and
> - the final CI run for the accepted `main` revision is green.

## Repository-native evidence

The Week 4 GitHub Issue, branch and commits, pull-request discussion, Actions history and final workflow on `main` should now demonstrate:

- the local Maven Wrapper result, test summary and artefact path;
- the interpretation of the inherited Travis assumptions;
- the minimal versioned GitHub Actions workflow;
- the initial green run;
- the one controlled red run;
- the diagnosis of that controlled failure;
- the corrected green run;
- peer review or bounded self-review and resolved findings; and
- the final merged green revision.

Do not duplicate this evidence in screenshots or a separate document.

## Final interpretation and reflection

This is interpretation of the work already completed, not another implementation task. Each student should be able to explain:

1. What transforms PetClinic source into a checked artefact?
2. Why does the Maven Wrapper matter?
3. What does `clean verify` establish?
4. Why is local green different from independent green?
5. What does the inherited Travis file tell us historically?
6. What does the GitHub Actions workflow now guarantee?
7. What does the controlled red → corrected green cycle prove?
8. What does this CI evidence **not** prove?
9. Why is the produced JAR not retained after the runner ends?
10. Why does deployment remain Week 5 work?

Finally, consider: **Which part of the Week 4 result would disappear if GitHub Actions were switched off tomorrow, and which parts would remain as durable build infrastructure inside the repository?**

## Step 22 — Submit Checkpoint 03

Submit only after the reviewed final revision is merged to `main` and the CI run for that accepted revision is green.

In the assigned PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **04**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 04
→ main
→ Run workflow
```

The expected tag is:

```text
checkpoint-week-04
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-04` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that CI is green for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 04** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-04` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checkpoint checklist

- [ ] The correct persistent assigned PetClinic repository is in use.
- [ ] The accepted Week 3 `main` state was the starting point.
- [ ] One focused Week 4 GitHub Issue/work item exists and is linked from the pull request.
- [ ] The locked inherited baseline provenance was inspected without resetting current `main` to the upstream SHA.
- [ ] `pom.xml` was inspected for the bounded build evidence.
- [ ] `mvnw`, `mvnw.cmd` and `.mvn/` were inspected.
- [ ] The existing tests and `ValidatorTests.shouldNotValidateWhenFirstNameEmpty` were inspected.
- [ ] `.travis.yml` was interpreted as historical Java 8-era CI evidence and retained.
- [ ] Local `clean verify` succeeds through the repository Maven Wrapper on JDK 11.
- [ ] The local result, test summary and artefact path under `target/` were recorded in repository-native discussion.
- [ ] `.github/workflows/ci.yml` exists on `main`.
- [ ] Pull requests and pushes to `main` are checked.
- [ ] Eclipse Temurin JDK 11 is explicit.
- [ ] The repository Maven Wrapper is used.
- [ ] `./mvnw --batch-mode clean verify` is executed in CI.
- [ ] Permissions are limited to read-only repository contents.
- [ ] Current official first-party action majors are used.
- [ ] The initial independent green CI run was inspected, including its checked revision, job, steps and logs.
- [ ] Exactly one controlled red run was produced for the intended assertion reason.
- [ ] The earliest useful failing log evidence was identified and the failure was diagnosed.
- [ ] The demonstration assertion was restored to its inherited value.
- [ ] Local verification and the corrected independent green run were confirmed.
- [ ] Peer review for paired work or bounded pull-request self-review for individual work was completed and recorded.
- [ ] Review findings were resolved on the same proposal.
- [ ] Only the final clean green revision was merged to `main`.
- [ ] The final CI run for the accepted `main` revision is green.
- [ ] `.travis.yml` remains on final `main` as historical evidence.
- [ ] No application behaviour, deployment, publishing, artefact retention, Docker, security scanning or Week 5 work was introduced.
- [ ] The working tree is clean on synchronised `main`.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 04** on `main`.
- [ ] `checkpoint-week-04` identifies the submitted `main` revision.
