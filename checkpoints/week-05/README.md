# CT417 Week 5 — Containers & Deployment

**Checkpoint 04**

> **Engineering question:** Can fresh containers created from the same image reproduce the known PetClinic owners-endpoint behaviour?

> **Week 5 goal:** Package the independently checked PetClinic JAR as a minimal container image and verify two fresh runtime instances.

Complete this practical in the **same persistent assigned PetClinic repository** used for earlier checkpoints. You may work individually or in a pair. Pairs use peer review of one focused pull request; individuals perform the same bounded pull-request self-review as a separate pass. Week 5 changes the deployment definition around the existing application, not PetClinic product behaviour.

## What this checkpoint produces

Keep the evidence beside the engineering work: one linked Week 5 GitHub Issue, a focused branch and commits, root-level `Dockerfile` and `.dockerignore`, one pull request with concise text validation evidence, review discussion, and the accepted merge to `main`. The pull request should show the checked JAR, image build, Containers A and B, the controlled wrong-port diagnosis, and the corrected result. Local containers and logs are disposable; **do not create screenshot collections, a separate report, a Docker diary, another Markdown evidence file, or pasted full logs.**

## Week 5 boundary

The core path is one application → one checked JAR → one image → one running container → one mapped REST API. Keep the inherited `hsqldb,spring-data-jpa` baseline. A container's writable filesystem is disposable; persistent database deployment is outside this checkpoint.

Do not implement CR-01, CR-02, CR-03, new API behaviour, architecture or security changes, or Week 6 work. Docker Hub/GHCR publishing, registry credentials, cloud deployment, Docker Compose, Kubernetes, orchestration, MySQL/PostgreSQL deployment, persistent volumes and multi-container architecture are not required. Multi-stage builds are an alternative discussed in the teaching material, not this practical. **Build the JAR with the Week 4 route, outside Docker.**

## Step 0 — Start from accepted Week 4 `main`

Open a terminal at the root of your assigned repository:

```bash
git switch main
git pull --ff-only
git status

docker --version
docker version
```

Confirm a clean working tree, the accepted `.github/workflows/ci.yml`, and green CI for the current `main` revision. No unfinished Week 5 work should be mixed into `main`. `docker version` must report both client and server; start your established local Docker environment if the engine is unavailable. Do not reset to the original upstream SHA or discard changes you do not understand.

## Step 1 — Create one focused Week 5 Issue

Use the GitHub Issues/Projects workflow already established in your repository. Create one Issue for packaging the checked PetClinic JAR, preserving the owners-endpoint behaviour, and verifying fresh instances from one image. State the expected build, logs, HTTP/JSON, recreation and controlled-failure evidence. Record the deployment boundary: local compatible Docker environment, no feature changes and no registry/cloud/multi-container work. Link this Issue from the Week 5 pull request. Do not create another tracker or report.

## Step 2 — Create the Week 5 branch

```bash
git switch -c week05-containers
git status
```

Use an agreed equivalent branch name if your repository already has a convention. Keep this branch focused on the runtime definition.

## Step 3 — Identify the runtime contract

Inspect `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `.github/workflows/ci.yml`, and `src/main/resources/application.properties`. Check the actual repository before writing Docker files:

| Fact | Expected Week 5 baseline |
|---|---|
| Controlled build Java | JDK 11 |
| Build entry point | Repository Maven Wrapper |
| Executable artefact | `target/spring-petclinic-rest-2.1.5.jar` |
| Active profiles | `hsqldb,spring-data-jpa` |
| Internal application port | `9966` |
| Context path | `/petclinic/` |
| Known behaviour | `GET /petclinic/api/owners` |

**Build-time inputs** are Maven, source, tests and checked JAR production. **Runtime inputs** are a Java runtime, the checked JAR, a working directory, startup command, internal application port and instance settings. The main path packages the already-checked Week 4 JAR; it does not compile or test inside the image. An old file under `target/` is not proof of this branch's build.

## Step 4 — Produce the accepted Week 4 artefact

Check that Java and the Wrapper use JDK 11. On macOS/Linux:

```bash
java -version
./mvnw --version
./mvnw --batch-mode clean verify
test -f target/spring-petclinic-rest-2.1.5.jar
```

On Windows PowerShell:

```powershell
java -version
.\mvnw.cmd --version
.\mvnw.cmd --batch-mode clean verify
Test-Path .\target\spring-petclinic-rest-2.1.5.jar
```

Continue only when `clean verify` succeeds, the test result has been inspected, and the exact executable JAR exists. Record the build result, test result and exact JAR path briefly in the Issue or pull request. If your accepted repository produces a different artefact, establish the actual path before adapting the `COPY` and `.dockerignore` entries; do not silently use an old or incorrectly named JAR.

## Step 5 — Add the minimal runtime `Dockerfile`

Create `Dockerfile` at the repository root:

```dockerfile
FROM eclipse-temurin:11-jre-jammy

WORKDIR /app

COPY target/spring-petclinic-rest-2.1.5.jar petclinic.jar

