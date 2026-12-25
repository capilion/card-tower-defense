package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.GameSession;

/**
 * プレイヤーおよびゲーム全体に効果を適用する強化カードのインターフェース。
 */
public non-sealed interface PlayerUpgradeCard extends UpgradeCard {
    void apply(GameSession session);

    @Override
    default CardTargetType getTargetType() {
        return CardTargetType.PLAYER;
    }
}
