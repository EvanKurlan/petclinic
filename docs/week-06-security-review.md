# Week 6 — Security Review

## Scope
- **Revision reviewed:** `92f992f6bc67a63214ac8fe6683983b37ceeec44` (branch `week06-security-review`, accepted Week 5 `main` plus `security.yml`; no application changes).
- **Runtime/deployment assumption:** local CT417 deployment only — the Week 5 image (`eclipse-temurin:11-jre-jammy`, JRE 11) run with `--publish 9966:9966` on a developer machine, default profile `hsqldb,spring-data-jpa` (in-memory sample data), `petclinic.security.enable=false`. Not internet-facing; no real user data.
- **Source scope:** `src/main/java` (82 files) via Semgrep `p/java`; plus manual reading of `application.properties`, `DisableSecurityConfig.java`, `BasicAuthenticationConfig.java`.
- **Image/component scope:** the `ct417-petclinic:week-06` image built from the verified JAR — Ubuntu 22.04 OS packages and the libraries packaged in `app/petclinic.jar` (HIGH/CRITICAL only).
- **Explicit exclusions:** running-service attack testing, API documentation, architecture/API redesign, TDD overhaul, general code-smell work, observability, Kubernetes, cloud-security architecture, SBOM tooling, signing, Spring Boot modernisation, mass dependency upgrades, unrelated features.

## Security workflow
- **Workflow:** `.github/workflows/security.yml` ("Security Review"), on `pull_request` and `push` to `main`, `permissions: contents: read`; jobs `sast` and `image-security`.
- **SAST tool/version:** Semgrep `semgrep/semgrep:1.176.0`, `--config p/java --metrics=off`, source mounted read-only.
- **SCA/image tool/version:** Trivy `aquasec/trivy:0.74.0`, `image --scanners vuln --severity HIGH,CRITICAL`, run against the image built in the same job after JDK 11 `./mvnw clean verify`.
- **Initial Actions run:** <!-- TODO: paste the PR's Security Review run URL --> at revision `92f992f`.
  - `sast`: 60 rules on 82 files, **0 findings**.
  - `image-security`: Maven build and tests passed, image built; Trivy reported **0** OS findings (ubuntu 22.04) and **141** in `app/petclinic.jar` (34 CRITICAL, 107 HIGH; ~138 distinct CVEs across 26 libraries — mostly `jackson-databind` 2.9.8 (53) and `tomcat-embed-core` 9.0.19 (35)).
  - The same pinned commands were also run locally at the same revision on 2026-12-03 with identical totals.
- **What a successful workflow run establishes:** both tools executed against this exact revision; the source was scanned by the `p/java` rule set; the JAR built and passed tests; the image built; Trivy's database matched the packaged component versions listed above.
- **What it does not establish:** that PetClinic is secure. Zero Semgrep findings only means none of 60 community patterns matched — not that there are no weaknesses (it does not reason about the disabled security configuration, for example). Trivy matches *versions*, not reachable code paths, so its findings are candidates, not confirmed vulnerabilities. Findings do not fail the job by design.

## Inherited security configuration
- **Selected configuration:** `DisableSecurityConfig` is active by default; `BasicAuthenticationConfig` is not.
- **Evidence:**
  - `application.properties:36` — `petclinic.security.enable=false`.
  - `DisableSecurityConfig.java:13` — `@ConditionalOnProperty(name = "petclinic.security.enable", havingValue = "false")`; configures `.anyRequest().permitAll()` and `.csrf().disable()`.
  - `BasicAuthenticationConfig.java:18-19` — `@EnableGlobalMethodSecurity(prePostEnabled = true)` and `@ConditionalOnProperty(..., havingValue = "true")`; this is the only class with `.authenticated()` and `.httpBasic()`.
- **Context:** because method security is only enabled on the inactive class, the `@PreAuthorize` role annotations on the REST controllers are not enforced in the default configuration. Every endpoint — including create/update/delete and `POST /api/users` — is anonymous. Setting the property to `true` switches to HTTP Basic plus role checks.
- **Human/contextual observation:** see the first finding below. Semgrep did not report this, which illustrates why "0 SAST findings" is not the same as "no weakness".

