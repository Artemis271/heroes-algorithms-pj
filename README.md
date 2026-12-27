# Heroes student task

Four implementations for `heroes_task_lib`: army preset generation, battle simulation, front-unit selection, and shortest-path search.

## Complexity

- `GeneratePresetImpl.generate`: `O(k log k + m)` time and `O(m)` output space, where `k` is the number of unit types and `m` is the number of selected units. Each type is capped at 11.
- `SuitableForAttackUnitsFinderImpl.getSuitableUnits`: `O(u)` time and `O(r)` auxiliary space, where `u` is the number of units and `r` is the number of distinct battlefield rows in the input. It makes two linear passes and keeps one front x-coordinate per row.
- `UnitTargetPathFinderImpl.getTargetPath`: `O(WIDTH * HEIGHT + u)` time and `O(WIDTH * HEIGHT + u)` space. BFS explores each cell at most once; diagonal moves are allowed.
- `SimulateBattleImpl.simulate`: each round sorts living units in `O(n log n)` and processes each scheduled turn once. Total cost is `O(R * n log n + a)`, where `R` is the number of rounds and `a` is the number of attack attempts. The number of rounds depends on unit health and attack values.

## Compile and run the smoke checks on Windows

The supplied archive contains the library JAR but no Gradle build file or test framework. These commands use the installed JDK and the included library directly:

```powershell
$project = 'C:\Users\Artemis\Documents\HeroesProject\heroes_student_task'
$lib = Join-Path $project 'libs\heroes_task_lib-1.0-SNAPSHOT.jar'
$classes = Join-Path $project 'build\classes'
$tests = Join-Path $project 'build\test-classes'
$src = Get-ChildItem (Join-Path $project 'src\programs') -Filter *.java | ForEach-Object FullName
$test = Join-Path $project 'src\test\java\programs\AlgorithmSmokeTest.java'
& 'C:\Program Files\Java\jdk-21.0.11\bin\javac.exe' -encoding UTF-8 -cp $lib -d $classes $src
& 'C:\Program Files\Java\jdk-21.0.11\bin\javac.exe' -encoding UTF-8 -cp "$lib;$classes" -d $tests $test
& 'C:\Program Files\Java\jdk-21.0.11\bin\java.exe' -cp "$lib;$classes;$tests" com.heroes_task.programs.AlgorithmSmokeTest
```