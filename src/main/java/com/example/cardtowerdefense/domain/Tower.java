package com.example.cardtowerdefense.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.cardtowerdefense.domain.effect.OnHitEffect;
import com.example.cardtowerdefense.domain.strategy.AttackStrategy;
import com.example.cardtowerdefense.domain.strategy.SingleTargetAttackStrategy;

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
    private double facingAngleRadians = -Math.PI / 2.0;
    private final Set<TowerType> unlockedTypes = new HashSet<>();
    private final List<OnHitEffect> onHitEffects = new ArrayList<>();
    private AttackStrategy attackStrategy = new SingleTargetAttackStrategy();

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
        Enemy target = findTarget(enemies);
        if (target != null) {
            double dx = target.getPosition().getX() - this.position.getX();
            double dy = target.getPosition().getY() - this.position.getY();
            if (dx != 0.0 || dy != 0.0) {
                this.facingAngleRadians = Math.atan2(dy, dx);
            }
        }
        if (this.cooldownSecond > 0 || target == null) {
            return List.of();
        }
        List<Enemy> hitEnemies = this.attackStrategy.execute(this, target, enemies);
        for (Enemy hitEnemy : hitEnemies) {
            if (hitEnemy.isAlive()) {
                for (OnHitEffect effect : this.onHitEffects) {
                    effect.apply(hitEnemy);
                }
            }
        }
        this.cooldownSecond = this.attackIntervalSeconds;
        return hitEnemies;
    }

    public void upgradeDamage(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.damage += amount;
    }

    public void upgradeRange(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.range += amount;
    }

    public void upgradeAttackSpeed(double multiplier) {
        if (multiplier <= 0 || multiplier >= 1.0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.attackIntervalSeconds = Math.max(0.1, this.attackIntervalSeconds * multiplier);
    }

    public void setAttackStrategy(AttackStrategy newStrategy) {
        if (newStrategy == null) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.attackStrategy = newStrategy;
    }

    public void addOnHitEffect(OnHitEffect effect) {
        if (effect == null) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.onHitEffects.add(effect);
    }

    public void unlockType(TowerType type) {
        if (type == null || type == TowerType.BASIC) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.unlockedTypes.add(type);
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

    public double getFacingAngleRadians() {
        return facingAngleRadians;
    }

    public boolean hasType(TowerType type) {
        return this.unlockedTypes.contains(type);
    }

    public Set<TowerType> getUnlockedTypes() {
        return Set.copyOf(this.unlockedTypes);
    }

    public AttackStrategy getAttackStrategy() {
        return this.attackStrategy;
    }

    public List<OnHitEffect> getOnHitEffects() {
        return List.copyOf(this.onHitEffects);
    }

}
