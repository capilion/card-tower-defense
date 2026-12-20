package com.example.cardtowerdefense.domain.strategy;

import java.util.ArrayList;
import java.util.List;

import com.example.cardtowerdefense.domain.Enemy;
import com.example.cardtowerdefense.domain.Position;
import com.example.cardtowerdefense.domain.Tower;

/**
 * 主対象の周囲一定半径内にいる敵すべてにダメージを与える範囲攻撃戦略。
 */
public class AreaAttackStrategy implements AttackStrategy {
    private final double splashRadius;

    public AreaAttackStrategy(double splashRadius) {
        if (splashRadius <= 0) {
            throw new IllegalArgumentException("半径が指定されていません");
        }
        this.splashRadius = splashRadius;
    }

    public double getSplashRadius() {
        return splashRadius;
    }

    @Override
    public List<Enemy> execute(Tower tower, Enemy primaryTarget, List<Enemy> allEnemies) {
        Position impactPosition = primaryTarget.getPosition();
        List<Enemy> hitEnemies = new ArrayList<>();
        for (Enemy enemy : allEnemies) {
            if (impactPosition.distanceTo(enemy.getPosition()) <= splashRadius && enemy.isAlive()) {
                enemy.takeDamage(tower.getDamage());
                hitEnemies.add(enemy);
            }
        }
        return List.copyOf(hitEnemies);
    }
}
