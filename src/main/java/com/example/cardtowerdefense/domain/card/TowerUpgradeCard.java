package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.Tower;

/**
 * 配置済みおよび今後配置されるすべてのタワーに強化・進化効果を適用するカードのインターフェース。
 */
public non-sealed interface TowerUpgradeCard extends UpgradeCard {
    void apply(Tower tower);

    @Override
    default CardTargetType getTargetType() {
        return CardTargetType.TOWER;
    }
}
