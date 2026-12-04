# Theater Management System

SE506 Object Oriented Development and Agile Practices, University of Kurdistan Hewlêr.
Team: Alan Salam Mohammed and Amanj Shexmohammed.

A box office clerk can see which seats are free for a performance, hold them for a
named patron while the patron decides, and confirm the sale, without the same seat
ever being sold twice.

## Requirements

- JDK 17 (Temurin or any OpenJDK build)
- Maven 3.9
- Bash. On Windows use Git Bash or WSL; PowerShell cannot run the gate script.

## Run the gate

From the repository root:

```bash
bash scripts/check.sh
```

The script runs `mvn --batch-mode verify`, which compiles with `--release 17` and
runs all 12 tests, and prints `Gate passed.` only after everything succeeded. It stops
at the first failure and exits non-zero. If Maven is not on your PATH:

```bash
MVN=/c/Users/alans/tools/apache-maven-3.9.16/bin/mvn bash scripts/check.sh
```

## Run the demonstration

```bash
java -cp target/classes theater.Milestone1Demo
```

Fixed synthetic data, no interaction. Run it in a fresh process to get the same
starting state.

## Where things are

| Path | What it holds |
| --- | --- |
| `src/main/java/theater` | Application classes |
| `src/test/java/theater` | JUnit 5 tests, one per acceptance example |
| `docs/evidence/` | Build logs kept as evidence, including the red and green runs |
| `scripts/check.sh` | The gate |
| `docs/` | Vision, backlog, iteration plan, agreements, decision records |
| `.github/workflows/check.yml` | The hosted run of the same gate |

## Status

US-01 to US-06 are implemented and covered by 12 passing tests. The MVP flow is
`docs/MVP-DEMO.md`. What the system does not do is listed there too, and
`docs/EVIDENCE-MAP.md` holds the honest state of each piece of milestone evidence,
including what has not run in hosted CI yet.
