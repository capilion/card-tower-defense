package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;
import com.example.cardtowerdefense.domain.TowerType;

/**
 * 全タワーにスナイパー特性（高火力・長射程）を解放するウェーブ報酬カード。
 */
public class SniperEvolutionCard implements TowerUpgradeCard {
    private static final TowerType UNLOCK_TYPE = TowerType.SNIPER;
    private static final int DAMAGE_BONUS = 15;
    private static final double RANGE_BONUS = 60;
    private static final int COST = 0;

    @Override
    public String getId() {
        return "TOWER_SNIPER";
    }

    @Override
    public String getName() {
        return "スナイパー攻撃を開放";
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
        tower.upgradeDamage(DAMAGE_BONUS);
        tower.upgradeRange(RANGE_BONUS);

    }
}
