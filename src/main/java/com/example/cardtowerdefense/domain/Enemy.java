package com.example.cardtowerdefense.domain;

/**
 * 固定ルート上を拠点に向かって進行する敵ユニットを表すクラス。
 * 現在位置、経由地点の進行状況、HP、移動速度および撃破時の報酬ゴールドを管理する。
 */
public class Enemy {
    private final String id;
    private final int maxHp;
    private final double speed;
    private final int rewardGold;
    private final EnemyRoute route;

    private int currentHp;
    private Position position;
    private int targetWaypointIndex;
    private boolean reachedGoal;

    private double slowMultiplier = 1.0;
    private double slowRemainingSeconds = 0.0;

    public Enemy(String id, int maxHp, double speed, int rewardGold, EnemyRoute route) {
        if (id == null || id.isBlank() || maxHp <= 0 || speed <= 0 || rewardGold < 0 || route == null) {
            throw new IllegalArgumentException();
        }
        this.id = id;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.speed = speed;
        this.rewardGold = rewardGold;
        this.route = route;
        this.position = route.getStartPosition();
        this.targetWaypointIndex = 1;
        this.reachedGoal = false;
    }

    public void takeDamage(int damage) {
        if (isDefeated() || damage <= 0) {
            return;
        }
        this.currentHp = Math.max(0, this.currentHp - damage);
    }

    public void applySlow(double multiplier, double durationSeconds) {
        if (multiplier <= 0 || multiplier >= 1.0 || durationSeconds <= 0) {
            throw new IllegalArgumentException("値が不正です");
        }
        this.slowMultiplier = Math.min(this.slowMultiplier, multiplier);
        this.slowRemainingSeconds = Math.max(this.slowRemainingSeconds, durationSeconds);
    }

    public void move(double deltaSeconds) {
        if (isDefeated() || reachedGoal || deltaSeconds <= 0) {
            return;
        }
        double moveDistance = getEffectiveSpeed() * deltaSeconds;
        Position target = this.route.getWaypoint(this.targetWaypointIndex);
        double distanceToTarget = this.position.distanceTo(target);
        if (distanceToTarget <= moveDistance) {
            this.position = target;
            if (this.route.isGoalIndex(this.targetWaypointIndex)) {
                this.reachedGoal = true;
            } else {
                this.targetWaypointIndex++;
            }
        } else {
            this.position = this.position.moveTowards(target, moveDistance);
        }
        if (slowRemainingSeconds > 0) {
            this.slowRemainingSeconds = Math.max(0.0, slowRemainingSeconds - deltaSeconds);
            if (slowRemainingSeconds <= 0.0) {
                slowMultiplier = 1.0;
            }
        }
    }

    public boolean isDefeated() {
        return this.currentHp <= 0;
    }

    public boolean hasReachedGoal() {
        return this.reachedGoal;
    }

    public boolean isAlive() {
        return !isDefeated() && !reachedGoal;
    }

    public String getId() {
        return id;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public double getSpeed() {
        return speed;
    }

    public int getRewardGold() {
        return rewardGold;
    }

    public EnemyRoute getRoute() {
        return route;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public Position getPosition() {
        return position;
    }

    public int getTargetWaypointIndex() {
        return targetWaypointIndex;
    }

    public boolean isReachedGoal() {
        return reachedGoal;
    }

    public double getEffectiveSpeed() {
        return this.speed * this.slowMultiplier;
    }

    public boolean isSlowed() {
        return this.slowRemainingSeconds > 0;
    }

}
