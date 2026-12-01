package com.example.cardtowerdefense.domain;

/**
 * 2Dマップ上の座標（X, Y）を表す不変クラス。
 * 敵の現在位置、ルート上の経由地点（ウェイポイント）、およびタワーの配置座標の計算に使用する。
 */
public class Position {
    private final double x;
    private final double y;

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double distanceTo(Position other) {
        double dx = other.x - this.x;
        double dy = other.y - this.y;

        return Math.hypot(dx, dy);
    }

    public Position moveTowards(Position target, double maxDistance) {
        double distance = distanceTo(target);
        if (distance <= maxDistance || distance == 0) {
            return target;
        }
        double ratio = maxDistance / distance;
        double dx = target.x - this.x;
        double dy = target.y - this.y;
        return new Position(this.x + dx * ratio, this.y + dy * ratio);
    }
}
