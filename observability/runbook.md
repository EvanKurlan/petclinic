## Signal

PetClinic is unavailable when these change together:

- **Scrape reachability:** `up{job="petclinic"}` falls from `1` to `0` after the next five-second scrape.
- **Health:** `/petclinic/actuator/health` stops returning HTTP `200` with `{"status":"UP"}`.
- **Owners request:** `/petclinic/api/owners` stops returning HTTP `200`.

`up=0` shows only that scraping failed. It does not show why.

## Checks

Run commands from the repository root. On macOS or Linux, use `curl` instead of `curl.exe`.

1. Check container state and recent logs:

   ```bash
   docker compose -f compose.observability.yml ps --all
   docker compose -f compose.observability.yml logs --tail 100 petclinic
   ```

2. Request the application directly:

   ```bash
   curl.exe --include http://localhost:9966/petclinic/actuator/health
   curl.exe --include http://localhost:9966/petclinic/api/owners
   ```

3. Read the PetClinic target's state and error at <http://localhost:9090/targets>.
4. Open the [PetClinic Observability dashboard](http://localhost:3000/d/petclinic-observability) and note when **PetClinic scrape reachability** changed.

| Container | Health | Owners | `up` | Likely problem |
|---|---|---|---|---|
| Exited | Fails | Fails | `0` | PetClinic is stopped: follow Recovery |
| Running | `UP` | `200` | `0` | Scraping: check the target error, metrics path and `observability/prometheus.yml` |
| Running | `UP` | Fails | `1` | Business route: check the response and PetClinic logs |

An orderly shutdown in the logs is consistent with a deliberate stop, not a crash.

## Recovery

If PetClinic is stopped, start only that service:

```bash
docker compose -f compose.observability.yml start petclinic
```

Keep Prometheus and Grafana running. Do not run `docker compose down`: it removes the monitoring history.

## Verification

Wait for PetClinic to start and for a new scrape. Recovery is verified only when all three checks pass:

1. `curl.exe --include http://localhost:9966/petclinic/actuator/health` returns HTTP `200` and `{"status":"UP"}`.
2. `curl.exe --include http://localhost:9966/petclinic/api/owners` returns HTTP `200` and owner data.
3. `up{job="petclinic"}` returns `1` at <http://localhost:9090/query>.

If any check fails, recovery is not verified: return to Checks. The five-minute SLI stays below 100% until the failed scrapes leave its window.
