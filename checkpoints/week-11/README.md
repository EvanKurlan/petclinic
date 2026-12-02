# CT417 Week 11 — Reliability & Observability

**Checkpoint 10**

> **Engineering question:** How do we know whether the deployed software is actually healthy?

> **Week 11 goal:** Instrument the accepted Week 10 PetClinic service, collect and visualise four bounded signals, define one honest classroom objective, then stop **only PetClinic**, investigate the evidence and verify recovery.

Continue in the **same assigned PetClinic repository**, individually or in a pair. Begin from your accepted [Week 10 checkpoint](../week-10/README.md): its maintainability change, the earlier CR-02 and CR-03 behaviour and contracts, existing tests, CI and container route all remain in place. Do not replace your accumulated work with the untouched teaching template.

```text
accepted Week 10 main
    → instrument → collect → query → visualise
    → state a limited objective → stop PetClinic
    → investigate → recover → verify → review → submit
```

## What this checkpoint produces

Keep work and evidence in normal engineering artefacts:

1. one focused Week 11 GitHub Issue and a `week11-observability` branch;
2. bounded Actuator/Micrometer configuration, `compose.observability.yml`, `observability/prometheus.yml`, Grafana provisioning and a versioned **four-panel** dashboard;
3. a short `observability/runbook.md` for the exact controlled failure and recovery;
4. concise query, HTTP, failure and recovery observations in the linked pull request, focused commits, peer review (pairs) or a separate bounded self-review (individuals), resolved findings and a green accepted merge to `main`; and
5. Checkpoint 10 submission identified by `checkpoint-week-11`.

The dashboard JSON and runbook are part of the original practical and belong in the repository. Do not add a separate report, screenshot collection, diary, exporter or load-testing task. A screenshot may provide optional context, but configuration, commands and observed results are the primary evidence.

## Scope and local safety boundary

This is a **local, three-service** PetClinic–Prometheus–Grafana exercise. It does not change PetClinic product behaviour, REST contracts, CR-02 filtering, CR-03 lifecycle rules or the accepted Week 10 refactor. Keep the existing JDK 11, Spring Boot, Maven, Dockerfile and CI route. Do not upgrade the framework, introduce Kubernetes or a production monitoring platform, commit real credentials, or publish monitoring interfaces to a public host.

The supplied Compose example binds host ports to `127.0.0.1` only. Its `admin` / `admin` Grafana sign-in is a **disposable local classroom credential**, never a password to reuse elsewhere. Grafana may ask you to change it for the local session; do not commit a real replacement password. After the experiment, `docker compose -f compose.observability.yml down` stops the local stack. Do **not** run that command between failure and recovery: monitoring history must span both.

In the inherited configuration, PetClinic uses port `9966`, context path `/petclinic/`, profiles `hsqldb,spring-data-jpa`, and local `petclinic.security.enable=false`. Check **your accepted repository** before relying on those settings. If your team has changed security, preserve its accepted policy; do not copy a permissive configuration merely to make metrics work. The Prometheus scrape route must be permitted by your *local* arrangement without exposing detailed monitoring endpoints publicly.

## Step 0 — Confirm accepted Week 10 `main`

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

On Windows PowerShell, use `.\mvnw.cmd --version` and `.\mvnw.cmd --batch-mode clean verify`. Confirm JDK **11**, `BUILD SUCCESS`, clean accepted `main`, and green existing CI for that revision. Your Week 10 change and earlier CR-02/CR-03 work should be present. If the build or CI is red, investigate the prior state before attributing the problem to Week 11. Do not reset to upstream PetClinic or discard a dirty tree.

## Step 1 — Create the Week 11 work item

Open one focused GitHub Issue with this goal: **Make PetClinic observable enough to detect, investigate and verify recovery from a basic service failure.** Identify the accepted Week 10 starting revision. Record the intended instrumentation, four signals, local-only boundary, controlled PetClinic-stop experiment, recovery check and planned evidence. Update the Issue with results as you work; it is not a production-observability project.

## Step 2 — Create a focused branch

```bash
git switch -c week11-observability
git status
```

Use an agreed equivalent focused name if your team has one, and substitute it in later commands. Keep Week 11 work on this branch until reviewed.

