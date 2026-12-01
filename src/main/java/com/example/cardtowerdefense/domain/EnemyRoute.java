package com.example.cardtowerdefense.domain;

import java.util.List;

/**
 * 敵が進行する固定ルート（経由地点の並び）を表すクラス。
 * スタート地点から各曲がり角を経由してゴール（拠点）までの座標列を管理する。
 */
public class EnemyRoute {
    private final List<Position> waypoints;

    public EnemyRoute(List<Position> waypoints) {
        if (waypoints == null || waypoints.size() < 2) {
            throw new IllegalArgumentException("ルートには最低2つの座標が必要です");
        }
        this.waypoints = List.copyOf(waypoints);
    }

    public Position getStartPosition() {
        return waypoints.get(0);
    }

    public Position getWaypoint(int index) {
        return waypoints.get(index);
    }

    public int getWaypointCount() {
        return waypoints.size();
    }

    public List<Position> getWaypoints() {
        return this.waypoints;
    }

    public boolean isGoalIndex(int index) {
        // if (index >= waypoints.size() - 1) {
        // return true;
        // }
        // return false;

        return index >= waypoints.size() - 1;
    }
}
