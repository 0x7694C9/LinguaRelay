package com.aurora.service;

import com.aurora.Translation;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Calls a LibreTranslate instance to translate text asynchronously.
 *
 * Configure the endpoint and optional API key in config.yml:
 *   libretranslate:
 *     url: "<a href="http://localhost:5000/translate">...</a>"
 *     api_key: ""       # leave empty if your instance has no key
 */
public class LibreTranslateService {

    private final Translation plugin;
    private final HttpClient httpClient;

    public LibreTranslateService(Translation plugin) {
        this.plugin = plugin;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Translates {@code text} from {@code sourceLang} to {@code targetLang} asynchronously.
     * Returns the original text if translation fails for any reason.
     */
    public CompletableFuture<String> translate(String text, String sourceLang, String targetLang) {
        if (sourceLang.equalsIgnoreCase(targetLang)) {
            return CompletableFuture.completedFuture(text);
        }

        String url = plugin.getConfig().getString("libretranslate.url", "http://localhost:5000/translate");
        String apiKey = plugin.getConfig().getString("libretranslate.api_key", "");

        JsonObject body = new JsonObject();
        body.addProperty("q", text);
        body.addProperty("source", sourceLang);
        body.addProperty("target", targetLang);
        if (!apiKey.isEmpty()) {
            body.addProperty("api_key", apiKey);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        plugin.getLogger().warning("LibreTranslate returned HTTP " + response.statusCode());
                        return text;
                    }
                    try {
                        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                        return json.get("translatedText").getAsString();
                    } catch (Exception e) {
                        plugin.getLogger().log(Level.WARNING, "Failed to parse LibreTranslate response", e);
                        return text;
                    }
                })
                .exceptionally(ex -> {
                    plugin.getLogger().log(Level.WARNING, "LibreTranslate request failed", ex);
                    return text;
                });
    }
}