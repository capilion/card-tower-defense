package com.example.cardtowerdefense.domain.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * ショップ用カードおよびウェーブ報酬カードのラインナップ管理と抽選を担当するクラス。
 */
public class CardPool {
    private final List<UpgradeCard> shopCards;
    private final List<UpgradeCard> waveRewardCards;
    private final Random random;

    public CardPool() {
        this(new Random());
    }

    public CardPool(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("値が入力されていません");
        }
        this.random = random;
        shopCards = List.of(
                new BaseRepairCard(),
                new DamageBoostCard(),
                new RangeBoostCard(),
                new AttackSpeedBoostCard());
        waveRewardCards = List.of(
                new FrostEvolutionCard(),
                new CannonEvolutionCard(),
                new SniperEvolutionCard());
    }

    public List<UpgradeCard> getShopCards() {
        return shopCards;
    }

    public Optional<UpgradeCard> findShopCardById(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return Optional.empty();
        }
        for (UpgradeCard card : shopCards) {
            if (card.getId().equals(cardId)) {
                return Optional.of(card);
            }
        }
        return Optional.empty();
    }

    public List<UpgradeCard> drawWaveRewardCards(int count, Set<String> excludedIds) {
        if (count <= 0) {
            throw new IllegalArgumentException("入力されたカウントが0以下です");
        }
        List<UpgradeCard> candidates = new ArrayList<>();
        for (UpgradeCard card : waveRewardCards) {
            if (excludedIds == null || !excludedIds.contains(card.getId())) {
                candidates.add(card);
            }
        }
        Collections.shuffle(candidates, random);
        int limit = Math.min(count, candidates.size());
        return List.copyOf((candidates.subList(0, limit)));

    }
}
