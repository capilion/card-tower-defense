package com.example.cardtowerdefense.controller;

import com.example.cardtowerdefense.dto.GameStateDto;
import com.example.cardtowerdefense.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * タワーディフェンスゲームの状態取得および操作リクエストを受け付けるREST APIコントローラ。
 */
@RestController
@RequestMapping("/api/game")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    public record PlaceTowerRequest(double x, double y) {
    }

    public record CardActionRequest(String cardId) {
    }

    @GetMapping("/state")
    public GameStateDto getState() {
        return gameService.getState();
    }

    @PostMapping("/reset")
    public GameStateDto resetGame() {
        return gameService.resetGame();
    }

    @PostMapping("/wave")
    public GameStateDto startNextWave() {
        return gameService.startNextWave();
    }

    @PostMapping("/towers")
    public GameStateDto placeTower(@RequestBody PlaceTowerRequest request) {
        return gameService.placeTower(request.x(), request.y());
    }

    @PostMapping("/shop/buy")
    public GameStateDto buyShopCard(@RequestBody CardActionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("カードIDが指定されていません");
        }
        return gameService.buyShopCard(request.cardId());
    }

    @PostMapping("/rewards/select")
    public GameStateDto selectRewardCard(@RequestBody CardActionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("カードIDが指定されていません");
        }
        return gameService.selectRewardCard(request.cardId());
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleGameError(RuntimeException e) {
        return Map.of("message", e.getMessage());
    }

}
