package com.sentiment.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Holds all vote counts in memory using thread-safe atomic counters.
 * Enforces one vote per session using a ConcurrentHashMap key-set as a Set.
 *
 * Session identity comes from the X-Session-ID request header (a UUID
 * generated in the browser and persisted in localStorage). This avoids
 * IP-based checks which break when multiple students share the same WiFi.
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

    /**
     * Acts as a ConcurrentHashSet — stores every session ID that has already
     * cast a vote. Using a dummy Boolean value because Java has no built-in
     * ConcurrentHashSet.
     */
    private final Set<String> votedSessions =
            ConcurrentHashMap.newKeySet();

    public VoteService() {
        VALID_EMOJIS.forEach(id -> votes.put(id, new AtomicLong(0)));
    }

    /**
     * Attempt to cast a vote for the given emoji from a specific browser session.
     *
     * @param emojiId   one of the four valid IDs
     * @param sessionId UUID string sent from the browser (X-Session-ID header)
     * @throws IllegalArgumentException if the emoji ID is not recognised
     * @throws DuplicateVoteException   if this sessionId has already voted
     */
    public void castVote(String emojiId, String sessionId) {
        if (!VALID_EMOJIS.contains(emojiId)) {
            throw new IllegalArgumentException("Unknown emoji id: " + emojiId);
        }

        // add() returns false if the element was already present — atomic check-and-set
        boolean isNewVote = votedSessions.add(sessionId);
        if (!isNewVote) {
            throw new DuplicateVoteException("Session " + sessionId + " has already voted.");
        }

        votes.get(emojiId).incrementAndGet();
    }

    /**
     * Return a snapshot of the current vote counts for all emojis.
     *
     * @return map of { emojiId → count }
     */
    public Map<String, Long> getResults() {
        Map<String, Long> snapshot = new ConcurrentHashMap<>();
        votes.forEach((id, counter) -> snapshot.put(id, counter.get()));
        return snapshot;
    }

    /**
     * Reset all vote counts and clear the voted-sessions registry.
     * Useful between class sessions or rounds of voting.
     */
    public void resetAll() {
        votes.replaceAll((id, counter) -> new AtomicLong(0));
        votedSessions.clear();
    }

    // ─── Inner exception ──────────────────────────────────────────────────────
    public static class DuplicateVoteException extends RuntimeException {
        public DuplicateVoteException(String message) {
            super(message);
        }
    }
}
