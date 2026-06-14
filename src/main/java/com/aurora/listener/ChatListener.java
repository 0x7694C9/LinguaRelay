package com.aurora.listener;

import com.aurora.Translation;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Intercepts chat at HIGHEST priority so other plugins have already processed it.
 * Cancels the original broadcast, then sends each online player their own
 * translated copy asynchronously.
 */
public class ChatListener implements Listener {

    private final Translation plugin;

    public ChatListener(Translation plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        // Prevent the default broadcast; we handle delivery ourselves.
        event.setCancelled(true);

        Player sender = event.getPlayer();
        Component originalMessage = event.message();
        String rawText = PlainTextComponentSerializer.plainText().serialize(originalMessage);
        Component renderedFormat = event.renderer().render(sender, sender.displayName(), originalMessage, sender);

        String sourceLang = plugin.getPlayerLanguageService().getLanguage(sender.getUniqueId());

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            String targetLang = plugin.getPlayerLanguageService().getLanguage(recipient.getUniqueId());

            if (sourceLang.equalsIgnoreCase(targetLang)) {
                recipient.sendMessage(renderedFormat);
                continue;
            }

            final Player finalRecipient = recipient;
            plugin.getLibreTranslateService()
                    .translate(rawText, sourceLang, targetLang)
                    .thenAccept(translated -> {
                        Component translatedMessage = Component.text(translated);
                        Component translatedFormatted = event.renderer().render(
                                sender, sender.displayName(), translatedMessage, finalRecipient
                        );
                        // sendMessage is thread-safe in Paper
                        finalRecipient.sendMessage(translatedFormatted);
                    });
        }

        // Also log to console with the original text
        plugin.getServer().getConsoleSender().sendMessage(renderedFormat);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getPlayerLanguageService().evict(event.getPlayer().getUniqueId());
    }
}