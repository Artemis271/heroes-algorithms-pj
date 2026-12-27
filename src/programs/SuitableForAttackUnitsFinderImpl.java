package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null) {
            return result;
        }

        // The outer lists are the three x-columns. For each y-row, keep the
        // front-most live unit: max x for the left army, min x for the right.
        Map<Integer, Integer> frontXByY = new HashMap<>();
        for (List<Unit> column : unitsByRow) {
            if (column == null) {
                continue;
            }
            for (Unit unit : column) {
                if (!isLive(unit)) {
                    continue;
                }
                int y = unit.getyCoordinate();
                int x = unit.getxCoordinate();
                Integer current = frontXByY.get(y);
                if (current == null || (isLeftArmyTarget ? x > current : x < current)) {
                    frontXByY.put(y, x);
                }
            }
        }

        for (List<Unit> column : unitsByRow) {
            if (column == null) {
                continue;
            }
            for (Unit unit : column) {
                if (isLive(unit) && frontXByY.get(unit.getyCoordinate()) != null
                        && frontXByY.get(unit.getyCoordinate()) == unit.getxCoordinate()) {
                    result.add(unit);
                }
            }
        }
        return result;
    }

    private static boolean isLive(Unit unit) {
        return unit != null && unit.isAlive() && unit.getHealth() > 0;
    }
}
