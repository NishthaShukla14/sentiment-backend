package com.sentiment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VoteServiceTest {

    private VoteService voteService;

    @BeforeEach
    void setUp() {
        voteService = new VoteService();
    }

    @Test
    void initialCountsAreAllZero() {
        Map<String, Long> results = voteService.getResults();
        assertEquals(4, results.size());
        results.values().forEach(count -> assertEquals(0L, count));
    }

    @Test
    void castVoteIncrementsCorrectCounter() {
        voteService.castVote("rocket");
        voteService.castVote("rocket");
        voteService.castVote("fire");

        Map<String, Long> results = voteService.getResults();
        assertEquals(2L, results.get("rocket"));
        assertEquals(1L, results.get("fire"));
        assertEquals(0L, results.get("sleeping"));
        assertEquals(0L, results.get("thinking"));
    }

    @Test
    void castVoteThrowsForUnknownEmoji() {
        assertThrows(IllegalArgumentException.class,
                () -> voteService.castVote("unknown_emoji"));
    }

    @Test
    void allValidEmojisAccepted() {
        assertDoesNotThrow(() -> {
            voteService.castVote("rocket");
            voteService.castVote("sleeping");
            voteService.castVote("thinking");
            voteService.castVote("fire");
        });
    }
}