## Finding / observation: Security disabled by default (all endpoints anonymous)
- **Source or tool:** human review (Step 3); not reported by Semgrep.
- **Exact evidence:** `application.properties:36`; `DisableSecurityConfig.java:13,21,23`; `BasicAuthenticationConfig.java:18-19`.
- **Classification:** confirmed configuration condition (a design choice of the sample app), not a scanner finding.
- **Exposure / reachability:** fully reachable — any client that can reach port 9966 can read, create, modify and delete owners, pets, vets, visits and users without credentials. Locally, only the developer's machine (and anything on the network if the host port is exposed) can reach it.
- **Risk / context:** low in the CT417 local deployment (in-memory demo data, reset on restart). High for any public deployment: unauthenticated data tampering and deletion, and account creation via `/api/users`.
- **Uncertainty:** whether Docker Desktop's port publishing binds to all interfaces on the host (it does by default), so a hostile LAN could reach it.
- **Decision:** Accept (for the local CT417 deployment only).
- **Rationale:** enabling authentication changes the behaviour of every endpoint and would break the inherited owners baseline (`GET /api/owners` → 200 without credentials) and existing tests; the data is synthetic. The acceptance is conditional: any non-local deployment must set `petclinic.security.enable=true` (and replace the default users) first.
- **Action:** none; condition recorded here.
- **Retest:** not applicable (no change).

## Finding / observation: CVE-2020-1938 "Ghostcat" — tomcat-embed-core 9.0.19
- **Source or tool:** Trivy, `image-security` job.
- **Exact evidence:** `org.apache.tomcat.embed:tomcat-embed-core 9.0.19` (`BOOT-INF/lib/tomcat-embed-core-9.0.19.jar`), CRITICAL, fixed in 9.0.31 — AJP file read/inclusion.
- **Classification:** vulnerable version present; **not applicable** in this deployment.
- **Exposure / reachability:** the flaw is in the AJP connector. Spring Boot's embedded Tomcat only creates the HTTP connector unless one is added in code; `grep` for `ajp`/`Connector`/`TomcatServletWebServerFactory` in `src/main` finds nothing. Running the image, the log shows `Tomcat initialized with port(s): 9966 (http)` and the container's only listening socket is 9966. No AJP port (8009) exists to reach.
- **Risk / context:** none in this deployment. It would only matter if an AJP connector were added.
- **Uncertainty:** low.
- **Decision:** Accept.
- **Rationale:** the vulnerable code path is unreachable; the version fix comes from a Tomcat/Spring Boot upgrade, which is out of scope.
- **Action:** none.
- **Retest:** not applicable.

## Finding / observation: CVE-2022-22965 "Spring4Shell" — spring-beans / spring-webmvc 5.1.7
- **Source or tool:** Trivy, `image-security` job.
- **Exact evidence:** `org.springframework:spring-beans 5.1.7.RELEASE` (also reported against `spring-webmvc` and `spring-boot-starter-web`), CRITICAL, fixed in Spring Framework 5.2.20 / 5.3.18 (Spring Boot 2.5.12+).
- **Classification:** vulnerable version present; the preconditions for the known exploit are **not met**.
- **Exposure / reachability:** the published exploit needs JDK 9+ (met: JRE 11), Spring MVC data binding of a request-parameter POJO, *and* deployment as a WAR on standalone Tomcat. PetClinic runs as an executable JAR with embedded Tomcat, and every controller method binds input with `@RequestBody` (JSON) or `@PathVariable` primitives — there are no implicit `@ModelAttribute` POJO parameters.
- **Risk / context:** low locally. The underlying class-loader binding weakness is still present in the framework, so a future form-binding endpoint or WAR packaging would change the assessment.
- **Uncertainty:** medium — other, unpublished exploitation routes for the same root cause cannot be ruled out from this review.
- **Decision:** Defer.
- **Rationale:** the only real fix is a Spring Framework 5.2.20+/Spring Boot 2.5.12+ upgrade — broad modernisation with high change risk to an application on Boot 2.1.5, explicitly out of scope. Not exploitable as known in this deployment.
- **Action:** record for the dependency-modernisation work; no change now.
- **Retest:** not applicable.

