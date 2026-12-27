package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_PER_TYPE = 11;
    private static final int FORMATION_WIDTH = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> result = new ArrayList<>();
        if (unitList == null || maxPoints <= 0) {
            army.setUnits(result);
            return army;
        }

        Map<String, Unit> templatesByType = new LinkedHashMap<>();
        for (Unit unit : unitList) {
            if (unit != null && unit.getCost() > 0) {
                templatesByType.putIfAbsent(unit.getUnitType(), unit);
            }
        }

        List<Unit> templates = new ArrayList<>(templatesByType.values());
        templates.sort((first, second) -> {
            int byAttack = Double.compare(
                    ratio(second.getBaseAttack(), second.getCost()),
                    ratio(first.getBaseAttack(), first.getCost()));
            if (byAttack != 0) {
                return byAttack;
            }
            int byHealth = Double.compare(
                    ratio(second.getHealth(), second.getCost()),
                    ratio(first.getHealth(), first.getCost()));
            if (byHealth != 0) {
                return byHealth;
            }
            int byCost = Integer.compare(first.getCost(), second.getCost());
            if (byCost != 0) {
                return byCost;
            }
            return String.valueOf(first.getUnitType()).compareTo(String.valueOf(second.getUnitType()));
        });

        Map<String, Integer> countsByType = new HashMap<>();
        int spent = 0;
        for (Unit template : templates) {
            int count = 0;
            int cost = template.getCost();
            while (count < MAX_PER_TYPE && cost <= maxPoints - spent) {
                int x = result.size() % FORMATION_WIDTH;
                int y = result.size() / FORMATION_WIDTH;
                int nextCount = countsByType.getOrDefault(template.getUnitType(), 0) + 1;
                result.add(copyUnit(template, template.getUnitType() + "-" + nextCount, x, y));
                countsByType.put(template.getUnitType(), nextCount);
                spent += cost;
                count++;
            }
        }

        army.setUnits(result);
        army.setPoints(spent);
        return army;
    }

    private static double ratio(int value, int cost) {
        return cost <= 0 ? 0.0 : (double) value / cost;
    }

    private static Unit copyUnit(Unit source, String name, int x, int y) {
        Map<String, Double> attackBonuses = source.getAttackBonuses() == null
                ? new HashMap<>() : new HashMap<>(source.getAttackBonuses());
        Map<String, Double> defenceBonuses = source.getDefenceBonuses() == null
                ? new HashMap<>() : new HashMap<>(source.getDefenceBonuses());
        Unit copy = new Unit(name, source.getUnitType(), source.getHealth(), source.getBaseAttack(),
                source.getCost(), source.getAttackType(), attackBonuses, defenceBonuses, x, y);
        copy.setAlive(true);
        return copy;
    }
}
