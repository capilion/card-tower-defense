package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;

/**
 * 全タワーの射程距離を延長するショップ購入用カード。
 */
public class RangeBoostCard implements TowerUpgradeCard {
    private static final double RANGE_BONUS = 30;
    private static final int COST = 25;

    @Override
    public String getId() {
        return "TOWER_RANGE_BOOST";
    }

    @Override
    public String getName() {
        return "飛距離強化";
    }

    @Override
    public String getDescription() {
        return "砲の攻撃範囲を" + RANGE_BONUS + "拡張する";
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
        tower.upgradeRange(RANGE_BONUS);
    }
}
