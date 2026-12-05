package com.example.cardtowerdefense.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Enemyクラスの移動・ダメージ処理・状態遷移を検証する単体テスト。
 */
class EnemyTest {
    @Test
    void moveAlongRouteAndReachesGoal() {
        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 0),
                new Position(100, 0),
                new Position(100, 100)));

        Enemy enemy = new Enemy("E-1", 100, 50, 0, route);

        enemy.move(1.0);

        assertEquals(50, enemy.getPosition().getX());
        assertEquals(0, enemy.getPosition().getY(), 0.001);

        enemy.move(1.0);
        enemy.move(2.0);

        assertEquals(100, enemy.getPosition().getX());
        assertEquals(100, enemy.getPosition().getY(), 0.001);
    }

    @Test
    void takesDamageAndStopsMovingWhenDefeated() {
        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 0),
                new Position(100, 0),
                new Position(100, 100)));

        Enemy enemy = new Enemy("E-1", 100, 50, 0, route);

        enemy.takeDamage(30);

        assertEquals(70, enemy.getCurrentHp());
        assertFalse(enemy.isDefeated());

        enemy.takeDamage(70);
        assertEquals(0, enemy.getCurrentHp());
        assertTrue(enemy.isDefeated());

        enemy.move(1.0);
        assertEquals(0, enemy.getPosition().getX());
        assertEquals(0, enemy.getPosition().getY(), 0.001);
    }

    @Test
    void throwsExceptionForInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> new Enemy(null, 0, 0, 0, null));

    }
}
