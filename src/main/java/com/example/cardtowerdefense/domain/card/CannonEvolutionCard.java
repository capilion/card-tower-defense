package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;
import com.example.cardtowerdefense.domain.TowerType;
import com.example.cardtowerdefense.domain.strategy.AreaAttackStrategy;

/**
 * 全タワーにキャノン特性（範囲攻撃）を解放するウェーブ報酬カード。
 */
public class CannonEvolutionCard implements TowerUpgradeCard {
    private static final TowerType UNLOCK_TYPE = TowerType.CANNON;
    private static final double SPLASH_RADIUS = 60.0;
    private static final int COST = 0;

    @Override
    public String getId() {
        return "TOWER_CANON";
    }

    @Override
    public String getName() {
        return "キャノン攻撃を開放";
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
        tower.setAttackStrategy(new AreaAttackStrategy(SPLASH_RADIUS));
    }
}
