package com.example.cardtowerdefense.dto;

import com.example.cardtowerdefense.domain.Enemy;
import com.example.cardtowerdefense.domain.GameSession;
import com.example.cardtowerdefense.domain.GameStatus;
import com.example.cardtowerdefense.domain.Position;
import com.example.cardtowerdefense.domain.Tower;

import java.util.List;

/**
 * フロントエンドの描画用にゲームセッションの現在状態をスナップショットとして転送するDTO。
 */
public record GameStateDto(GameStatus status, int baseHp, int gold, int currentWave, int maxWave, int towerCost,
        List<Position> route, List<TowerDto> towers, List<EnemyDto> enemies) {
    public record TowerDto(String id, double x, double y, int damage, double range) {
    }

    public record EnemyDto(String id, double x, double y, int currentHp, int maxHp) {
    }

    public static GameStateDto from(GameSession session) {
        List<TowerDto> towerDtos = session.getTowers().stream()
                .map(t -> new TowerDto(
                        t.getId(),
                        t.getPosition().getX(),
                        t.getPosition().getY(),
                        t.getDamage(),
                        t.getRange()))
                .toList();

        List<EnemyDto> enemyDtos = session.getEnemies().stream()
                .map(e -> new EnemyDto(
                        e.getId(),
                        e.getPosition().getX(),
                        e.getPosition().getY(),
                        e.getCurrentHp(),
                        e.getMaxHp()))
                .toList();

        return new GameStateDto(session.getStatus(), session.getBaseHp(), session.getGold(), session.getCurrentWave(),
                session.getMaxWave(), GameSession.BASIC_TOWER_COST, session.getRoute().getWaypoints(), towerDtos,
                enemyDtos);
    }
}
