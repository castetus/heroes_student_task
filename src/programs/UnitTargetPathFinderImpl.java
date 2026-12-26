package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int FIELD_WIDTH = 27;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit,
                                    List<Unit> existingUnitList) {

        boolean[][] occupied = new boolean[FIELD_WIDTH][FIELD_HEIGHT];
        boolean[][] visited = new boolean[FIELD_WIDTH][FIELD_HEIGHT];
        Edge[][] previous = new Edge[FIELD_WIDTH][FIELD_HEIGHT];

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        occupied[startX][startY] = false;
        occupied[targetX][targetY] = false;

        Queue<Edge> queue = new ArrayDeque<>();

        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.poll();

            int x = current.getX();
            int y = current.getY();

            if (x == targetX && y == targetY) {
                return restorePath(previous, current);
            }

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }

                    int nextX = x + dx;
                    int nextY = y + dy;

                    if (!isInsideField(nextX, nextY)) {
                        continue;
                    }

                    if (occupied[nextX][nextY] || visited[nextX][nextY]) {
                        continue;
                    }

                    visited[nextX][nextY] = true;
                    previous[nextX][nextY] = current;

                    queue.add(new Edge(nextX, nextY));
                }
            }
        }

        return Collections.emptyList();
    }

    private boolean isInsideField(int x, int y) {
        return x >= 0 && x < FIELD_WIDTH
                && y >= 0 && y < FIELD_HEIGHT;
    }

    private List<Edge> restorePath(Edge[][] previous, Edge target) {
        List<Edge> path = new ArrayList<>();
        Edge current = target;

        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }

        Collections.reverse(path);

        return path;
    }
}
