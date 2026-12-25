package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;

/**
 * 全タワーの攻撃速度を上昇させるショップ購入用カード。
 */
public class AttackSpeedBoostCard implements TowerUpgradeCard {
    private static final double SPEED_MULTIPLIER = 0.85;
    private static final int COST = 25;

    @Override
    public String getId() {
        return "TOWER_SPEED_BOOST";
    }

    @Override
    public String getName() {
        return "連射強化";
    }

    @Override
    public String getDescription() {
        return "砲を" + SPEED_MULTIPLIER + "加速させる";
    }

    @Override
    public CardAcquisitionType getAcquisitionType() {
        return CardAcquisitionType.SHOP;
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
        tower.upgradeAttackSpeed(SPEED_MULTIPLIER);
    }
}
