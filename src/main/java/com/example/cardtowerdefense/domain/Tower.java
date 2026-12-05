package com.example.cardtowerdefense.domain;

/**
 * タワー。配置座標、攻撃力、射程距離、攻撃間隔およびクールダウン状態を管理する。
 */
public class Tower {
    private final String id;
    private final Position position;
    private int damage;
    private double range;
    private double attackIntervalSeconds;
    private double CooldownSecond;
    private boolean isOnCooldown;

    public Tower(String id, Position position, int damage, double range, double attackIntervalSeconds) {
        if (id == null || id.isBlank() || position == null || damage <= 0 || range <= 0 || attackIntervalSeconds <= 0) {
            throw new IllegalArgumentException();
        }
        this.id = id;
        this.position = position;
        this.damage = damage;
        this.range = range;
        this.attackIntervalSeconds = attackIntervalSeconds;
        this.CooldownSecond = 0.0;
        this.isOnCooldown = false;

    }
}
