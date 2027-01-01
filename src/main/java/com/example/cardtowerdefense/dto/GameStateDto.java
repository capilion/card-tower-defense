package com.example.cardtowerdefense.dto;

import com.example.cardtowerdefense.domain.GameSession;
import com.example.cardtowerdefense.domain.GameStatus;
import com.example.cardtowerdefense.domain.Position;
import com.example.cardtowerdefense.domain.TowerType;
import com.example.cardtowerdefense.domain.card.UpgradeCard;

import java.util.Comparator;
import java.util.List;

/**
 * フロントエンドの描画用にゲームセッションの現在状態をスナップショットとして転送するDTO。
 */
public record GameStateDto(
        GameStatus status,
        int baseHp,
        int maxBaseHp,
        int gold,
        int currentWave,
        int maxWave,
        int towerCost,
        List<Position> route,
        List<TowerDto> towers,
        List<EnemyDto> enemies,
        List<CardDto> shopCards,
        List<CardDto> pendingRewardCards) {

    public record TowerDto(
            String id,
            double x,
            double y,
            int damage,
            double range,
            double attackIntervalSeconds,
            double facingAngleRadians,
            List<String> unlockedTypes) {
    }

    public record EnemyDto(
            String id,
            double x,
            double y,
            int currentHp,
            int maxHp,
            boolean slowed) {
    }

    public record CardDto(
            String id,
            String name,
            String description,
            String targetType,
            String acquisitionType,
            int cost) {
        public static CardDto from(UpgradeCard card) {
            return new CardDto(
                    card.getId(),
                    card.getName(),
                    card.getDescription(),
                    card.getTargetType().name(),
                    card.getAcquisitionType().name(),
                    card.getCost());
        }
    }

    public static GameStateDto from(GameSession session) {
        List<TowerDto> towerDtos = session.getTowers().stream()
                .map(t -> new TowerDto(
                        t.getId(),
                        t.getPosition().getX(),
                        t.getPosition().getY(),
                        t.getDamage(),
                        t.getRange(),
                        t.getAttackIntervalSeconds(),
                        t.getFacingAngleRadians(),
                        t.getUnlockedTypes().stream()
                                .sorted(Comparator.comparingInt(TowerType::ordinal))
                                .map(Enum::name)
                                .toList()))
                .toList();

        List<EnemyDto> enemyDtos = session.getEnemies().stream()
                .map(e -> new EnemyDto(
                        e.getId(),
                        e.getPosition().getX(),
                        e.getPosition().getY(),
                        e.getCurrentHp(),
                        e.getMaxHp(),
                        e.isSlowed()))
                .toList();

        List<CardDto> shopCardDtos = session.getShopCards().stream()
                .map(CardDto::from)
                .toList();

        List<CardDto> pendingRewardCardDtos = session.getPendingRewardCards().stream()
                .map(CardDto::from)
                .toList();

        return new GameStateDto(
                session.getStatus(),
                session.getBaseHp(),
                session.getMaxHp(),
                session.getGold(),
                session.getCurrentWave(),
                session.getMaxWave(),
                GameSession.BASIC_TOWER_COST,
                session.getRoute().getWaypoints(),
                towerDtos,
                enemyDtos,
                shopCardDtos,
                pendingRewardCardDtos);
    }
}