## Step 3 — Inspect the existing runtime before instrumentation

Check the accepted Week 5 runtime files, application settings and any running container:

```bash
docker ps
curl --include http://localhost:9966/petclinic/api/owners
```

On PowerShell, use `curl.exe --include ...` because `curl` can resolve to a PowerShell alias. If PetClinic is not running, start the **accepted** container through your Week 5 route, then inspect `docker ps`, its logs and the owners response. Record what each proves: a running container, completed startup, and a direct business API response are different observations. If the response fails, inspect container name, logs, host-port mapping, context path and accepted access rules. Stop that baseline container by its **actual** name before Step 7 so host port `9966` is free; do not remove the accepted Week 5 image or Dockerfile.

## Step 4 — Add the minimum instrumentation dependencies

Inspect `pom.xml`, then add only these dependencies without manual versions:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
    <scope>runtime</scope>
</dependency>
```

The inherited Spring Boot `2.1.5.RELEASE` parent manages Actuator `2.1.5.RELEASE` and Micrometer Prometheus `1.1.4`; do not add another version or upgrade the stack. If your accepted `pom.xml` differs, inspect its dependency management before changing anything else. Actuator supplies operational endpoints; the registry makes Micrometer metrics available in Prometheus format.

## Step 5 — Expose only the required local operational endpoints

In `src/main/resources/application.properties`, add:

```properties
management.endpoints.web.exposure.include=health,info,prometheus
management.endpoint.health.show-details=never
```

Do not expose `*`, `env`, `heapdump`, `mappings` or unrelated endpoints. The URL includes the existing `/petclinic/` servlet context unless your accepted configuration differs. Endpoint exposure and authorisation are separate: HTTP `401` or `403` is an access-rule result, not proof that Actuator is absent. Preserve the team's security boundary and verify HTTP responses in Step 7.

## Step 6 — Verify the application and rebuild the accepted image

```bash
./mvnw --batch-mode clean verify
docker build --tag ct417-petclinic:week-11 .
```

On PowerShell, use `.\mvnw.cmd --batch-mode clean verify`; the Docker command is the same. Maven must pass and produce the current executable JAR. The **accepted Week 5 Dockerfile** packages that checked JAR; check its `COPY` path against the actual artefact before building. Do not redesign the image or build source inside it. If Docker cannot find the JAR, inspect Maven output, `target/`, Dockerfile and `.dockerignore` rather than changing the exercise.

## Step 7 — Inspect health, info and metrics directly

Start one temporary instrumented container:

```bash
docker run --detach --rm \
  --name ct417-petclinic-week11 \
  --publish 127.0.0.1:9966:9966 \
  ct417-petclinic:week-11
```

On PowerShell, put this `docker run` command on one line. Wait for startup and inspect logs if needed:

```bash
docker logs ct417-petclinic-week11
curl --include http://localhost:9966/petclinic/actuator/health
curl --include http://localhost:9966/petclinic/actuator/info
curl --include http://localhost:9966/petclinic/actuator/prometheus
```

Use `curl.exe` on PowerShell. On the inherited local route, expect HTTP `200`: health reports `{"status":"UP"}`, info has bounded build information, and Prometheus returns text metrics. Check **status and body**. For `404`, inspect context path, dependency and exposure; for `401`/`403`, inspect accepted security; for refused connections, inspect startup and port mapping. A healthy Actuator response alone does not prove the business API works.

## Step 8 — Generate a business request and identify its metric

```bash
curl --include http://localhost:9966/petclinic/api/owners
curl http://localhost:9966/petclinic/actuator/prometheus
```

Use `curl.exe` on PowerShell. Find the owners request in the emitted HTTP timer. The original validated Boot 2.1.5 example uses `http_server_requests_seconds_count` with labels such as `method="GET"`, `status="200"`, `outcome="SUCCESS"`, `exception="None"` and `uri="/api/owners"`. **Confirm the metric name and actual labels in your output**; do not copy an example value into evidence. The context path is in the request URL but may not appear in the `uri` label.

The `_count` series is a **cumulative count**, not requests per second. `rate(counter[1m])` estimates change per second over a one-minute window. Record one real sample and explain that distinction before writing dashboard queries. If no owners series appears, first check that the request succeeded, then inspect metrics and labels; do not invent a series.

## Step 9 — Create the Prometheus scrape configuration

Create `observability/prometheus.yml`:

```yaml
global:
  scrape_interval: 5s

