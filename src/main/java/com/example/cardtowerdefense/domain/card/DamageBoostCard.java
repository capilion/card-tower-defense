package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;

/**
 * 全タワーの攻撃力を上昇させるショップ購入用カード。
 */
public class DamageBoostCard implements TowerUpgradeCard {
    private static final int DAMAGE_BONUS = 5;
    private static final int COST = 25;

    @Override
    public String getId() {
        return "TOWER_DAMAGE_BOOST";
    }

    @Override
    public String getName() {
        return "攻撃力強化";
    }

    @Override
    public String getDescription() {
        return "砲の威力を" + DAMAGE_BONUS + "増加させる";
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
        tower.upgradeDamage(DAMAGE_BONUS);
    }
}
