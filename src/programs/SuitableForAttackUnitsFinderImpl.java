package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        Unit[] targets = new Unit[FIELD_HEIGHT];

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (!unit.isAlive()) {
                    continue;
                }

                int y = unit.getyCoordinate();
                Unit current = targets[y];

                if (current == null || isCloser(unit, current, isLeftArmyTarget)) {
                    targets[y] = unit;
                }
            }
        }

        List<Unit> result = new ArrayList<>();

        for (Unit target : targets) {
            if (target != null) {
                result.add(target);
            }
        }

        return result;
    }

    private boolean isCloser(Unit unit, Unit current, boolean isLeftArmyTarget) {
        if (isLeftArmyTarget) {
            return unit.getxCoordinate() > current.getxCoordinate();
        }

        return unit.getxCoordinate() < current.getxCoordinate();
    }
}