scrape_configs:
  - job_name: petclinic
    metrics_path: /petclinic/actuator/prometheus
    static_configs:
      - targets: ["petclinic:9966"]
```

`petclinic` is the Compose **service name** reachable inside its default network; `9966` is the container's internal port. `localhost` inside Prometheus would mean Prometheus itself. The five-second interval is deliberately short for classroom observation. Keep the metrics path aligned with the HTTP response verified in Step 7.

## Step 10 — Define the bounded local Compose topology

Before starting Grafana, create directories required by its read-only bind mounts. On macOS/Linux:

```bash
mkdir -p observability/grafana/provisioning/datasources \
  observability/grafana/provisioning/dashboards \
  observability/grafana/dashboards
```

On PowerShell:

```powershell
New-Item -ItemType Directory -Force observability/grafana/provisioning/datasources, observability/grafana/provisioning/dashboards, observability/grafana/dashboards
```

Stop the temporary standalone container so port `9966` is free:

```bash
docker stop ct417-petclinic-week11
```

Create `compose.observability.yml` in the repository root:

```yaml
services:
  petclinic:
    build: .
    image: ct417-petclinic:week-11
    ports:
      - "127.0.0.1:9966:9966"

  prometheus:
    image: prom/prometheus:v3.14.0
    command:
      - --config.file=/etc/prometheus/prometheus.yml
    volumes:
      - ./observability/prometheus.yml:/etc/prometheus/prometheus.yml:ro
    ports:
      - "127.0.0.1:9090:9090"
    depends_on:
      - petclinic

  grafana:
    image: grafana/grafana:13.2.0
    environment:
      GF_SECURITY_ADMIN_USER: admin
      GF_SECURITY_ADMIN_PASSWORD: admin
      GF_USERS_ALLOW_SIGN_UP: "false"
    volumes:
      - ./observability/grafana/provisioning:/etc/grafana/provisioning:ro
      - ./observability/grafana/dashboards:/var/lib/grafana/dashboards:ro
    ports:
      - "127.0.0.1:3000:3000"
    depends_on:
      - prometheus
```

This preserves the wiki's three-service topology and pinned classroom images. Host bindings keep each UI local; the services communicate on Compose's default network. `depends_on` gives start **order**, not readiness. If an image cannot be pulled on your machine, capture the exact Docker error in the Issue and check the approved image/tag before substituting anything. The `admin` values are disposable local demonstration credentials only.

## Step 11 — Start the stack and verify its target

```bash
docker compose -f compose.observability.yml config
docker compose -f compose.observability.yml up --detach --build
docker compose -f compose.observability.yml ps
```

The `config` check catches malformed Compose YAML or paths before startup. Open `http://localhost:9090/targets` and, in Prometheus's query view, run:

```promql
up{job="petclinic"}
```

After PetClinic startup and a scrape, expect **one** PetClinic target with `up=1`. If it remains `0`, inspect the target's error, `docker compose -f compose.observability.yml logs --tail 100 petclinic prometheus`, internal target `petclinic:9966`, the `/petclinic/actuator/prometheus` path and accepted access rules. `up=1` establishes successful **scraping**; it does not establish that `/petclinic/api/owners` works.

## Step 12 — Ask the four original PromQL questions

Generate a few successful owners requests over more than one scrape interval, then run these in Prometheus. Compare series names and labels with Step 8 and adjust a query **only if real emitted metrics require it**.

| Question | PromQL | Meaning and limit |
|---|---|---|
| Can Prometheus scrape PetClinic? | `up{job="petclinic"}` | `1` is scrape success; `0` is failure. |
| How quickly are API requests completing? | `sum(rate(http_server_requests_seconds_count{job="petclinic", uri=~"/api/.*"}[1m]))` | API request rate per second, not total count. |
| Are recorded API requests returning 5xx? | `sum(rate(http_server_requests_seconds_count{job="petclinic", status=~"5..", uri=~"/api/.*"}[1m])) or vector(0)` | Observed server-error rate. Check `up` and metric presence too: zero alone cannot prove the API is healthy. |
| Is average API response time changing? | `sum(rate(http_server_requests_seconds_sum{job="petclinic", uri=~"/api/.*"}[1m])) / sum(rate(http_server_requests_seconds_count{job="petclinic", uri=~"/api/.*"}[1m]))` | Mean duration in seconds, **not** a percentile; no recent requests can produce no useful value. |

