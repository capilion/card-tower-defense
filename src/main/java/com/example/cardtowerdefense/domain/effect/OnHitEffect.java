package com.example.cardtowerdefense.domain.effect;

import com.example.cardtowerdefense.domain.Enemy;

/**
 * タワーの攻撃が敵に命中した後に付与される追加効果を表すインターフェース。
 */
public interface OnHitEffect {
    void apply(Enemy target);
}
