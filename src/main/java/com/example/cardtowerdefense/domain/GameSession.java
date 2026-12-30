package com.example.cardtowerdefense.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.cardtowerdefense.domain.card.CardPool;
import com.example.cardtowerdefense.domain.card.PlayerUpgradeCard;
import com.example.cardtowerdefense.domain.card.TowerUpgradeCard;
import com.example.cardtowerdefense.domain.card.UpgradeCard;

/**
 * 1試合分のゲーム状態（拠点HP、所持ゴールド、ウェーブ進行、配置済みタワー、出現中の敵）を統合管理するクラス。
 */
public class GameSession {

    public static final int BASIC_TOWER_COST = 10;
    public static final int BASIC_TOWER_DAMAGE = 10;
    public static final double BASIC_TOWER_RANGE = 120.0;
    public static final double BASIC_TOWER_ATTACK_INTERVAL = 1.0;
    public static final double ENEMY_SPAWN_INTERVAL = 1.0;
    private int remainingEnemiesToSpawn = 0;
    private double spawnCooldownSeconds = 0.0;

    private final EnemyRoute route;
    private final int maxWave;
    private int baseHp;
    private int gold;
    private int currentWave = 0;
    private GameStatus status = GameStatus.PREPARING;
    private final List<Tower> towers = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private int towerSequence;
    private int enemySequence;
    private final int maxBaseHp;
    private final CardPool cardPool;
    private final List<TowerUpgradeCard> appliedTowerUpgrades = new ArrayList<>();
    private final Set<String> acquiredRewardCardIds = new HashSet<>();
    private List<UpgradeCard> pendingRewardCards = List.of();

    public GameSession(EnemyRoute route, int initialBaseHp, int initialGold, int maxWaves) {
        this(route, initialBaseHp, initialGold, maxWaves, new CardPool());
    }

    public GameSession(EnemyRoute route, int initialBaseHp, int initialGold, int maxWaves, CardPool cardPool) {
        if (route == null || initialBaseHp <= 0 || initialGold < 0 || maxWaves <= 0 || cardPool == null) {
            throw new IllegalArgumentException("不正な初期状態です");
        }
        this.route = route;
        this.maxWave = maxWaves;
        this.baseHp = initialBaseHp;
        this.maxBaseHp = initialBaseHp;
        this.gold = initialGold;
        this.cardPool = cardPool;
    }

    public Tower placeTower(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("場所が指定されていません");
        }
        if (status == GameStatus.VICTORY || status == GameStatus.GAME_OVER) {
            throw new IllegalStateException("終了しています");
        }
        if (gold < BASIC_TOWER_COST) {
            throw new IllegalStateException("ゴールドが不足しています");
        }
        gold -= BASIC_TOWER_COST;
        Tower tower = new Tower("T-" + (++towerSequence), position, BASIC_TOWER_DAMAGE, BASIC_TOWER_RANGE,
                BASIC_TOWER_ATTACK_INTERVAL);
        towers.add(tower);
        for (TowerUpgradeCard upgrade : appliedTowerUpgrades) {
            upgrade.apply(tower);
        }