The one-minute window supports a short classroom experiment, not a production performance claim. Record the four observed results and any no-traffic or missing-series condition in the Issue or PR. Do not label an empty graph as zero requests or a passing health check.

## Step 13 — Provision Prometheus as Grafana's data source

Create `observability/grafana/provisioning/datasources/prometheus.yml`:

```yaml
apiVersion: 1

datasources:
  - name: Prometheus
    type: prometheus
    uid: prometheus
    access: proxy
    url: http://prometheus:9090
    isDefault: true
    editable: false
```

Restart Grafana to load the new file:

```bash
docker compose -f compose.observability.yml restart grafana
```

Open `http://localhost:3000`, sign in with disposable local credentials, and confirm the provisioned **Prometheus** data source can query `up{job="petclinic"}`. Grafana uses `http://prometheus:9090` because it is **inside** the Compose network; `http://localhost:9090` there would address Grafana's own container. If the data source fails, inspect Grafana and Prometheus logs and the URL before adding any exporter or second data source.

## Step 14 — Build exactly four decision-focused dashboard panels

Create one Grafana dashboard with these panels, using the four queries from Step 12:

1. **PetClinic scrape reachability** — `up{job="petclinic"}`; investigate when it becomes `0`.
2. **API request rate** — the filtered request `_count` rate; confirm traffic before interpreting a trend.
3. **API 5xx rate** — the `5..` status rate; investigate a rise with HTTP and logs.
4. **Mean API response time** — `_sum` rate divided by `_count` rate; interpret only under comparable traffic.

Use clear names and correct time units: requests/second for rates and seconds (or a correctly converted display unit) for duration. Generate real owners requests and check the traffic panel responds. Do not add a saturation panel, unrelated exporters, or every available metric. A graph is useful only when you can explain what it measures and cannot prove.

## Step 15 — Version the dashboard and its provider

Export the completed dashboard JSON from Grafana to:

```text
observability/grafana/dashboards/petclinic-dashboard.json
```

Create `observability/grafana/provisioning/dashboards/dashboards.yml`:

```yaml
apiVersion: 1

providers:
  - name: CT417
    folder: CT417
    type: file
    disableDeletion: true
    editable: false
    options:
      path: /var/lib/grafana/dashboards
```

Ensure exported panels reference the provisioned Prometheus data source (`uid: prometheus`), then restart Grafana:

```bash
docker compose -f compose.observability.yml restart grafana
```

Confirm the **repository version** appears in Grafana's `CT417` folder with all four panels and live data. If it does not, inspect provider/data-source paths and Grafana logs; a dashboard visible only in your temporary UI session is not yet reproducible evidence.

## Step 16 — State the limited SLI, SLO and error budget

In the Week 11 Issue or linked PR, record the original practical's narrow objective:

- **SLI specification:** Prometheus can scrape the PetClinic metrics interface.
- **SLI implementation:** proportion of observed scrapes where `up{job="petclinic"} == 1` during the selected classroom window. Query: `100 * avg_over_time(up{job="petclinic"}[5m])`.
- **Classroom SLO:** at least **99%** of observed scrape samples in that bounded window are reachable.
- **Error budget:** the remaining **1%** of samples under that same definition.

This is a synthetic classroom measure, not a production SLO or service-level agreement. A successful scrape does **not** prove business availability or correctness. A short five-minute window and five-second scrapes make individual failed samples consequential; state the observed window and avoid claiming general reliability from it.

## Step 17 — Write the specific runbook

Create `observability/runbook.md` with **four headings only**:

```markdown
## Signal

## Checks

## Recovery

## Verification
```

Under **Signal**, say what changes in scrape reachability, health and the owners request. Under **Checks**, give the exact Compose state/log, Prometheus target, dashboard and direct request checks that separate a stopped service from a bad metric or broken business route. Under **Recovery**, restart **only PetClinic** for this experiment. Under **Verification**, require health `UP`, owners HTTP `200` and `up=1` after a new scrape. Keep the guidance short enough to follow during the experiment; this is not a general incident-management manual.

