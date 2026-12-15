package com.example.cardtowerdefense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * カード強化型タワーディフェンスゲームのアプリケーションエントリポイント。
 */
@SpringBootApplication
@EnableScheduling
public class CardTowerDefenseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardTowerDefenseApplication.class, args);
    }
}
