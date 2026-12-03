# ECHO 2.5.0 — CI corrections

## Root causes fixed

The 2.2.0 workflow stopped in its combined Gradle step. A direct Java compile
and execution of the bundled JUnit suite exposed the remaining failures:

- `Prop` used `Assets` without importing it.
- Screens called `AudioManager.play(name, volumeScale)`, but that overload did
  not exist.
- `SaveSystemTest` used assertions without importing them, and `AiTest`
  compared two incompatible generic `Class` types.
- AI tests bypassed `EnemyManager`, so emitted world sounds never reached the
  enemies; two sound stimuli were also outside their intended thresholds.
- The negative-coordinate collision check treated `-4` pixels as tile zero
  because Java truncates negative floats toward zero.
- The Listener test expected one exact calm state despite its normal idle and
  patrol cycle.

These code and test issues are corrected. Gradle is updated from 8.10.2 to
9.9.3, and CI reports compile, test, and packaging results in separate steps.

## Verification

- All core and desktop Java sources plus tests compiled with `-source 17`
  and `-target 17`.
- JUnit: **36 tests passed, 0 failed**.
- Asset and README validators passed; ZIP integrity checked.
- The Gradle distribution checksum is pinned and verified by the wrapper
  bootstrap before extraction.

The full Gradle task graph and desktop fat-JAR packaging were not run here;
GitHub Actions will report these as separate steps on the next push.