## Step 18 — Run the one controlled local failure

Keep Prometheus and Grafana running. Stop **only** PetClinic:

```bash
docker compose -f compose.observability.yml stop petclinic
```

Owners and health requests should become unavailable. After the next five-second scrape, the Prometheus target and reachability panel should show `up{job="petclinic"}=0`. The SLI query should eventually reflect failed samples in its five-minute window. Record when you stopped the service and what each interface showed; do not add another fault injection. If `up` does not change, confirm the query's job label, target and time range before drawing a conclusion.

## Step 19 — Diagnose with complementary evidence

```bash
docker compose -f compose.observability.yml ps
docker compose -f compose.observability.yml logs --tail 100 petclinic
curl --include http://localhost:9966/petclinic/api/owners
```

Use `curl.exe --include ...` on PowerShell. Also inspect `http://localhost:9090/targets` and Grafana's reachability panel. `docker compose ps` should show PetClinic stopped while monitoring remains up; the direct request should fail; the target should show a failed scrape. Logs may simply show an orderly shutdown because **you intentionally stopped the service**. Do not invent an application crash or infer cause from `up=0` alone. Record symptom, evidence that narrows it to this controlled stop, and the action your runbook prescribes.

## Step 20 — Recover only PetClinic and verify independently

```bash
docker compose -f compose.observability.yml start petclinic
```

Wait for startup and a new Prometheus scrape; do not restart the whole stack. Check all three independent observations:

```bash
curl --include http://localhost:9966/petclinic/actuator/health
curl --include http://localhost:9966/petclinic/api/owners
```

Use `curl.exe` on PowerShell. Health must report `UP`, the owners endpoint must return HTTP `200` with its accepted behaviour, and `up{job="petclinic"}` must return `1` after the next scrape. Inspect the dashboard across the failure/recovery interval. If one check remains wrong, recovery is **not yet verified**: inspect the endpoint, logs, target error or time range. Record all three results and the fact that Prometheus/Grafana stayed running throughout.

## Step 21 — Inspect the complete focused diff

```bash
git status
git diff --check
git diff
```

Expected tracked changes are limited to `pom.xml`, `src/main/resources/application.properties`, `compose.observability.yml`, `observability/prometheus.yml`, Grafana provisioning, `petclinic-dashboard.json`, and `observability/runbook.md`, plus only configuration genuinely needed by your accepted repository. Inspect **new untracked files** directly or after staging; `git diff` alone does not display them. Check that no real credential, generated build artefact, unrelated feature, public monitoring binding or unrelated CI change is present. Accepted CR-02/CR-03 behaviour and Week 10 improvement must remain intact.

Run the full regression check again after final edits:

```bash
./mvnw --batch-mode clean verify
```

On PowerShell use `.\mvnw.cmd --batch-mode clean verify`. Record `BUILD SUCCESS` and existing relevant regression results. If verification fails, diagnose the change and rerun affected checks; do not weaken earlier tests to force Green.

## Step 22 — Commit, push and open the linked pull request

When the diff and checks are sound:

```bash
git add -A
git diff --staged --check
git diff --staged
git commit -m "Add bounded PetClinic observability"
git push -u origin week11-observability
```

Substitute your focused branch name if different. Review staged paths before committing. Open one PR linked to the Week 11 Issue. Keep evidence concise: current JAR/image and startup result, HTTP health/info/metrics and owners status, actual timer name/labels, four query observations and four-panel dashboard, bounded SLI/SLO/error-budget interpretation, PetClinic-only stop, diagnosis, triple recovery check, and full Maven/CI result. Link the versioned runbook and explain local-only exposure. Do not paste full logs or create a second report.

For **pairs**, the other student reviews the PR. For **individuals**, make a separate bounded self-review pass and record it in the PR. Check:

- Are Actuator endpoints narrowly exposed without weakening accepted security?
- Do scrape target, context path, host/container ports, real metric labels and Grafana data-source address match the running system?
- Do exactly four panels answer the original questions, and is the SLI/SLO limitation honest?
- Does the runbook match the controlled failure and recovery actually observed?
- Were PetClinic alone stopped and restarted, with health, owners and `up` all checked after recovery?
- Did instrumentation preserve accepted product behaviour, tests, contracts and Week 10 work?

