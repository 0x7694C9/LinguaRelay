package com.aurora.listener;

import com.aurora.Translation;
import com.aurora.util.TLog;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.gamingto12.api.minecraft.listener.HexalonListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ChatListener extends HexalonListener<Translation>
{
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event)
    {
        final Player sender = event.getPlayer();
        final Component originalMessage = event.message();
        final String rawText = PlainTextComponentSerializer.plainText().serialize(originalMessage);

        final Component alreadyFormatted = event.renderer().render(
                sender, sender.displayName(), originalMessage, sender
        );

        event.setCancelled(true);

        // Snapshot recipients now before the event is done
        final List<Player> recipients = event.viewers().stream()
                .filter(a -> a instanceof Player)
                .map(a -> (Player) a)
                .toList();

        // Also send to console
        plugin.getServer().getConsoleSender().sendMessage(
                event.renderer().render(sender, sender.displayName(), originalMessage, sender)
        );

        // Detect the actual written language first, then fan out translations
        plugin.getLibreTranslateService().detect(rawText).thenAccept(detectedLang -> {
            TLog.debug("[Translation] Detected language: {0} for: {1}", detectedLang, rawText);

            final Map<String, List<Player>> byLang = new HashMap<>();
            for (Player recipient : recipients)
            {
                final String targetLang = plugin.getPlayerLanguageService().getLanguage(recipient.getUniqueId());
                TLog.debug("[Translation] Recipient {0} wants: {1}", recipient.getName(), targetLang);
                byLang.computeIfAbsent(targetLang, k -> new ArrayList<>()).add(recipient);
            }

            final List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (var entry : byLang.entrySet())
            {
                final String targetLang = entry.getKey();
                final List<Player> group = entry.getValue();

                final CompletableFuture<Void> future;

                if (detectedLang.equalsIgnoreCase(targetLang))
                {
                    future = CompletableFuture.runAsync(() ->
                    {
                        for (Player p : group) {
                            plugin.getServer().getScheduler().runTask(plugin, () -> p.sendMessage(alreadyFormatted));
                        }
                    });
                }
                else
                {
                    future = plugin.getLibreTranslateService()
                            .translate(rawText, detectedLang, targetLang)
                            .thenAccept(translated -> {
                                TLog.debug("[Translation] Translated: {0} for: {1}", translated, rawText);
                                // Replace just the message text inside the already-formatted component
                                final Component translatedMsg = alreadyFormatted.replaceText(
                                        config -> config.matchLiteral(rawText).replacement(translated)
                                );
                                for (Player p : group) {
                                    plugin.getServer().getScheduler().runTask(plugin, () -> p.sendMessage(translatedMsg));
                                }
                            });
                }

                futures.add(future);
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event)
    {
        plugin.getPlayerLanguageService().evict(event.getPlayer().getUniqueId());
    }
}