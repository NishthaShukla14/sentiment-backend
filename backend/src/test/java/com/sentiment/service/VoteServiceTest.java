package com.sentiment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class VoteServiceTest {

    private VoteService voteService;

    @BeforeEach
    void setUp() {
        voteService = new VoteService();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private String newSession() { return UUID.randomUUID().toString(); }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test
    void initialCountsAreAllZero() {
        Map<String, Long> results = voteService.getResults();
        assertEquals(4, results.size());
        results.values().forEach(count -> assertEquals(0L, count));
    }

    @Test
    void castVoteIncrementsCorrectCounter() {
        voteService.castVote("rocket",   newSession());
        voteService.castVote("rocket",   newSession());
        voteService.castVote("fire",     newSession());

        Map<String, Long> results = voteService.getResults();
        assertEquals(2L, results.get("rocket"));
        assertEquals(1L, results.get("fire"));
        assertEquals(0L, results.get("sleeping"));
        assertEquals(0L, results.get("thinking"));
    }

    @Test
    void sameSessionCannotVoteTwice() {
        String session = newSession();
        voteService.castVote("rocket", session);

        assertThrows(VoteService.DuplicateVoteException.class,
                () -> voteService.castVote("fire", session));
    }

    @Test
    void differentSessionsCanVoteSameEmoji() {
        assertDoesNotThrow(() -> {
            voteService.castVote("rocket", newSession());
            voteService.castVote("rocket", newSession());
            voteService.castVote("rocket", newSession());
        });
        assertEquals(3L, voteService.getResults().get("rocket"));
    }

    @Test
    void castVoteThrowsForUnknownEmoji() {
        assertThrows(IllegalArgumentException.class,
                () -> voteService.castVote("unknown_emoji", newSession()));
    }

    @Test
    void allValidEmojisAccepted() {
        assertDoesNotThrow(() -> {
            voteService.castVote("rocket",   newSession());
            voteService.castVote("sleeping", newSession());
            voteService.castVote("thinking", newSession());
            voteService.castVote("fire",     newSession());
        });
    }

    @Test
    void resetClearsVotesAndSessions() {
        String session = newSession();
        voteService.castVote("rocket", session);

        voteService.resetAll();

        // Counts should be zero
        voteService.getResults().values().forEach(c -> assertEquals(0L, c));

        // Same session should be allowed to vote again after reset
        assertDoesNotThrow(() -> voteService.castVote("fire", session));
    }
}
