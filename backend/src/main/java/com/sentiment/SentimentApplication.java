package com.sentiment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Live Classroom Sentiment Dashboard backend.
 * Exposes two endpoints:
 *   POST /vote/{emoji}  — cast a vote for the given emoji
 *   GET  /results       — fetch current vote counts for all emojis
 */
@SpringBootApplication
public class SentimentApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentimentApplication.class, args);
    }
}