Resolve findings on the same PR, rerun affected checks and confirm the final PR revision has green CI.

## Step 23 — Merge the accepted green revision

Merge only after review and independent CI are Green. Then:

```bash
git switch main
git pull --ff-only
git status
```

> **Expected result:** clean `main` contains accepted Week 10 work plus bounded instrumentation, local three-service configuration, versioned four-panel dashboard, limited SLI/SLO, runbook and verified stop/recovery route. If CI fails after merge, correct it through the normal focused branch, PR and review route before submission.

You may stop the local stack with `docker compose -f compose.observability.yml down` **after** recording recovery evidence; this does not change accepted repository work.

## Step 24 — Submit Checkpoint 10

Submit only after accepted work is on `main` and CI is Green.

In the assigned Classroom50 PetClinic repository on GitHub:

1. Open **Actions**.
2. Select **Submit CT417 Checkpoint**.
3. Select **Run workflow**.
4. For **Checkpoint week**, select **11**.
5. Ensure **main** is selected.
6. Select **Run workflow**.

The exact UI path is:

```text
Actions
→ Submit CT417 Checkpoint
→ Run workflow
→ Checkpoint week: 11
→ main
→ Run workflow
```

The course checkpoint number is **Checkpoint 10**; the workflow week selector is **11**, not `10`.

The expected tag is:

```text
checkpoint-week-11
```

> **Expected result:** the submission workflow completes successfully and `checkpoint-week-11` identifies the submitted `main` revision recorded by Classroom50.

### Resubmission before the deadline

If corrections are required before the deadline:

1. make the correction through the normal focused branch, pull-request and peer/self-review workflow;
2. merge the accepted correction to `main`;
3. confirm that CI is Green for the corrected `main` revision; and
4. run **Submit CT417 Checkpoint** again with **Checkpoint week: 11** and **main** selected.

The existing generic submission workflow moves the same `checkpoint-week-11` tag to the latest submitted `main` revision. Do not create a differently named replacement tag.

## Final checklist

- [ ] I used my persistent assigned PetClinic repository, began from clean accepted Week 10 `main`, and confirmed JDK 11, Maven verification and green CI.
- [ ] Accepted CR-02/CR-03 behaviour, contracts, tests and Week 10 maintainability improvement remain intact.
- [ ] I created one Week 11 Issue and focused branch, and inspected the pre-instrumentation runtime and owners response.
- [ ] I added only Boot-managed Actuator and Prometheus registry dependencies and exposed only `health`, `info` and `prometheus` locally.
- [ ] The checked current JAR was packaged through the accepted Dockerfile; the instrumented container returned expected health, info and metrics HTTP responses.
- [ ] A real owners request produced a confirmed timer series; I distinguished cumulative count from rate.
- [ ] Prometheus scraped `petclinic:9966` at `/petclinic/actuator/prometheus`, and I inspected its target and all four PromQL questions.
- [ ] Grafana used provisioned `http://prometheus:9090`; exactly four decision-focused panels were exported and loaded from versioned JSON.
- [ ] I recorded the bounded scrape-reachability SLI, 99% classroom SLO, 1% error budget and their limits.
- [ ] The concise four-heading runbook names signal, checks, PetClinic-only recovery and triple verification.
- [ ] I stopped only PetClinic, observed failed direct requests and `up=0`, diagnosed the controlled stop with complementary evidence, and restarted only PetClinic.
- [ ] After recovery, health was `UP`, owners returned HTTP `200`, and a new scrape returned `up=1`; monitoring remained running across the interval.
- [ ] The final diff is focused, full Maven verification and existing CI are Green, and no real monitoring credential or public endpoint was committed.
- [ ] The linked PR contains concise evidence, pair peer review or individual separate self-review, resolved findings and an accepted merge to clean `main`.
- [ ] **Submit CT417 Checkpoint** completed successfully with **Checkpoint week: 11** on `main`.
- [ ] `checkpoint-week-11` identifies the submitted `main` revision recorded by Classroom50.