## Finding / observation: jackson-databind 2.9.8 (53 findings, e.g. CVE-2019-14379, CVE-2020-36518)
- **Source or tool:** Trivy, `image-security` job.
- **Exact evidence:** `com.fasterxml.jackson.core:jackson-databind 2.9.8` (`BOOT-INF/lib/jackson-databind-2.9.8.jar`), managed by the Spring Boot 2.1.5 parent; declared without a version in `pom.xml`.
- **Classification:** two groups.
  1. Most findings (e.g. CVE-2019-14379, CRITICAL) are polymorphic-deserialization gadget CVEs. They require default typing or `@JsonTypeInfo` on an open base type. **Not applicable here:** `grep` finds no `enableDefaultTyping`, `activateDefaultTyping` or `@JsonTypeInfo`; the `ObjectMapper`s in `BindingErrorsResponse`, `ExceptionControllerAdvice` and the custom deserializers use defaults.
  2. A few deep-nesting denial-of-service CVEs (CVE-2020-36518, CVE-2022-42003, CVE-2022-42004) need no special configuration. They are plausibly reachable: every `POST`/`PUT` endpoint accepts a `@RequestBody`.
- **Exposure / reachability:** group 1 is unreachable; group 2 is reachable by anyone who can reach port 9966, with no authentication (see the first finding).
- **Risk / context:** local impact of a crafted nested payload is a stack overflow / CPU spike that disrupts the developer's own demo instance. More significant for a public deployment.
- **Uncertainty:** medium — with 53 CVEs not every one was individually triaged; the grouping is based on the two root causes that cover them.
- **Decision:** Defer.
- **Rationale:** the DoS fixes need jackson 2.12.6.1/2.13.2.1+, a minor-version jump outside what Spring Boot 2.1 manages. Overriding it risks behaviour changes in the custom `Pet`/`Visit` deserializers and date handling for little local benefit. It belongs with the Spring Boot upgrade.
- **Action:** none now; recorded for the dependency-modernisation work.
- **Retest:** not applicable.

## Finding / observation: CVE-2022-41853 — hsqldb 2.4.1
- **Source or tool:** Trivy, `image-security` job.
- **Exact evidence:** `org.hsqldb:hsqldb 2.4.1` (`BOOT-INF/lib/hsqldb-2.4.1.jar`), CRITICAL, fixed in 2.7.1 — Java static methods callable from SQL can lead to code execution.
- **Classification:** vulnerable version present; not reachable from untrusted input.
- **Exposure / reachability:** an attacker must be able to submit SQL to HSQLDB. The active profile uses `jdbc:hsqldb:mem:petclinic` — in-process, no network listener. All data access is Spring Data JPA (default profile) or `NamedParameterJdbcTemplate` with named parameters; no endpoint passes user text into SQL.
- **Risk / context:** none identified in this deployment. HSQLDB is a demo database; production profiles (`mysql`, `postgresql`) do not use it.
- **Uncertainty:** low.
- **Decision:** Accept.
- **Rationale:** no path from HTTP input to arbitrary SQL. A version bump to 2.7.1 changes the database engine under the inherited tests for no exposure reduction.
- **Action:** none.
- **Retest:** not applicable.

## Remediation and retest summary
No code or dependency change was justified. Every selected item is either unreachable in this deployment (Ghostcat, hsqldb, jackson gadget CVEs) or can only be fixed by a Spring Boot / major dependency upgrade outside Week 6 scope (Spring4Shell, jackson DoS). The disabled-security observation is accepted only for local use. Because nothing changed, no before/after retest was produced; at `92f992f` the JDK 11 `clean verify` build passed, the image ran with `GET /petclinic/api/owners` → HTTP 200, and Week 4 CI is unchanged <!-- TODO: confirm CI check is green on the PR -->.

Not selected: `springfox-swagger-ui 2.6.1` (CVE-2019-17495, Swagger UI XSS; UI is reachable at `/petclinic/swagger-ui.html`). API-documentation work is excluded this week, so it is noted but not triaged here.
