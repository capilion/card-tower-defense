package com.example.cardtowerdefense.domain.card;

/**
 * ショップ購入およびウェーブクリア報酬で獲得できる強化カードの基底インターフェース。
 */
public sealed interface UpgradeCard permits PlayerUpgradeCard, TowerUpgradeCard {
    String getId();

    String getName();

    String getDescription();

    CardTargetType getTargetType();

    CardAcquisitionType getAcquisitionType();

    int getCost();
}
