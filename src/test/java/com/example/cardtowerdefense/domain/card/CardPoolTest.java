package com.example.cardtowerdefense.domain.card;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CardPoolのショップ検索およびウェーブ報酬カードの除外・抽選処理を検証する単体テスト。
 */
class CardPoolTest {
    @Test
    void shopUpdateTest() {
        CardPool pool = new CardPool(new Random(42));

        assertEquals(4, pool.getShopCards().size());
        Optional<UpgradeCard> found = pool.findShopCardById("BASE_REPAIR");
        assertTrue(found.isPresent());
        assertEquals("BASE_REPAIR", found.get().getId());
        assertTrue(pool.findShopCardById("UNKOWN").isEmpty());
        assertTrue(pool.findShopCardById("TOWER_SNIPER").isEmpty());

        assertEquals(3, pool.drawWaveRewardCards(3, Set.of()).size());
        assertEquals(2, pool.drawWaveRewardCards(3, Set.of("TOWER_SNIPER")).size());
        assertTrue(pool.drawWaveRewardCards(3, Set.of("TOWER_SNIPER", "TOWER_CANON", "TOWER_FROST")).isEmpty());

        assertThrows(IllegalArgumentException.class, () -> new CardPool(null));
        assertThrows(IllegalArgumentException.class, () -> pool.drawWaveRewardCards(0, Set.of()));
    }
}
