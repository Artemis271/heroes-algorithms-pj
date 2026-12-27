package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[] DX = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DY = {-1, 0, 1, -1, 1, -1, 0, 1};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return Collections.emptyList();
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!inside(startX, startY) || !inside(targetX, targetY)) {
            return Collections.emptyList();
        }

        int start = encode(startX, startY);
        int target = encode(targetX, targetY);
        if (start == target) {
            return List.of(new Edge(startX, startY));
        }

        Set<Integer> blocked = new HashSet<>();
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (inside(x, y)) {
                    blocked.add(encode(x, y));
                }
            }
        }
        blocked.remove(start);
        blocked.remove(target);

        int cellCount = WIDTH * HEIGHT;
        int[] previous = new int[cellCount];
        Arrays.fill(previous, -1);
        boolean[] visited = new boolean[cellCount];
        int[] queue = new int[cellCount];
        int head = 0;
        int tail = 0;
        queue[tail++] = start;
        visited[start] = true;

        while (head < tail && !visited[target]) {
            int current = queue[head++];
            int x = current % WIDTH;
            int y = current / WIDTH;
            for (int i = 0; i < DX.length; i++) {
                int nextX = x + DX[i];
                int nextY = y + DY[i];
                if (!inside(nextX, nextY)) {
                    continue;
                }
                int next = encode(nextX, nextY);
                if (visited[next] || blocked.contains(next)) {
                    continue;
                }
                visited[next] = true;
                previous[next] = current;
                queue[tail++] = next;
                if (next == target) {
                    break;
                }
            }
        }

        if (!visited[target]) {
            return Collections.emptyList();
        }

        List<Edge> path = new ArrayList<>();
        for (int current = target; current != -1; current = previous[current]) {
            path.add(new Edge(current % WIDTH, current / WIDTH));
            if (current == start) {
                break;
            }
        }
        if (path.isEmpty() || path.get(path.size() - 1).getX() != startX
                || path.get(path.size() - 1).getY() != startY) {
            return Collections.emptyList();
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static int encode(int x, int y) {
        return y * WIDTH + x;
    }
}