        return tower;
    }

    public void startNextWave() {
        if (status != GameStatus.PREPARING || currentWave >= maxWave) {
            throw new IllegalStateException("次のウェーブを開始できる状況ではありません");
        }
        currentWave += 1;
        status = GameStatus.IN_WAVE;
        remainingEnemiesToSpawn = 2 + currentWave;
        spawnCooldownSeconds = 0.0;

    }

    public void update(double deltaSeconds) {
        if (status != GameStatus.IN_WAVE || deltaSeconds <= 0) {
            return;
        }
        if (remainingEnemiesToSpawn > 0) {
            spawnCooldownSeconds -= deltaSeconds;
            if (spawnCooldownSeconds <= 0) {
                Enemy enemy = new Enemy("E-" + (++enemySequence), 50 + currentWave * 20, 40, 20, route);
                enemies.add(enemy);
                remainingEnemiesToSpawn--;
                spawnCooldownSeconds = ENEMY_SPAWN_INTERVAL;
            }
        }
        for (Enemy enemy : enemies) {
            enemy.move(deltaSeconds);
        }
        for (Tower tower : towers) {
            tower.update(deltaSeconds, enemies);
        }
        List<Enemy> remainingEnemies = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.isDefeated()) {
                gold += enemy.getRewardGold();
            } else if (enemy.hasReachedGoal()) {
                baseHp = Math.max(0, baseHp - 1);
            } else {
                remainingEnemies.add(enemy);
            }
        }
        enemies.clear();
        enemies.addAll(remainingEnemies);
        if (baseHp <= 0) {
            status = GameStatus.GAME_OVER;
        } else if (enemies.isEmpty() && remainingEnemiesToSpawn == 0) {
            if (currentWave >= maxWave) {
                status = GameStatus.VICTORY;
            } else {
                List<UpgradeCard> rewards = cardPool.drawWaveRewardCards(3, acquiredRewardCardIds);
                if (rewards.isEmpty()) {
                    pendingRewardCards = List.of();
                    status = GameStatus.PREPARING;
                } else {
                    pendingRewardCards = rewards;
                    status = GameStatus.REWARD_SELECTION;
                }
            }
        }
    }

    private void applyCard(UpgradeCard card) {
        switch (card) {
            case PlayerUpgradeCard playerCard -> playerCard.apply(this);
            case TowerUpgradeCard towerCard -> {
                appliedTowerUpgrades.add(towerCard);
                for (Tower tower : towers) {
                    towerCard.apply(tower);
                }
            }
        }
    }

    public UpgradeCard buyShopCard(String cardId) {
        if (status == GameStatus.VICTORY || status == GameStatus.GAME_OVER) {
            throw new IllegalStateException("実行できるステータスではありません");
        }
        UpgradeCard card = cardPool.findShopCardById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("指定されたショップカードが見つかりません"));
        if (gold < card.getCost()) {
            throw new IllegalStateException("指定されたコスト以下のゴールドしか所持していません");
        }
        gold -= card.getCost();
        applyCard(card);
        return card;
    }

    public UpgradeCard selectRewardCard(String cardId) {
        if (status != GameStatus.REWARD_SELECTION) {
            throw new IllegalStateException("ステータスが受け取る状態になっていません");
        }
        UpgradeCard selected = null;
        for (UpgradeCard card : pendingRewardCards) {
            if (card.getId().equals(cardId)) {
                selected = card;
                break;
            }
        }
        if (selected == null) {
            throw new IllegalArgumentException("取得されたものがありません");
        }
        acquiredRewardCardIds.add(selected.getId());
        applyCard(selected);
        pendingRewardCards = List.of();
        status = GameStatus.PREPARING;
        return selected;
    }

    public void healBase(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.baseHp = Math.min(maxBaseHp, baseHp + amount);
    }

    public void addGold(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("入力された値が不正です");
        }
        this.gold += amount;
    }

    public EnemyRoute getRoute() {
        return route;
    }

    public int getMaxWave() {
        return maxWave;
    }

    public int getBaseHp() {
        return baseHp;
    }

    public int getGold() {
        return gold;
    }

    public int getCurrentWave() {
        return currentWave;
    }

    public GameStatus getStatus() {
        return status;
    }

    public List<Tower> getTowers() {
        return List.copyOf(towers);
    }

    public List<Enemy> getEnemies() {
        return List.copyOf(enemies);
    }

    public int getMaxHp() {
        return maxBaseHp;
    }

    public List<UpgradeCard> getShopCards() {
        return cardPool.getShopCards();
    }

    public List<UpgradeCard> getPendingRewardCards() {
        return List.copyOf(pendingRewardCards);
    }

}
