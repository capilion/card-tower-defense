package com.example.cardtowerdefense.service;

import com.example.cardtowerdefense.domain.EnemyRoute;
import com.example.cardtowerdefense.domain.GameSession;
import com.example.cardtowerdefense.domain.Position;
import com.example.cardtowerdefense.dto.GameStateDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ゲームセッションのライフサイクル管理および定期更新ループを提供するサービスクラス。
 */
@Service
public class GameService {
    private GameSession session;

    public GameService() {
        resetGame();
    }

    public synchronized GameStateDto resetGame() {
        EnemyRoute route = new EnemyRoute(List.of(
                new Position(0, 100),
                new Position(250, 100),
                new Position(250, 380),
                new Position(550, 380),
                new Position(550, 150),
                new Position(800, 150)));
        this.session = new GameSession(route, 10, 50, 5);
        return GameStateDto.from(this.session);
    }

    public synchronized GameStateDto getState() {
        return GameStateDto.from(this.session);
    }

    public synchronized GameStateDto placeTower(double x, double y) {
        this.session.placeTower(new Position(x, y));
        return GameStateDto.from(this.session);
    }

    public synchronized GameStateDto startNextWave() {
        this.session.startNextWave();
        return GameStateDto.from(this.session);
    }

    public synchronized GameStateDto buyShopCard(String cardId) {
        this.session.buyShopCard(cardId);
        return GameStateDto.from(this.session);
    }

    public synchronized GameStateDto selectRewardCard(String cardId) {
        this.session.selectRewardCard(cardId);
        return GameStateDto.from(this.session);
    }

    @Scheduled(fixedRate = 50)
    public synchronized void tick() {
        this.session.update(0.05);
    }
}
