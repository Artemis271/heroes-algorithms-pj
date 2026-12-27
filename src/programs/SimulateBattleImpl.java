package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
    }

    public SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasReadyUnit(playerArmy) && hasReadyUnit(computerArmy)) {
            List<Unit> playerOrder = sortedReadyUnits(playerArmy);
            List<Unit> computerOrder = sortedReadyUnits(computerArmy);
            int playerIndex = 0;
            int computerIndex = 0;
            boolean playerTurn = playerOrder.size() >= computerOrder.size();
            boolean successfulAttackInRound = false;

            while (true) {
                playerIndex = nextReadyIndex(playerOrder, playerIndex);
                computerIndex = nextReadyIndex(computerOrder, computerIndex);
                boolean playerAvailable = playerIndex < playerOrder.size();
                boolean computerAvailable = computerIndex < computerOrder.size();
                if (!playerAvailable && !computerAvailable) {
                    break;
                }

                boolean playerAttacks = playerTurn ? playerAvailable : !computerAvailable;
                Unit attacker;
                if (playerAttacks) {
                    attacker = playerOrder.get(playerIndex++);
                } else {
                    attacker = computerOrder.get(computerIndex++);
                }

                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
                if (target != null && target != attacker) {
                    successfulAttackInRound = true;
                }
                playerTurn = !playerAttacks;
            }

            // Prevent an endless loop when all surviving units have no reachable target.
            if (!successfulAttackInRound) {
                break;
            }
        }
    }

    private static List<Unit> sortedReadyUnits(Army army) {
        List<Unit> result = new ArrayList<>();
        if (army == null || army.getUnits() == null) {
            return result;
        }
        for (Unit unit : army.getUnits()) {
            if (isReady(unit)) {
                result.add(unit);
            }
        }
        result.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
        return result;
    }

    private static boolean hasReadyUnit(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }
        for (Unit unit : army.getUnits()) {
            if (isReady(unit)) {
                return true;
            }
        }
        return false;
    }

    private static int nextReadyIndex(List<Unit> order, int index) {
        while (index < order.size() && !isReady(order.get(index))) {
            index++;
        }
        return index;
    }

    private static boolean isReady(Unit unit) {
        return unit != null && unit.isAlive() && unit.getHealth() > 0 && unit.getProgram() != null;
    }
}
