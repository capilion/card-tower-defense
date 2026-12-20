package com.example.cardtowerdefense.domain.strategy;

import java.util.List;

import com.example.cardtowerdefense.domain.Enemy;
import com.example.cardtowerdefense.domain.Tower;

/**
 * タワーの攻撃処理（単体攻撃、範囲攻撃、減速攻撃など）を抽象化する戦略インターフェース。
 */
public interface AttackStrategy {
    List<Enemy> execute(Tower tower, Enemy primaryTarget, List<Enemy> allEnemies);

}
