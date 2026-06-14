package com.aurora.service;


import com.aurora.Translation;
import com.aurora.database.DatabaseManager;
import com.aurora.model.PlayerLanguage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerLanguageService {

    private final DatabaseManager databaseManager;
    private final Map<UUID, String> cache = new ConcurrentHashMap<>();

    public PlayerLanguageService(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public String getLanguage(UUID uuid) {
        return cache.computeIfAbsent(uuid, id ->
                databaseManager.getPlayerLanguage(id)
                        .map(PlayerLanguage::getLanguageCode)
                        .orElse("en")
        );
    }

    public void setLanguage(UUID uuid, String languageCode) {
        cache.put(uuid, languageCode);
        databaseManager.setPlayerLanguage(uuid, languageCode);
        Translation.getInstance().getSLF4JLogger().debug("[Translation] Set language for {} -> {}", uuid, languageCode);
    }

    public void evict(UUID uuid) {
        cache.remove(uuid);
    }
}