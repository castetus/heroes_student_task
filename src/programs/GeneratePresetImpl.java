package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;
    private static final int ARMY_WIDTH = 3;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> templates = new ArrayList<>(unitList);
        templates.sort(this::compareEfficiency);

        List<Unit> units = new ArrayList<>();
        List<int[]> positions = generatePositions();

        int remainingPoints = maxPoints;
        int positionIndex = 0;

        for (Unit template : templates) {
            int count = Math.min(
                    MAX_UNITS_PER_TYPE,
                    remainingPoints / template.getCost()
            );

            for (int i = 0; i < count; i++) {
                int[] position = positions.get(positionIndex++);

                Unit unit = createUnit(template, i + 1, position);
                units.add(unit);
            }

            remainingPoints -= count * template.getCost();
        }

        Army army = new Army(units);
        army.setPoints(maxPoints - remainingPoints);

        return army;
    }

    private int compareEfficiency(Unit first, Unit second) {
        double firstAttack = (double) first.getBaseAttack() / first.getCost();
        double secondAttack = (double) second.getBaseAttack() / second.getCost();

        int result = Double.compare(secondAttack, firstAttack);

        if (result != 0) {
            return result;
        }

        double firstHealth = (double) first.getHealth() / first.getCost();
        double secondHealth = (double) second.getHealth() / second.getCost();

        return Double.compare(secondHealth, firstHealth);
    }

    private List<int[]> generatePositions() {
        List<int[]> positions = new ArrayList<>();

        for (int x = 0; x < ARMY_WIDTH; x++) {
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                positions.add(new int[]{x, y});
            }
        }

        Collections.shuffle(positions);

        return positions;
    }

    private Unit createUnit(Unit template, int number, int[] position) {
        return new Unit(
                template.getName() + " " + number,
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                template.getAttackBonuses(),
                template.getDefenceBonuses(),
                position[0],
                position[1]
        );
    }
}