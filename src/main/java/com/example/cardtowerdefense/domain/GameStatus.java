package com.example.cardtowerdefense.domain;

/**
 * ゲーム全体の進行状態を表す列挙型。
 */
public enum GameStatus {

    PREPARING,
    IN_WAVE,
    VICTORY,
    GAME_OVER,
    REWARD_SELECTION;

}
