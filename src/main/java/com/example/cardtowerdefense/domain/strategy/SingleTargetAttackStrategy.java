package com.example.cardtowerdefense.domain.strategy;

import java.util.List;

import com.example.cardtowerdefense.domain.Enemy;
import com.example.cardtowerdefense.domain.Tower;

/**
 * 主対象1体にダメージを与える単体攻撃戦略。
 */
public class SingleTargetAttackStrategy implements AttackStrategy {
    @Override
    public List<Enemy> execute(Tower tower, Enemy primaryTarget, List<Enemy> allEnemies) {
        primaryTarget.takeDamage(tower.getDamage());
        return List.of(primaryTarget);
    }
}
