package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class AlgorithmSmokeTest {
    private AlgorithmSmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        testGeneratePreset();
        testSuitableUnits();
        testTargetPath();
        testBattleQueueAndLogging();
        testRemainingTurnsAfterArmyFalls();
        System.out.println("All Heroes algorithm smoke checks passed.");
    }

    private static void testGeneratePreset() {
        List<Unit> templates = List.of(
                unit("Archer", 40, 25, 50, 0, 0),
                unit("Knight", 100, 30, 100, 0, 0),
                unit("Swordsman", 80, 20, 60, 0, 0),
                unit("Pikeman", 70, 15, 40, 0, 0));
        Army army = new GeneratePresetImpl().generate(templates, 1500);
        check(army.getPoints() <= 1500, "army exceeds budget");
        check(army.getPoints() > 0, "army is empty");
        int sum = 0;
        Set<String> names = new HashSet<>();
        Set<String> coordinates = new HashSet<>();
        Map<String, Integer> counts = new java.util.HashMap<>();
        for (Unit unit : army.getUnits()) {
            sum += unit.getCost();
            counts.merge(unit.getUnitType(), 1, Integer::sum);
            check(names.add(unit.getName()), "unit names are not unique");
            check(coordinates.add(unit.getxCoordinate() + ":" + unit.getyCoordinate()), "units overlap");
            check(unit.isAlive(), "generated unit is not alive");
        }
        check(sum == army.getPoints(), "army points do not match unit costs");
        check(counts.values().stream().allMatch(count -> count <= 11), "type limit exceeded");
        check(army.getUnits().size() <= 44, "total unit limit exceeded");
    }

    private static void testSuitableUnits() {
        List<Unit> leftX0 = new ArrayList<>();
        List<Unit> leftX1 = new ArrayList<>();
        List<Unit> leftX2 = new ArrayList<>();
        leftX0.add(unit("l0y0", 10, 1, 1, 0, 0));
        leftX1.add(unit("l1y0", 10, 1, 1, 1, 0));
        leftX2.add(unit("l2y0", 10, 1, 1, 2, 0));
        leftX0.add(unit("l0y1", 10, 1, 1, 0, 1));
        leftX1.add(unit("l1y1", 10, 1, 1, 1, 1));
        List<Unit> leftTargets = new SuitableForAttackUnitsFinderImpl()
                .getSuitableUnits(List.of(leftX0, leftX1, leftX2), true);
        check(leftTargets.size() == 2, "wrong left-army target count");
        check(leftTargets.contains(leftX2.get(0)) && leftTargets.contains(leftX1.get(1)),
                "left-army front units were not selected");

        List<Unit> rightX24 = new ArrayList<>();
        List<Unit> rightX25 = new ArrayList<>();
        List<Unit> rightX26 = new ArrayList<>();
        rightX24.add(unit("r24y0", 10, 1, 1, 24, 0));
        rightX25.add(unit("r25y0", 10, 1, 1, 25, 0));
        rightX26.add(unit("r26y0", 10, 1, 1, 26, 0));
        rightX25.add(unit("r25y1", 10, 1, 1, 25, 1));
        rightX26.add(unit("r26y1", 10, 1, 1, 26, 1));
        List<Unit> rightTargets = new SuitableForAttackUnitsFinderImpl()
                .getSuitableUnits(List.of(rightX24, rightX25, rightX26), false);
        check(rightTargets.size() == 2, "wrong right-army target count");
        check(rightTargets.contains(rightX24.get(0)) && rightTargets.contains(rightX25.get(1)),
                "right-army front units were not selected");
    }

    private static void testTargetPath() {
        Unit start = unit("start", 10, 1, 1, 1, 2);
        Unit target = unit("target", 10, 1, 1, 0, 0);
        List<Edge> path = new UnitTargetPathFinderImpl().getTargetPath(start, target, List.of(start, target));
        check(path.size() == 3, "unexpected shortest path length");
        check(path.get(0).getX() == 1 && path.get(0).getY() == 2, "path does not start at attacker");
        check(path.get(1).getX() == 0 && path.get(1).getY() == 1, "unexpected diagonal step");
        check(path.get(2).getX() == 0 && path.get(2).getY() == 0, "path does not end at target");

        Unit upper = unit("upper", 10, 1, 1, 10, 0);
        Unit lower = unit("lower", 10, 1, 1, 10, 2);
        List<Unit> wall = new ArrayList<>(List.of(upper, lower));
        for (int x = 0; x < 27; x++) {
            wall.add(unit("wall" + x, 10, 1, 1, x, 1));
        }
        check(new UnitTargetPathFinderImpl().getTargetPath(upper, lower, wall).isEmpty(),
                "path crossed a fully blocked row");
    }

    private static void testBattleQueueAndLogging() throws InterruptedException {
        Unit strong = unit("strong", 20, 10, 1, 0, 0);
        Unit weak = unit("weak", 20, 1, 1, 0, 1);
        Unit computer = unit("computer", 5, 1, 1, 24, 0);
        FixedAttackProgram strongProgram = new FixedAttackProgram(strong, computer);
        FixedAttackProgram weakProgram = new FixedAttackProgram(weak, computer);
        FixedAttackProgram computerProgram = new FixedAttackProgram(computer, strong);
        strong.setProgram(strongProgram);
        weak.setProgram(weakProgram);
        computer.setProgram(computerProgram);
        List<String> log = new ArrayList<>();
        PrintBattleLog logger = (attacker, target) -> log.add(attacker.getName());
        new SimulateBattleImpl(logger).simulate(new Army(List.of(strong, weak)), new Army(List.of(computer)));
        check(log.size() == 2, "dead unit was not removed from its turn queue");
        check("strong".equals(log.get(0)) && "weak".equals(log.get(1)), "units did not act by descending attack");
        check(!computer.isAlive(), "strong unit did not defeat computer unit");
        check(computerProgram.calls == 0, "dead computer unit still acted");
    }

    private static void testRemainingTurnsAfterArmyFalls() throws InterruptedException {
        Unit player = unit("player", 5, 1, 1, 24, 0);
        Unit computerOne = unit("computer-one", 10, 5, 1, 0, 0);
        Unit computerTwo = unit("computer-two", 10, 2, 1, 1, 0);
        FixedAttackProgram playerProgram = new FixedAttackProgram(player, computerOne);
        FixedAttackProgram firstComputerProgram = new FixedAttackProgram(computerOne, player);
        FixedAttackProgram secondComputerProgram = new FixedAttackProgram(computerTwo, player);
        player.setProgram(playerProgram);
        computerOne.setProgram(firstComputerProgram);
        computerTwo.setProgram(secondComputerProgram);
        List<String> log = new ArrayList<>();
        new SimulateBattleImpl((attacker, target) -> log.add(attacker.getName()))
                .simulate(new Army(List.of(player)), new Army(List.of(computerOne, computerTwo)));
        check(!player.isAlive(), "computer did not defeat player unit");
        check(log.size() == 2, "remaining computer turn was not completed");
        check(secondComputerProgram.calls == 1, "last computer unit did not get its turn");
    }

    private static Unit unit(String name, int health, int attack, int cost, int x, int y) {
        return new Unit(name, name, health, attack, cost, "melee", Map.of(), Map.of(), x, y);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class FixedAttackProgram extends Program {
        private final Unit target;
        private int calls;

        private FixedAttackProgram(Unit attacker, Unit target) {
            super(attacker, null, null, null);
            this.target = target;
        }

        @Override
        public Unit attack() {
            calls++;
            if (target == null || !target.isAlive()) {
                return null;
            }
            target.setHealth(target.getHealth() - unit.getBaseAttack());
            if (target.getHealth() <= 0) {
                target.setAlive(false);
            }
            return target;
        }
    }
}
