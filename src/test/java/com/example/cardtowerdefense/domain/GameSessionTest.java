package com.example.cardtowerdefense.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.example.cardtowerdefense.domain.card.CardPool;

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

    @Test
    void buysShopCardDuringWaveAndAppliesToNewTowers() {
        GameSession session = new GameSession(route, 2, 45, 5);
        Tower tower1 = session.placeTower(new Position(100, 0));
        session.startNextWave();
        session.buyShopCard("TOWER_DAMAGE_BOOST");

        assertEquals(10, session.getGold());
        assertEquals(15, tower1.getDamage());

        Tower tower2 = session.placeTower(new Position(120, 0));
        assertEquals(15, tower2.getDamage());

        assertThrows(IllegalArgumentException.class, () -> session.buyShopCard("UNKNOWN"));
        assertThrows(IllegalStateException.class, () -> session.buyShopCard("TOWER_DAMAGE_BOOST"));
    }

    @Test
    void selectsWaveRewardCardAndEvolvesAllTowers() {
        CardPool pool = new CardPool(new Random(42));
        GameSession session = new GameSession(route, 2, 100, 2, pool);

        for (int i = 0; i < 8; i++) {
            session.placeTower(new Position(100, 0));
        }
        session.startNextWave();
        for (int i = 0; i < 10; i++) {
            session.update(1.0);
        }
        assertEquals(GameStatus.REWARD_SELECTION, session.getStatus());
        assertEquals(3, session.getPendingRewardCards().size());

        assertThrows(IllegalStateException.class, () -> session.startNextWave());
        session.selectRewardCard("TOWER_CANON");

        assertEquals(GameStatus.PREPARING, session.getStatus());
        assertTrue(session.getPendingRewardCards().isEmpty());

        for (Tower tower : session.getTowers()) {
            assertTrue(tower.hasType(TowerType.CANNON));
        }
    }

    @Test
    void buysBaseRepairCardAndHealsBaseHp() {
        GameSession session = new GameSession(route, 5, 50, 1);
        session.startNextWave();
        for (int i = 0; i < 6; i++) {
            session.update(1.0);
        }

        int damageHp = session.getBaseHp();
        assertTrue(damageHp < 5);
        session.buyShopCard("BASE_REPAIR");

        assertEquals(25, session.getGold());
        assertEquals(damageHp + 1, session.getBaseHp());
    }
}
