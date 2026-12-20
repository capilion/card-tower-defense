package com.example.cardtowerdefense.domain.effect;

import com.example.cardtowerdefense.domain.Enemy;

/**
 * 命中した敵に一定時間の移動速度低下（スロウ）効果を付与する追加効果。
 */
public class SlowOnHitEffect implements OnHitEffect {
    private final double slowMultiplier;
    private final double slowDurationSeconds;

    public SlowOnHitEffect(double slowMultiplier, double slowDurationSeconds) {
        if (slowMultiplier <= 0 || slowMultiplier >= 1.0 || slowDurationSeconds <= 0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.slowMultiplier = slowMultiplier;
        this.slowDurationSeconds = slowDurationSeconds;
    }

    @Override
    public void apply(Enemy target) {
        target.applySlow(slowMultiplier, slowDurationSeconds);
    }
}
