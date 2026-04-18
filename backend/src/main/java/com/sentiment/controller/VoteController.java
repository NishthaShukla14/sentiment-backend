package com.sentiment.controller;

import com.sentiment.service.VoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller exposing the two public endpoints consumed by the frontend.
 *
 *  POST /vote/{emojiId}  → cast a single vote
 *  GET  /results         → retrieve all vote counts as JSON
 *
 * CORS is opened to all origins so the static HTML frontend (Vercel, file://,
 * or any other host) can reach this API without browser CORS errors.
 */
@RestController
@CrossOrigin(origins = "*")   // Allow every origin — tighten for production
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    /**
     * Cast a vote for the specified emoji.
     *
     * @param emojiId path variable — one of: rocket | sleeping | thinking | fire
     * @return 200 OK with a confirmation message, or 400 if the ID is invalid
     */
    @PostMapping("/vote/{emojiId}")
    public ResponseEntity<Map<String, String>> vote(@PathVariable String emojiId) {
        try {
            voteService.castVote(emojiId);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Vote recorded for: " + emojiId
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Retrieve the current vote counts for all four emojis.
     *
     * Response example:
     * {
     *   "rocket":   12,
     *   "sleeping":  3,
     *   "thinking":  7,
     *   "fire":      9
     * }
     */
    @GetMapping("/results")
    public ResponseEntity<Map<String, Long>> results() {
        return ResponseEntity.ok(voteService.getResults());
    }

    /**
     * Simple health-check endpoint used by Render's health monitor
     * and by the frontend to detect if the server is awake.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
