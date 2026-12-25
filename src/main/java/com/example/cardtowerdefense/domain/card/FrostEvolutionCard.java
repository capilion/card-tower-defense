package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;
import com.example.cardtowerdefense.domain.TowerType;
import com.example.cardtowerdefense.domain.effect.SlowOnHitEffect;

/**
 * 全タワーにフロスト特性（命中時スロウ付与）を解放するウェーブ報酬カード。
 */
public class FrostEvolutionCard implements TowerUpgradeCard {
    private static final TowerType UNLOCK_TYPE = TowerType.FROST;
    private static final double SLOW_POINT = 0.5;
    private static final double SLOW_DURARION_SECONDS = 2.0;
    private static final int COST = 0;

    @Override
    public String getId() {
        return "TOWER_FROST";
    }

    @Override
    public String getName() {
        return "フロスト攻撃を開放";
    }

    @Override
    public String getDescription() {
        return UNLOCK_TYPE + "を開放";
    }

    @Override
    public CardAcquisitionType getAcquisitionType() {
        return CardAcquisitionType.WAVE_REWARD;
    }

    @Override
    public int getCost() {
        return COST;
    }

    @Override
    public void apply(Tower tower) {
        if (tower == null) {
            throw new IllegalArgumentException("タワーが指定されていません");
        }
        tower.unlockType(UNLOCK_TYPE);
        tower.addOnHitEffect(new SlowOnHitEffect(SLOW_POINT, SLOW_DURARION_SECONDS));
    }
}
