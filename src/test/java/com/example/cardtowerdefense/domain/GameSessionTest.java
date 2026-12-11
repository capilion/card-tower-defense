package com.example.cardtowerdefense.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GameSessionのタワー配置・ウェーブ進行・報酬精算・勝敗判定を検証する単体テスト。
 */
class GameSessionTest {
    EnemyRoute route = new EnemyRoute(List.of(
            new Position(0, 0),
            new Position(200, 0)));

    @Test
    void palacesTowerAndConsumesGold() {
        GameSession session = new GameSession(route, 1, 15, 1);
        session.placeTower(new Position(100, 0));
        assertEquals(5, session.getGold());
        assertThrows(IllegalStateException.class, () -> session.placeTower(new Position(100, 0)));
    }

    @Test
    void defeatWaveAndWinsGame() {
        GameSession session = new GameSession(route, 5, 100, 1);
        for (int i = 0; i < 8; i++) {
            session.placeTower(new Position(100, 0));
        }
        session.startNextWave();
        assertEquals(GameStatus.IN_WAVE, session.getStatus());

        for (int j = 0; j < 10; j++) {
            session.update(1.0);
        }
        assertEquals(GameStatus.VICTORY, session.getStatus());
        assertEquals(5, session.getBaseHp());
        assertEquals(80, session.getGold());
        assertTrue(session.getEnemies().isEmpty());
    }

    @Test
    void reachsGameOverWhenBaseHpBecomesZero() {
        GameSession session = new GameSession(route, 2, 0, 1);
        session.startNextWave();
        for (int i = 0; i < 6; i++) {
            session.update(1.0);
        }
        assertEquals(0, session.getBaseHp());
        assertEquals(GameStatus.GAME_OVER, session.getStatus());
    }
}
