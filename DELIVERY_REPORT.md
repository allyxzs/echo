# ECHO 2.2.0 — Release notes

## Corrections from 2.1.0

The GitHub Actions `Compile` step failed because `EchoVision.java` referenced
`Tile` without importing `com.echo.world.Tile`. The import is present in this
release. The screenshots also showed the Gradle cache service returning HTTP
400 and reporting that it was temporarily unavailable. CI no longer depends on
that cache: its Gradle cache is disabled and the workflow uses current action
runtimes.

## Improvements

- Compile, JUnit tests, and desktop JAR packaging run in one Gradle invocation.
- The workflow uploads the versioned `echo-2.2.0.jar` artifact.
- Project labels, Gradle version, setup script, and README now match v2.2.0.
- Removed a stale Java placeholder and corrected asset setup so it no longer
  calls generator scripts that are not included in the ZIP.
- The packaging script now places the project files at the ZIP root for a
  clean repository import.

## Verification notes

The asset and README validators are included and run in CI before Gradle. This
workspace does not contain a Java compiler or Gradle installation, so a local
Gradle compilation could not be run here. GitHub Actions will perform the full
compile, test, and desktop packaging sequence after the ZIP is pushed.

## Requirements

- Java 17+
- OpenGL 2.0+ capable GPU
- Linux, Windows, or macOS

See `README.md` for project and gameplay details.
