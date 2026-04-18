package com.sentiment.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Holds all vote counts in memory using thread-safe atomic counters.
 *
 * Valid emoji IDs (must match the frontend EMOJIS[].id values):
 *   rocket   → 🚀 Excited
 *   sleeping → 😴 Bored
 *   thinking → 🤔 Confused
 *   fire     → 🔥 Loving it!
 */
@Service
public class VoteService {

    /** The exact set of emoji IDs accepted by this API. */
    private static final Set<String> VALID_EMOJIS =
            Set.of("rocket", "sleeping", "thinking", "fire");

    /** Thread-safe map of emoji → atomic counter. */
    private final Map<String, AtomicLong> votes = new ConcurrentHashMap<>();

    public VoteService() {
        // Pre-initialise every key so the results map is always complete.
        VALID_EMOJIS.forEach(id -> votes.put(id, new AtomicLong(0)));
    }

    /**
     * Increment the counter for the given emoji ID.
     *
     * @param emojiId one of the four valid IDs
     * @throws IllegalArgumentException if the ID is not recognised
     */
    public void castVote(String emojiId) {
        if (!VALID_EMOJIS.contains(emojiId)) {
            throw new IllegalArgumentException("Unknown emoji id: " + emojiId);
        }
        votes.get(emojiId).incrementAndGet();
    }

    /**
     * Return a snapshot of the current vote counts for all emojis.
     * Each value is a plain {@code long} so Jackson serialises it directly.
     *
     * @return map of { emojiId → count }
     */
    public Map<String, Long> getResults() {
        Map<String, Long> snapshot = new ConcurrentHashMap<>();
        votes.forEach((id, counter) -> snapshot.put(id, counter.get()));
        return snapshot;
    }
}
