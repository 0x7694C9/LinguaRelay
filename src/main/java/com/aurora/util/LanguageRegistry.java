package com.aurora.util;

import com.aurora.Translation;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class LanguageRegistry 
{
    private static final Map<String, String> DEFAULT_LANGUAGES = Map.ofEntries(
            Map.entry("en", "English"),
            Map.entry("es", "Spanish"),
            Map.entry("fr", "French"),
            Map.entry("de", "German"),
            Map.entry("it", "Italian"),
            Map.entry("pt", "Portuguese"),
            Map.entry("ru", "Russian"),
            Map.entry("ja", "Japanese"),
            Map.entry("ko", "Korean"),
            Map.entry("zh", "Chinese")
    );

    private LanguageRegistry() {}

    public static Map<String, String> getSupportedLanguages(Translation plugin) 
    {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("translation.supported-languages");
        if (section == null)
            return new LinkedHashMap<>(DEFAULT_LANGUAGES);

        Map<String, String> supported = new LinkedHashMap<>();
        for (String key : section.getKeys(false)) 
        {
            String code = normalizeLanguageCode(key);
            String label = section.getString(key, key);
            if (!code.isEmpty() && !label.isBlank())
                supported.put(code, label);
        }

        return supported.isEmpty() ? new LinkedHashMap<>(DEFAULT_LANGUAGES) : supported;
    }

    public static String normalizeLanguageCode(String code) 
    {
        if (code == null)
            return "";
        return code.trim().toLowerCase(Locale.ROOT);
    }

    public static String getDefaultLanguage(Translation plugin) 
    {
        String configured = plugin.getConfig().getString("translation.default-language", "en");
        String normalized = normalizeLanguageCode(configured);
        return getSupportedLanguages(plugin).containsKey(normalized) ? normalized : "en";
    }

    public static boolean isSupported(Translation plugin, String code)
    {
        return getSupportedLanguages(plugin).containsKey(normalizeLanguageCode(code));
    }
}
