# Week 2 — Inherited System Audit

## Baseline
- Repository: The Classroom50-assigned private repository `ct417-software-engineering-iii-petclinic-engineering-project-evankurlan`, generated from Spring PetClinic REST `v2.1.5` at upstream commit `2cd2f9c7a3eee55d7c6d09fa100e02341ae27070` as recorded in `CT417_BASELINE.md`.
- Runtime: Spring Boot `2.1.5.RELEASE` run on JDK 11 (Eclipse Adoptium `11.0.32`), serving on port `9966` under the `/petclinic/` context path.
- Build/test state: The Week 1 readiness baseline established that the inherited Maven build and test suite run on JDK 11, and this checkpoint made no changes that would affect them.

## Request traced
- Request: `GET /api/visits`, reached at `http://localhost:9966/petclinic/api/visits` on the running application.
- Controller: `VisitRestController#getAllVisits` handles the request via the class-level `@RequestMapping("api/visits")` and a method-level `GET` mapping on `""`, and calls `clinicService.findAllVisits()`.
- Service contract: `ClinicService#findAllVisits` is the interface method the controller depends on, declared as returning `Collection<Visit>`.
- Service implementation: `ClinicServiceImpl#findAllVisits` fulfils the contract by returning `visitRepository.findAll()`.
- Repository: `VisitRepository#findAll` is the persistence boundary interface, with JDBC and JPA implementations selected by the active Spring profile.

## Behavioural evidence
- Relevant test: `VisitRestControllerTests#testGetAllVisitsSuccess` in `src/test/java/org/springframework/samples/petclinic/rest/VisitRestControllerTests.java`.
- What this test supports: With `ClinicService` replaced by a `@MockBean` stubbed to return two visits, a `GET /api/visits/` request through a standalone `MockMvc` returns HTTP 200, a JSON UTF-8 content type, and the expected visit ids and descriptions.
- What it does not establish: Because the service is mocked, the test says nothing about `ClinicServiceImpl`, `VisitRepository`, the database, or the live application's routing, context path or security configuration.

## Repository orientation
- Build definition: `pom.xml` defines the Maven build with `spring-boot-starter-parent` `2.1.5.RELEASE` as its parent, and the Maven wrapper (`mvnw`/`mvnw.cmd`) runs it.
- Runtime configuration: `src/main/resources/application.properties` activates the `hsqldb,spring-data-jpa` profiles, sets port `9966` and context path `/petclinic/`, and disables security with `petclinic.security.enable=false`.
- REST code: The REST controllers live in `src/main/java/org/springframework/samples/petclinic/rest`, alongside the `service` and `repository` packages they depend on.
- Tests: Automated tests live under `src/test/java`, including controller tests in the `rest` package that use mocked services and `MockMvc`.
- Inherited CI: `.travis.yml` is a legacy Travis CI configuration that only declares `language: java` and `jdk: oraclejdk8`.

## Initial engineering observations
- Observation: The inherited CI configuration targets a different Java version from the CT417 runtime.
  - Evidence: `.travis.yml` specifies `jdk: oraclejdk8`, whereas `CT417_BASELINE.md` sets JDK 11 as the controlled teaching runtime.
- Observation: `getAllVisits` returns HTTP 404 rather than 200 with an empty list when there are no visits.
  - Evidence: `VisitRestController.java` returns `HttpStatus.NOT_FOUND` when `visits.isEmpty()`, and `VisitRestControllerTests#testGetAllVisitsNotFound` asserts this behaviour.
- Observation: The endpoint carries a role-based security annotation that is inactive in the default configuration.
  - Evidence: `getAllVisits` is annotated `@PreAuthorize("hasRole(@roles.OWNER_ADMIN)")`, while `application.properties` sets `petclinic.security.enable=false`.
