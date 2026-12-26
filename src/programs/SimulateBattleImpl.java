package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy)
            throws InterruptedException {

        Set<Unit> playerUnits = getAliveUnits(playerArmy);
        Set<Unit> computerUnits = getAliveUnits(computerArmy);

        while (!playerUnits.isEmpty() && !computerUnits.isEmpty()) {

            Queue<Unit> playerQueue = createTurnQueue(playerUnits);
            Queue<Unit> computerQueue = createTurnQueue(computerUnits);

            boolean attackPerformed = false;

            while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {

                if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                    return;
                }

                attackPerformed |= performTurn(
                        playerQueue, playerUnits, computerUnits
                );

                if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                    return;
                }

                attackPerformed |= performTurn(
                        computerQueue, computerUnits, playerUnits
                );
            }

            if (!attackPerformed) {
                break;
            }
        }
    }

    private Set<Unit> getAliveUnits(Army army) {
        Set<Unit> units = new LinkedHashSet<>();

        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                units.add(unit);
            }
        }

        return units;
    }

    private Queue<Unit> createTurnQueue(Set<Unit> units) {
        List<Unit> sortedUnits = units.stream()
                .sorted(Comparator.comparingInt(Unit::getBaseAttack)
                        .reversed())
                .toList();

        return new ArrayDeque<>(sortedUnits);
    }

    private Unit pollAliveUnit(Queue<Unit> queue) {
        while (!queue.isEmpty()) {
            Unit unit = queue.poll();

            if (unit.isAlive()) {
                return unit;
            }
        }

        return null;
    }

    private boolean performTurn(
            Queue<Unit> queue,
            Set<Unit> allies,
            Set<Unit> enemies
    ) throws InterruptedException {

        Unit attacker = pollAliveUnit(queue);

        if (attacker == null) {
            return false;
        }

        Unit target = attacker.getProgram().attack();

        if (!attacker.isAlive()) {
            allies.remove(attacker);
        }

        if (target == null) {
            return false;
        }

        if (!target.isAlive()) {
            enemies.remove(target);
        }

        if (printBattleLog != null) {
            printBattleLog.printBattleLog(attacker, target);
        }

        return true;
    }
}