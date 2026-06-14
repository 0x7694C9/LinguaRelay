package com.aurora.service;


import com.aurora.database.DatabaseManager;
import com.aurora.model.PlayerLanguage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches player language preferences in memory and syncs to SQLite.
 */
public class PlayerLanguageService {

    private final DatabaseManager databaseManager;
    // uuid -> language code, e.g. "en", "fr"
    private final Map<UUID, String> cache = new ConcurrentHashMap<>();

    public PlayerLanguageService(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Returns the language code for a player, falling back to "en" if unset.
     * Loads from the database on first access and caches the result.
     */
    public String getLanguage(UUID uuid) {
        return cache.computeIfAbsent(uuid, id ->
                databaseManager.getPlayerLanguage(id)
                        .map(PlayerLanguage::getLanguageCode)
                        .orElse("en")
        );
    }

    /**
     * Updates the player's language both in cache and in the database.
     */
    public void setLanguage(UUID uuid, String languageCode) {
        cache.put(uuid, languageCode);
        databaseManager.setPlayerLanguage(uuid, languageCode);
    }

    /**
     * Removes a player's entry from the in-memory cache (call on quit).
     */
    public void evict(UUID uuid) {
        cache.remove(uuid);
    }
}