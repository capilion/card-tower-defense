package com.example.cardtowerdefense.domain;

import java.util.List;

/**
 * タワー。配置座標、攻撃力、射程距離、攻撃間隔およびクールダウン状態を管理する。
 */
public class Tower {
    private final String id;
    private final Position position;
    private int damage;
    private double range;
    private double attackIntervalSeconds;
    private double cooldownSecond;

    public Tower(String id, Position position, int damage, double range, double attackIntervalSeconds) {
        if (id == null || id.isBlank() || position == null || damage <= 0 || range <= 0 || attackIntervalSeconds <= 0) {
            throw new IllegalArgumentException();
        }
        this.id = id;
        this.position = position;
        this.damage = damage;
        this.range = range;
        this.attackIntervalSeconds = attackIntervalSeconds;
        this.cooldownSecond = 0.0;

    }

    public boolean isInRange(Enemy enemy) {
        return enemy != null && enemy.isAlive() && this.position.distanceTo(enemy.getPosition()) <= this.range;
    }

    private Enemy findTarget(List<Enemy> enemies) {
        if (enemies == null) {
            return null;
        }
        for (Enemy enemy : enemies) {
            if (isInRange(enemy)) {
                return enemy;
            }
        }
        return null;
    }

    public List<Enemy> update(double deltaSeconds, List<Enemy> enemies) {
        if (deltaSeconds > 0) {
            this.cooldownSecond = Math.max(0.0, this.cooldownSecond - deltaSeconds);
        }
        if (this.cooldownSecond > 0) {
            return List.of();
        }

        Enemy target = findTarget(enemies);
        if (target == null) {
            return List.of();
        }
        target.takeDamage(this.damage);
        this.cooldownSecond = this.attackIntervalSeconds;
        return List.of(target);
    }

    public String getId() {
        return id;
    }

    public Position getPosition() {
        return position;
    }

    public int getDamage() {
        return damage;
    }

    public double getRange() {
        return range;
    }

    public double getAttackIntervalSeconds() {
        return attackIntervalSeconds;
    }

    public double getCooldownSecond() {
        return cooldownSecond;
    }

}
