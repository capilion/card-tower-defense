package com.example.cardtowerdefense.domain.card;

import com.example.cardtowerdefense.domain.EnemyRoute;
import com.example.cardtowerdefense.domain.GameSession;
import com.example.cardtowerdefense.domain.Position;
import com.example.cardtowerdefense.domain.Tower;
import com.example.cardtowerdefense.domain.TowerType;
import com.example.cardtowerdefense.domain.strategy.AreaAttackStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 各種強化カード（ショップ購入用・ウェーブ報酬用）のメタ情報および適用効果を検証する単体テスト。
 */
class UpgradeCardTest {

    @Test
    void shopTowerCardsUpgradeTowerStats() {
        Position towerPosition = new Position(0, 0);
        Tower tower = new Tower("Test", towerPosition, 10, 10, 3);

        TowerUpgradeCard damageCard = new DamageBoostCard();
        TowerUpgradeCard rangeCard = new RangeBoostCard();
        TowerUpgradeCard speedCard = new AttackSpeedBoostCard();

        assertEquals(CardAcquisitionType.SHOP, damageCard.getAcquisitionType());
        assertEquals(CardTargetType.TOWER, damageCard.getTargetType());
        assertTrue(damageCard.getCost() > 0);

        damageCard.apply(tower);
        assertEquals(15, tower.getDamage());

        assertEquals(CardAcquisitionType.SHOP, rangeCard.getAcquisitionType());
        assertEquals(CardTargetType.TOWER, rangeCard.getTargetType());
        assertTrue(rangeCard.getCost() > 0);

        rangeCard.apply(tower);
        assertEquals(40, tower.getRange());

        assertEquals(CardAcquisitionType.SHOP, speedCard.getAcquisitionType());
        assertEquals(CardTargetType.TOWER, speedCard.getTargetType());
        assertTrue(speedCard.getCost() > 0);

        speedCard.apply(tower);
        assertEquals(2.55, tower.getAttackIntervalSeconds());

        PlayerUpgradeCard playerCard = new BaseRepairCard();
        assertEquals(CardAcquisitionType.SHOP, playerCard.getAcquisitionType());
        assertEquals(CardTargetType.PLAYER, playerCard.getTargetType());
        assertTrue(playerCard.getCost() > 0);

        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 0),
                new Position(10, 0)));
        GameSession session = new GameSession(route, 5, 5, 1);
        session.startNextWave();
        session.update(1);
        assertEquals(4, session.getBaseHp());
        playerCard.apply(session);
        assertEquals(5, session.getBaseHp());
        playerCard.apply(session);
        assertEquals(5, session.getBaseHp());

    }

    @Test
    void towerTypeUpgradeTest() {
        Position towerPosition = new Position(0, 0);
        Tower tower = new Tower("Test", towerPosition, 10, 100, 3);

        TowerUpgradeCard sniper = new SniperEvolutionCard();
        assertEquals(CardAcquisitionType.WAVE_REWARD, sniper.getAcquisitionType());
        assertEquals(0, sniper.getCost());

        TowerUpgradeCard cannon = new CannonEvolutionCard();
        assertEquals(CardAcquisitionType.WAVE_REWARD, cannon.getAcquisitionType());
        assertEquals(0, cannon.getCost());

        TowerUpgradeCard frost = new FrostEvolutionCard();
        assertEquals(CardAcquisitionType.WAVE_REWARD, frost.getAcquisitionType());
        assertEquals(0, frost.getCost());

        sniper.apply(tower);
        cannon.apply(tower);
        frost.apply(tower);

        assertTrue(tower.hasType(TowerType.SNIPER));
        assertTrue(tower.hasType(TowerType.CANNON));
        assertTrue(tower.hasType(TowerType.FROST));

        assertEquals(25, tower.getDamage());
        assertEquals(160, tower.getRange());

        assertInstanceOf(AreaAttackStrategy.class, tower.getAttackStrategy());
        assertEquals(1, tower.getOnHitEffects().size());
    }

    @Test
    void nullnullExceptionCheckTest() {
        TowerUpgradeCard sniper = new SniperEvolutionCard();
        assertThrows(IllegalArgumentException.class, () -> sniper.apply(null));

        PlayerUpgradeCard playerCard = new BaseRepairCard();
        assertThrows(IllegalArgumentException.class, () -> playerCard.apply(null));

    }

    @Test
    void cardListCheckTest() {
        List<UpgradeCard> allCards = List.of(
                new AttackSpeedBoostCard(),
                new DamageBoostCard(),
                new RangeBoostCard(),
                new BaseRepairCard(),
                new SniperEvolutionCard(),
                new CannonEvolutionCard(),
                new FrostEvolutionCard()

        );

        Set<String> ids = allCards.stream()
                .map(UpgradeCard::getId)
                .collect(Collectors.toSet());
        assertEquals(allCards.size(), ids.size());
    }

}
