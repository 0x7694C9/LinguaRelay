package com.aurora.service;

import com.aurora.Translation;
import com.aurora.util.TLog;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class LibreTranslateService
{
    private final Translation plugin;
    private final HttpClient httpClient;

    public LibreTranslateService(Translation plugin)
    {
        this.plugin = plugin;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Detects the language of the given text.
     * Returns the detected language code (e.g. "ru", "en"), or "en" as a fallback.
     */
    public CompletableFuture<String> detect(String text)
    {
        final String baseUrl = plugin.getConfig().getString("libretranslate.url", "http://localhost:5000/translate");
        final String detectUrl = baseUrl.replace("/translate", "/detect");
        final String apiKey = plugin.getConfig().getString("libretranslate.api_key", "");

        final JsonObject body = new JsonObject();
        body.addProperty("q", text);
        if (!apiKey.isEmpty()) {
            body.addProperty("api_key", apiKey);
        }

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(detectUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response ->
                {
                    if (response.statusCode() != 200)
                    {
                        TLog.warning("LibreTranslate /detect returned HTTP " + response.statusCode());
                        return "en";
                    }
                    try
                    {
                        final JsonArray arr = JsonParser.parseString(response.body()).getAsJsonArray();
                        if (arr.isEmpty()) return "en";
                        // Results are sorted by confidence descending; take the top one
                        return arr.get(0).getAsJsonObject().get("language").getAsString();
                    }
                    catch (Exception e)
                    {
                        TLog.warning("Failed to parse /detect response", e);
                        return "en";
                    }
                })
                .exceptionally(ex ->
                {
                    TLog.warning("LibreTranslate /detect request failed", ex);
                    return "en";
                });
    }

    /**
     * Translates text from sourceLang to targetLang.
     * Returns the original text if translation fails or langs are equal.
     */
    public CompletableFuture<String> translate(String text, String sourceLang, String targetLang)
    {
        if (sourceLang.equalsIgnoreCase(targetLang))
            return CompletableFuture.completedFuture(text);

        final String url = plugin.getConfig().getString("libretranslate.url", "http://localhost:5000/translate");
        final String apiKey = plugin.getConfig().getString("libretranslate.api_key", "");

        final JsonObject body = new JsonObject();
        body.addProperty("q", text);
        body.addProperty("source", sourceLang);
        body.addProperty("target", targetLang);
        if (!apiKey.isEmpty())
            body.addProperty("api_key", apiKey);

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response ->
                {
                    if (response.statusCode() != 200)
                    {
                        TLog.warning("LibreTranslate returned HTTP " + response.statusCode());
                        return text;
                    }
                    try
                    {
                        final JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                        return json.get("translatedText").getAsString();
                    }
                    catch (Exception e)
                    {
                        TLog.warning("Failed to parse /translate response", e);
                        return text;
                    }
                })
                .exceptionally(ex ->
                {
                    TLog.warning("LibreTranslate request failed", ex);
                    return text;
                });
    }
}