package com.aurora.service;

import com.aurora.LinguaRelay;
import com.aurora.database.DatabaseManager;
import com.aurora.model.PlayerLanguage;
import com.aurora.util.LanguageRegistry;
import com.aurora.util.TLog;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerLanguageService
{
    private final LinguaRelay plugin;
    private final DatabaseManager databaseManager;
    private final Map<UUID, String> cache = new ConcurrentHashMap<>();

    public PlayerLanguageService(LinguaRelay plugin, DatabaseManager databaseManager)
    {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
    }

    public String getLanguage(UUID uuid)
    {
        return cache.computeIfAbsent(uuid, id ->
                databaseManager.getPlayerLanguage(id)
                        .map(PlayerLanguage::getLanguageCode)
                        .map(code -> LanguageRegistry.isSupported(plugin, code) ? code : LanguageRegistry.getDefaultLanguage(plugin))
                        .orElseGet(() -> LanguageRegistry.getDefaultLanguage(plugin))
        );
    }

    public void setLanguage(UUID uuid, String languageCode)
    {
        final String normalized = LanguageRegistry.normalizeLanguageCode(languageCode);
        final String validated = LanguageRegistry.isSupported(plugin, normalized) ? normalized : LanguageRegistry.getDefaultLanguage(plugin);

        cache.put(uuid, validated);
        databaseManager.setPlayerLanguage(uuid, validated);
        TLog.debug("Set language for {0} -> {1}", uuid, validated);
    }

    public void evict(UUID uuid) {
        cache.remove(uuid);
    }
}