package com.aurora.service;


import com.aurora.Translation;
import com.aurora.database.DatabaseManager;
import com.aurora.model.PlayerLanguage;
import com.aurora.util.TLog;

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
        TLog.debug("[Translation] Set language for {0} -> {1}", uuid, languageCode);
    }

    public void evict(UUID uuid) {
        cache.remove(uuid);
    }
}