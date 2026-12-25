package com.example.cardtowerdefense.domain;

import java.util.ArrayList;
import java.util.List;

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

    public GameSession(EnemyRoute route, int initialBaseHp, int initialGold, int maxWaves) {
        if (route == null || initialBaseHp <= 0 || initialGold < 0 || maxWaves <= 0) {
            throw new IllegalArgumentException("不正な初期状態です");
        }
        this.route = route;
        this.maxWave = maxWaves;
        this.baseHp = initialBaseHp;
        this.maxBaseHp = initialBaseHp;
        this.gold = initialGold;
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
                status = GameStatus.PREPARING;
            }
        }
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

}
