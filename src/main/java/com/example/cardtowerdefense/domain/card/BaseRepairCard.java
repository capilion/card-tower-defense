package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.GameSession;

/**
 * 拠点のHPを回復するショップ購入用カード。
 */
public class BaseRepairCard implements PlayerUpgradeCard {

    private static final int HEAL_AMOUNT = 1;
    private static final int COST = 25;

    @Override
    public String getId() {
        return "BASE_REPAIR";
    }

    @Override
    public String getName() {
        return "拠点修復";
    }

    @Override
    public String getDescription() {
        return "拠点HPを" + HEAL_AMOUNT + "回復する";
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
    public void apply(GameSession session) {
        if (session == null) {
            throw new IllegalArgumentException("ゲームセッションが指定されていません");
        }
        session.healBase(HEAL_AMOUNT);
    }
}
