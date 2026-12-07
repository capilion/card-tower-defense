package com.example.cardtowerdefense.domain;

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
        assertThrows(IllegalArgumentException.class, () -> new Tower(null, null, 0, 0, 0));
    }
}
