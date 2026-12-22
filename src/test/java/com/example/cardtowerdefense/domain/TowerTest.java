package com.example.cardtowerdefense.domain;

import com.example.cardtowerdefense.domain.effect.SlowOnHitEffect;
import com.example.cardtowerdefense.domain.strategy.AreaAttackStrategy;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Towerクラスの射程判定・ターゲット探索・クールダウンおよび攻撃処理を検証する単体テスト。
 */
class TowerTest {
    @Test
    void towerDamageUpdate() {
        Position towerPosition = new Position(0, 0);
        Tower tower = new Tower("Test", towerPosition, 50, 10, 3);
        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 0),
                new Position(100, 0),
                new Position(100, 100)));

        Enemy enemy = new Enemy("E-1", 100, 50, 0, route);

        List<Enemy> hitEnemies = tower.update(0.0, List.of(enemy));

        assertEquals(1, hitEnemies.size());
        assertEquals(3.0, tower.getCooldownSecond());

        hitEnemies = tower.update(2, List.of(enemy));

        assertEquals(1, tower.getCooldownSecond());
        assertTrue(hitEnemies.isEmpty());
        assertEquals(50, enemy.getCurrentHp());

        hitEnemies = tower.update(1, List.of(enemy));

        assertEquals(3, tower.getCooldownSecond());
    }

    @Test
    void notAttackOutOfRange() {
        Position position = new Position(0, 0);
        Tower tower = new Tower("Test", position, 100, 100, 3);
        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 0),
                new Position(100, 0),
                new Position(100, 100)));

        EnemyRoute farroute = new EnemyRoute(List.of(
                new Position(110, 100),
                new Position(110, 0),
                new Position(110, 110)));

        Enemy enemy = new Enemy("E-1", 100, 50, 0, route);
        Enemy farEnemy = new Enemy("E-2", 100, 50, 0, farroute);

        List<Enemy> hitEnemies = tower.update(0.0, List.of(farEnemy, enemy));
        assertEquals(1, hitEnemies.size());

        assertEquals(enemy, hitEnemies.get(0));
        assertFalse(tower.isInRange(farEnemy));
        assertFalse(tower.isInRange(enemy));

    }

    @Test
    void IllegalTest() {
        Position position = new Position(0, 0);
        Tower tower = new Tower("Test", position, 10, 100, 3);

        assertThrows(IllegalArgumentException.class, () -> new Tower(null, null, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> tower.unlockType(TowerType.BASIC));
        assertThrows(IllegalArgumentException.class, () -> tower.setAttackStrategy(null));
    }

    @Test
    void unlockMultiplyTower() {
        Position position = new Position(0, 0);
        Tower tower = new Tower("Test", position, 10, 100, 3);

        tower.upgradeDamage(20);
        assertEquals(30, tower.getDamage());
        tower.upgradeRange(20);
        assertEquals(120, tower.getRange());
        tower.upgradeAttackSpeed(0.5);
        assertEquals(1.5, tower.getAttackIntervalSeconds());

        tower.setAttackStrategy(new AreaAttackStrategy(50.0));
        tower.addOnHitEffect(new SlowOnHitEffect(0.5, 2.0));
        tower.unlockType(TowerType.CANNON);
        assertInstanceOf(AreaAttackStrategy.class, tower.getAttackStrategy());
        assertTrue(tower.hasType(TowerType.CANNON));

        tower.unlockType(TowerType.FROST);
        assertTrue(tower.hasType(TowerType.FROST));
        assertTrue(tower.hasType(TowerType.CANNON));

        EnemyRoute route1 = new EnemyRoute(List.of(
                new Position(50, 0),
                new Position(100, 0),
                new Position(150, 0)));
        Enemy enemy1 = new Enemy("E-1", 100, 50, 0, route1);

        EnemyRoute route2 = new EnemyRoute(List.of(
                new Position(50, 25),
                new Position(100, 25),
                new Position(150, 25)));
        Enemy enemy2 = new Enemy("E-1", 100, 50, 0, route2);

        EnemyRoute route3 = new EnemyRoute(List.of(
                new Position(50, 100),
                new Position(100, 100),
                new Position(150, 100)));
        Enemy enemy3 = new Enemy("E-1", 100, 50, 0, route3);

        List<Enemy> hitEnemies = tower.update(0.0, List.of(enemy1, enemy2, enemy3));
        assertEquals(2, hitEnemies.size());
        assertTrue(enemy1.isSlowed());
        assertTrue(enemy2.isSlowed());
        assertFalse(enemy3.isSlowed());
        assertEquals(100, enemy3.getCurrentHp());

        tower.upgradeAttackSpeed(0.01);
        assertEquals(0.1, tower.getAttackIntervalSeconds());
    }
}
