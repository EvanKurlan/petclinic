# ADR-001 — Give Visit operations a narrow service interface

- **Status:** Accepted (drafted before implementation; consequences confirmed after verification)
- **Date:** 2026-12-08
- **Related:** CR-01 #<CR-01 issue>, Week 7 Issue #<week 7 issue>

## Context

CR-01 asks for each visit to be assignable to a veterinarian and for that assignment to be visible with the visit. If implemented, Visit behaviour will need to coordinate with Vet data. This raises the question of where that behaviour should live.

Today every REST controller depends on `ClinicService`. The interface describes itself as a facade giving "all controllers a single point of entry", and it exposes 33 operations across Pet, Visit, Vet, Owner, PetType and Specialty. `ClinicServiceImpl` takes all six repositories in its constructor and holds the transaction and cache annotations.

Observed on `main` `f0ed3e3`:

- `VisitRestController` uses 4 operations (`findAllVisits`, `findVisitById`, `saveVisit`, `deleteVisit`) but depends on all 33.
- `VisitRestController` is the only production caller of the Visit operations.
- The Visit operations use only `VisitRepository`. The implementation depends on `VetRepository` in source, but Visit requests never call it.
- `Visit` has no Vet relationship yet.

If CR-01's Visit–Vet behaviour were added to `ClinicService`, the interface would grow further, and every controller would depend on the larger surface.

## Decision

Introduce a `VisitService` interface containing only the Visit operations: `findVisitById`, `findAllVisits`, `findVisitsByPetId`, `saveVisit` and `deleteVisit`.

- `ClinicService` extends `VisitService`, so existing callers and `ClinicServiceImpl` are unaffected.
- `VisitRestController` depends on `VisitService` instead of `ClinicService`.
- `VisitRestControllerTests` is left unchanged. It keeps `@MockBean ClinicService`, which still satisfies the controller's `VisitService` field. Mocking `VisitService` instead would replace the single `ClinicServiceImpl` bean with a mock implementing only `VisitService`, which would break the other controllers in that full-context test.

The same `ClinicServiceImpl` bean serves both types. Transactions, repositories and REST behaviour are unchanged.

This puts a boundary where CR-01 creates pressure: on the Visit side, for its only production caller. It does so without moving implementation code. Future Visit–Vet coordination has a focused contract to grow in.

## Alternatives considered

1. **Keep the existing `ClinicService` boundary.** This has no cost or risk now. However, the Visit controller keeps depending on six domain areas, and CR-01 would add to an already broad interface. This remains the fallback if the change proves not worth its cost.
2. **Extract a separate `VisitServiceImpl` that owns `VisitRepository`.** This gives the strongest Visit cohesion. However, it moves the methods and their transaction annotations, and it needs either delegation from `ClinicServiceImpl` or changes to callers. It also means more test wiring. The regression risk and diff size are too large for one bounded change.
3. (Rejected outright) A separate deployed Visit service: not appropriate. The application stays a single Spring Boot app.

## Consequences

*Confirmed after implementation:* `clean verify` on JDK 11 ran 169 tests with 0 failures. The same three requests returned the same status codes and byte-identical bodies before and after the change.

**Verdict:** a modest but real improvement. The controller's dependency is genuinely narrower and CR-01 has a focused home. The implementation's coupling is unchanged. The cost is one interface and no moved code, so the change is worth keeping.

**Easier**
- `VisitRestController`'s dependency shrinks from 33 operations to 5.
- CR-01 Visit behaviour has a clear contract to extend without widening the dependency of the Owner, Pet, Vet, PetType and Specialty controllers.


**Harder / introduced**
- One more interface, plus an inheritance link from `ClinicService`.
- Readers must notice that one bean satisfies both types.
- If a second `VisitService` implementation is ever added, Spring injection becomes ambiguous.
- The controller test still mocks the broad `ClinicService`, so the narrowing is visible in production code but not in that test's wiring.

**Unchanged**
- `ClinicServiceImpl` still depends on all six repositories. Coupling is narrowed for the controller, not removed from the implementation.
- REST paths, payloads and status codes are unchanged. Before and after the change, `GET /api/visits/1` returned 200, `/api/visits/999` returned 404, and `/api/vets` returned 200 with 6 vets.

**Not decided here:** how a Visit references a Vet (CR-01 implementation), and whether `ClinicServiceImpl` should later be split.