EXPOSE 9966

ENTRYPOINT ["java", "-jar", "petclinic.jar"]
```

`FROM` selects a compatible Java 11 JRE; `WORKDIR` gives the process a stable `/app` location; `COPY` puts only the independently checked JAR into this runtime image; `EXPOSE` documents PetClinic's **internal** port; and `ENTRYPOINT` starts the stable `java -jar petclinic.jar` process. The `eclipse-temurin:11-jre-jammy` tag is readable but mutable: note the resolved base-image information from your build where useful. Do not add Maven, source, tests, package managers, a database server or other services to this image. If AI assistance proposes the file, require it to cite the repository evidence for the JAR, Java runtime, port and startup command; the container and endpoint evidence remain authoritative.

## Step 6 — Add `.dockerignore` for the pre-built JAR

Create `.dockerignore` at the repository root:

```dockerignore
.git
.github
.idea
.vscode
*.iml
.mvn
mvnw
mvnw.cmd
pom.xml
src
target/*
!target/spring-petclinic-rest-2.1.5.jar
```

The runtime image build does not need source, build tooling or unrelated generated output. The final exception keeps the checked JAR available to `COPY`. Do **not** exclude all of `target/` without re-including that JAR. `.gitignore` controls source tracking; `.dockerignore` controls the Docker build context.

## Step 7 — Build the image once

From the repository root, with the checked JAR present:

```bash
docker build --tag ct417-petclinic:week-05 .
```

The final `.` is the repository-root build context. Inspect the result and record the exact command, image tag and resolved base-image information where useful. **Build this image once for the A/B recreation exercise.** `--no-cache` is not a substitute for reusing the same image.

## Step 8 — Create and verify Container A

On macOS/Linux:

```bash
docker run --detach \
  --name ct417-petclinic-a \
  --publish 9966:9966 \
  ct417-petclinic:week-05

docker ps
docker logs ct417-petclinic-a
curl --include http://localhost:9966/petclinic/api/owners
```

On PowerShell, the `docker run` command may be entered on one line. Use `curl.exe --include http://localhost:9966/petclinic/api/owners` if `curl` is a PowerShell alias. If startup is still in progress, wait for the completed startup line and repeat the request.

Identify a running container; active `hsqldb,spring-data-jpa` profiles; application listening on `9966` with context path `/petclinic`; completed PetClinic startup; then **HTTP 200**, JSON content type and the inherited owners collection from the endpoint. `docker ps` alone is insufficient. The evidence chain is checked JAR → image → running container → startup logs → request → HTTP result → JSON behaviour. `EXPOSE` documents the internal port; `--publish 9966:9966` creates this instance's host route.

## Step 9 — Remove Container A, not the image

```bash
docker stop ct417-petclinic-a
docker rm ct417-petclinic-a
```

Container A and its writable HSQLDB state are gone. Keep `ct417-petclinic:week-05`; removing a container does not remove its image.

## Step 10 — Create and verify Container B from the same image

**Do not run `docker build` again.**

```bash
docker run --detach \
  --name ct417-petclinic-b \
  --publish 9966:9966 \
  ct417-petclinic:week-05

docker logs ct417-petclinic-b
curl --include http://localhost:9966/petclinic/api/owners

docker stop ct417-petclinic-b
docker rm ct417-petclinic-b
```

Use one-line `docker run` and `curl.exe` on PowerShell as in Step 8. Confirm completed startup and the same expected HTTP 200/JSON owners behaviour. Container B came from the **same image** without rebuilding. This supports consistent recreation in the compatible Docker environment actually tested; it does not prove every possible host or environment equivalent.

## Step 11 — Produce and diagnose the controlled port failure

Use the existing Week 5 wrong-container-port case as one disposable failing instance. On macOS/Linux:

```bash
docker run --detach \
  --name ct417-petclinic-port-failure \
  --publish 8080:9965 \
  ct417-petclinic:week-05

curl --include http://localhost:8080/petclinic/api/owners
docker ps
docker logs ct417-petclinic-port-failure
```

On PowerShell, use a one-line `docker run` and `curl.exe --include http://localhost:8080/petclinic/api/owners`. The request is expected to fail even though the container runs. Docker routes host port `8080` to container port `9965`, but PetClinic's startup log says it listens on **9966**. The first missing evidence layer is the host-to-container route. Classify this as a runtime port-mapping failure, **not** an image-build failure. If the instance exits instead, inspect `docker ps --all` and its logs before drawing that conclusion.

Remove the disposable instance:

```bash
docker stop ct417-petclinic-port-failure
docker rm ct417-petclinic-port-failure
```

## Step 12 — Correct the mapping without rebuilding

Keep the same image and PetClinic's internal port. On macOS/Linux:

```bash
docker run --detach \
  --name ct417-petclinic-port-corrected \
  --publish 8080:9966 \
  ct417-petclinic:week-05

curl --include http://localhost:8080/petclinic/api/owners

docker stop ct417-petclinic-port-corrected
docker rm ct417-petclinic-port-corrected
```

On PowerShell, use a one-line `docker run` and `curl.exe` for the request. Confirm HTTP 200 and the expected JSON owners collection before stopping the corrected instance. Only the **host-to-container route** changed: PetClinic still listens internally on `9966`. Do not rebuild the image or commit a deliberate failure artefact.

## Step 13 — Inspect and commit the focused change

```bash
git status
git diff
git add Dockerfile .dockerignore
git diff --staged
git commit -m "Package PetClinic runtime in a container image"
git push -u origin week05-containers
```

Substitute your agreed branch name if different. The persistent diff should contain the runtime-definition files and only genuinely necessary bounded evidence. Do not commit generated JARs, local container state, full logs or unrelated application changes.

## Step 14 — Open the linked pull request and record evidence

Open one pull request into `main` and link the Week 5 Issue. In its body or discussion, concisely record:

- runtime assumptions and exact checked Week 4 JAR path, including JDK 11 build/test result;
- the chosen Java 11 base runtime and purpose of each Dockerfile instruction;
- `.dockerignore` strategy, exact image tag and build command;
- Container A startup-log facts and owners-endpoint HTTP/JSON result;
- Container B's startup and HTTP/JSON result from the **same image**, with no second build;
- `8080:9965` failure, evidence-based port-mapping diagnosis, and `8080:9966` correction result; and
- the boundary: no feature, registry, cloud, Compose or persistent-database deployment work.

A short text record is appropriate because local containers and logs are ephemeral. Do not paste full logs or create a separate report. **Do not merge yet.**

## Step 15 — Review and resolve findings

For pairs, the other student reviews the pull request before merge. For individuals, perform the same bounded review as a separate pass and record it in the pull request. Ask:

- Is the Java 11 runtime compatible and appropriately minimal? Does each Dockerfile instruction have repository evidence? Is the executable JAR the accepted Week 4 artefact?
- Does the build context retain that JAR and exclude unrelated material? Are image contents and runtime settings kept separate?
- Do logs **and** the endpoint support success, beyond `docker ps`?
- Was Container B created from the same image without rebuilding?
- Was the failure classified as a port-mapping/runtime issue and corrected without rebuilding?
- Are secrets, source, Maven and unnecessary build tools absent from the image? Are Docker Compose, registry publishing, cloud deployment, persistent data infrastructure, feature work and CR-01/02/03 absent?

Also reflect briefly in the review: which runtime assumptions travel with this image, and which facts must another compatible Docker environment still provide? Resolve any findings on the same proposal before merge.

## Step 16 — Merge and return to accepted `main`

Merge only after Containers A and B work, the controlled failure and correction have been evidenced, review is complete, findings are resolved, and the final diff is focused. Inspect the Week 4 CI result for the accepted revision; it must remain green.

```bash
git switch main
git pull --ff-only
git status
```

Expected: clean `main`, existing `.github/workflows/ci.yml` intact and green, `Dockerfile` and `.dockerignore` present, no deliberate failure artefact, no changed application behaviour or CR implementation, and no Compose/cloud/registry/orchestration work.

## Step 17 — Submit Checkpoint 04

Submit only after the reviewed Week 5 change is merged to `main` and the CI run for that accepted revision is green.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **05**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 05
→ main
→ Run workflow
```

The course number is **Checkpoint 04**; the workflow selector is **Week 05**.

The expected tag is:

```text
checkpoint-week-05
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-05` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that CI is green for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 05** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-05` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used the same persistent assigned PetClinic repository and started from clean, accepted Week 4 `main` with green CI.
- [ ] One focused Week 5 Issue exists and records the goal, evidence and deployment boundary.
- [ ] I identified the runtime assumptions and completed the JDK 11 Maven Wrapper `clean verify` build.
- [ ] I verified the exact executable JAR at `target/spring-petclinic-rest-2.1.5.jar`.
- [ ] I added the minimal Java 11 runtime `Dockerfile` and justified its base image and instructions.
- [ ] I added `.dockerignore`; the checked JAR remains in the repository-root build context.
- [ ] `ct417-petclinic:week-05` built successfully once from the checked JAR.
- [ ] Container A started; I inspected startup logs and the owners endpoint's expected HTTP 200/JSON behaviour.
- [ ] I removed Container A but retained the image.
- [ ] Container B came from the **same image without rebuilding** and reproduced the expected endpoint behaviour.
- [ ] I produced the controlled `8080:9965` failure; logs identified internal port `9966`; I classified it as a runtime port-mapping issue.
- [ ] The corrected `8080:9966` instance returned the expected HTTP 200/JSON result without rebuilding.
- [ ] My focused, Issue-linked pull request contains concise repository-native evidence, was peer-reviewed or separately self-reviewed, and all findings were resolved.
- [ ] The final change is merged to clean `main`; Week 4 CI is intact and green; no CR-01/02/03, feature, Compose, registry, cloud or Kubernetes work was added.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 05** on `main`.
- [ ] `checkpoint-week-05` identifies the submitted `main` revision recorded by Classroom50.
