# CT417 Week 1 — PetClinic Setup and Readiness

Complete this sequence in order. Each observation narrows a different uncertainty about the repository, toolchain, build or running application.

Week 1 is setup and readiness only. It is not one of the assessed Weeks 2–11 project checkpoints. You are establishing a known starting state, not submitting a report or changing PetClinic.

## Step 0 — Know what baseline you are trying to establish

You are not modifying PetClinic this week. The objective is to establish:

- the correct inherited repository;
- JDK 11 as the selected runtime;
- a successful inherited build and test run;
- a successfully started application; and
- one known REST observation.

> **Watch out:** Do not edit application code to make the Week 1 baseline succeed. If the untouched baseline fails, treat that as an environment or build problem to diagnose first.

## Step 1 — Verify Git is available

Run:

```bash
git --version
```

> **Expected result:** Git prints a version. The exact version is not the learning objective; this establishes only that the command-line tool is available. Git's working model and team workflow belong to Week 2.

If the command is unavailable, use the [official Git downloads](https://git-scm.com/downloads/), complete the installation guidance for your operating system, and rerun `git --version`.

## Step 2 — Verify Java 11 is selected

Check the Java runtime selected by the current terminal:

```bash
java -version
javac -version
```

> **Expected result:** The output identifies Java 11. The exact Java 11 patch release may vary. A newer JDK can remain installed; CT417 only requires that JDK 11 can be selected for this inherited baseline.

### Troubleshooting Java selection

If Java 17, 21, 25 or another version appears, select an installed JDK 11 for this terminal or project. Do not invent or copy another machine's installation path. Use the [official Temurin JDK 11 guidance](https://adoptium.net/temurin/releases/?version=11) if Java 11 is not installed, then rerun `java -version` until Java 11 is active.

Bounded platform checks:

- **macOS:** List installed JDKs with:

  ```bash
  /usr/libexec/java_home -V
  ```

  If JDK 11 is present, a terminal session can select it with:

  ```bash
  export JAVA_HOME="$(/usr/libexec/java_home -v 11)"
  export PATH="$JAVA_HOME/bin:$PATH"
  ```

- **Windows PowerShell:** Inspect the current setting and locate the selected executable with:

  ```powershell
  $env:JAVA_HOME
  Get-Command java
  ```

  Select the installed JDK 11 through the machine, shell or IDE configuration supplied for your environment; there is no universal installation path.

- **Linux:** Use the JDK-selection mechanism provided by your distribution, development environment or SDK manager.

After any change, the authoritative check for this step remains `java -version`.

## Step 3 — Obtain or open the teaching repository

The canonical teaching project is [`CS-UniversityOfGalway-Teaching/ct417-2627-petclinic`](https://github.com/CS-UniversityOfGalway-Teaching/ct417-2627-petclinic).

Use the repository URL supplied by the module team. Until that distribution route is confirmed, use this neutral command template:

```bash
git clone <YOUR-CT417-REPOSITORY-URL>
```

`<YOUR-CT417-REPOSITORY-URL>` is a placeholder, not a runnable URL. Do not guess a Classroom URL or invent a distribution mechanism.

Continue only when your assigned CT417 PetClinic repository has been cloned or opened locally.

## Step 4 — Enter the repository and verify where you are

```bash
cd <YOUR-CT417-REPOSITORY-FOLDER>
git status
git remote -v
```

`cd` places the terminal in the project. `git status` confirms that Git recognises the repository. `git remote -v` identifies the remote source or distribution configured for this copy.

> **Expected result:** Git reports a repository state, and the remote corresponds to the expected CT417 project source or confirmed distribution. This identifies the copy you are about to run; it does not yet show that the project builds.

### Troubleshooting the repository location

If Git reports `fatal: not a git repository`, the terminal is probably in the wrong directory. Locate the downloaded or cloned `ct417-2627-petclinic` folder, enter it, and repeat the checks.

## Step 5 — Inspect before running

Notice this bounded set of inherited artefacts. Do not attempt to read the whole repository or learn Maven and Spring internals today.

| Artefact | What it establishes |
|---|---|
| `CT417_BASELINE.md` | Records the teaching baseline and upstream history. |
| `pom.xml` | Describes the Maven project and its dependencies. |
| `mvnw` / `mvnw.cmd` | Provide the project-controlled Maven Wrapper entry point for macOS/Linux and Windows. |
| `.travis.yml` | Shows the inherited Travis and `oraclejdk8` assumption from the original project era. |
| `src/` | Contains the application and test source; do not modify it for the Week 1 baseline. |
| `src/main/resources/application.properties` | Contains runtime configuration including active profiles, port and context path. |

## Step 6 — Confirm which Java Maven will actually use

On macOS or Linux run:

```bash
./mvnw --version
```

On Windows run:

```powershell
.\mvnw.cmd --version
```

`java -version` tells us what the shell sees. Maven Wrapper version output also identifies the Java runtime the project build will use.

> **Expected result:** The Maven Wrapper starts successfully and its runtime information identifies Java 11. If it reports another Java version, return to Step 2, correct the environment, and repeat this command before building.

## Step 7 — Build and run the inherited tests

On macOS or Linux run:

```bash
./mvnw clean test
```

On Windows PowerShell or Command Prompt run:

```powershell
.\mvnw.cmd clean test
```

`clean` removes previous build output. `test` compiles the project and runs its inherited automated tests, giving later work a known comparison point.

> **Expected result:** Maven reports `BUILD SUCCESS`, and the inherited tests finish without failures. No fixed test count is required here. This supports the build and tested behaviours in this environment; it does not prove that every application behaviour is correct.

### Troubleshooting the build

If the untouched baseline fails, do not edit source files. Check that:

- the terminal is in the repository;
- Steps 2 and 6 both identify Java 11;
- dependency downloads were not blocked by a network problem; and
- the distributed macOS/Linux wrapper retained its executable permission.

## Step 8 — Start PetClinic

On macOS or Linux run:

```bash
./mvnw spring-boot:run
```

On Windows run:

```powershell
.\mvnw.cmd spring-boot:run
```

Keep this terminal open while the application is running. In the startup output, look for:

- the active profiles `hsqldb,spring-data-jpa`;
- server port `9966`; and
- context path `/petclinic/`.

You do not need to understand Spring profiles yet.

> **Expected result:** The application completes startup without an error and the process continues running. Startup evidence alone does not show that a particular REST route responds.

## Step 9 — Verify one known REST observation from a second terminal

Leave PetClinic running and open another terminal.

On macOS or Linux run:

```bash
curl --include http://localhost:9966/petclinic/api/owners
```

On Windows PowerShell run:

```powershell
curl.exe --include http://localhost:9966/petclinic/api/owners
```

> **Expected result:** Look for an HTTP success response and a JSON response body containing owner data. This does **not** prove the whole application is correct. It establishes one bounded known-working observation: the inherited owners endpoint responds while the baseline runs in the selected environment.

### Troubleshooting the owners endpoint

- If the connection is refused, return to the first terminal and confirm that PetClinic is still running.
- If the URL is not found, check the exact port, `/petclinic/` context path and `/api/owners` route before changing any configuration.

## Step 10 — Stop the application cleanly

Return to the terminal running PetClinic and press:

```text
Ctrl+C
```

Stopping the process deliberately returns the machine to a known state and avoids later confusion about which instance owns port `9966`. If a later startup reports that the port is already in use, check whether a previous PetClinic process is still running before changing application configuration.

## Evidence boundary

Week 1 establishes the known starting state only. It is not an assessed Weeks 2–11 project checkpoint and does not require a report, screenshots, committed readiness logs or changes to application source code. Later project weeks will preserve engineering decisions and evidence in the repository.

Use these readiness questions to make the boundary explicit:

1. **Repository:** Which CT417 PetClinic copy did I run?
2. **Runtime:** Did both the build and application use Java 11?
3. **Build and tests:** Did the untouched inherited build and tests complete successfully?
4. **Runtime behaviour:** Did `GET /petclinic/api/owners` respond from the running application?
5. **Remaining uncertainty:** What has this evidence not tested?

## Week 1 readiness checklist

- [ ] Git is available.
- [ ] Java 11 is selected by both the terminal and Maven Wrapper.
- [ ] The local repository and configured remote are the intended CT417 PetClinic copy.
- [ ] The untouched inherited build and tests complete successfully.
- [ ] PetClinic starts with the expected profiles, port and context path.
- [ ] `GET /petclinic/api/owners` returns a successful response containing owner data.
- [ ] PetClinic has been stopped cleanly, leaving port `9966` free.
