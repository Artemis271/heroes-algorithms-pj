# Heroes — итоговый проект по алгоритмам

В проекте реализованы четыре алгоритма для пошаговой игры Heroes. Реализации используют интерфейсы библиотеки `heroes_task_lib`.

## Реализованные алгоритмы и сложность

- **Генерация армии (`GeneratePresetImpl.generate`)**. Шаблоны юнитов сортируются по убыванию отношения атаки к стоимости, затем здоровья к стоимости. Армия заполняется в этом порядке с ограничением не более 11 юнитов каждого типа и с соблюдением бюджета. Сложность: `O(k log k + m)`, где `k` — число типов юнитов, `m` — число добавленных юнитов.
- **Симуляция боя (`SimulateBattleImpl.simulate`)**. В начале каждого раунда живые юниты сортируются по атаке. Юниты атакуют по очереди; погибшие пропускаются, а оставшиеся юниты могут завершить очередь. Сложность одного раунда: `O(n log n + a)`, где `n` — число юнитов, `a` — число атак. Для `R` раундов: `O(R · n log n + A)`, где `A` — общее число попыток атаки.
- **Выбор доступных целей (`SuitableForAttackUnitsFinderImpl.getSuitableUnits`)**. За два прохода по спискам находится передний живой юнит в каждом ряду. Сложность: `O(u)` по времени и `O(r)` по дополнительной памяти, где `u` — число юнитов, `r` — число рядов.
- **Поиск пути (`UnitTargetPathFinderImpl.getTargetPath`)**. Используется BFS по игровому полю с восемью направлениями движения, включая диагонали. Живые юниты учитываются как препятствия. Сложность: `O(WIDTH · HEIGHT + u)` по времени и памяти, где `u` — число юнитов.

## Проверка

В исходном архиве есть JAR библиотеки, но нет Gradle-скрипта и готового набора тестов. Для сборки и smoke-проверок используется JDK 21, уже установленный в окружении Windows.

```powershell
$project = 'C:\Users\Artemis\Documents\HeroesProject\heroes_student_task'
$lib = Join-Path $project 'libs\heroes_task_lib-1.0-SNAPSHOT.jar'
$classes = Join-Path $project 'build\classes'
$tests = Join-Path $project 'build\test-classes'
New-Item -ItemType Directory -Force -Path $classes, $tests | Out-Null
$src = Get-ChildItem (Join-Path $project 'src\programs') -Filter *.java | ForEach-Object FullName
$test = Join-Path $project 'src\test\java\programs\AlgorithmSmokeTest.java'
& 'C:\Program Files\Java\jdk-21.0.11\bin\javac.exe' -encoding UTF-8 -cp $lib -d $classes $src
& 'C:\Program Files\Java\jdk-21.0.11\bin\javac.exe' -encoding UTF-8 -cp "$lib;$classes" -d $tests $test
& 'C:\Program Files\Java\jdk-21.0.11\bin\java.exe' -cp "$lib;$classes;$tests" com.heroes_task.programs.AlgorithmSmokeTest
```

Собранный JAR проекта находится в `heroes_student_task.jar`. Для запуска игры скопируйте его в `heroes\jars\obf.jar`.
