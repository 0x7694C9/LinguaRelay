package com.aurora.listener;

import com.aurora.Translation;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class ChatListener implements Listener {

    private final Translation plugin;

    public ChatListener(Translation plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        Component originalMessage = event.message();
        String rawText = PlainTextComponentSerializer.plainText().serialize(originalMessage);
        String sourceLang = plugin.getPlayerLanguageService().getLanguage(sender.getUniqueId());

        // Work on a copy of the viewer set so we can mutate it safely
        var viewers = event.viewers();

        // Find every Player recipient that needs a different language
        // and handle them ourselves, removing them from the default broadcast.
        viewers.removeIf(audience -> {
            if (!(audience instanceof Player recipient)) return false;

            String targetLang = plugin.getPlayerLanguageService().getLanguage(recipient.getUniqueId());
            if (sourceLang.equalsIgnoreCase(targetLang)) return false; // leave in default broadcast

            // Remove from default broadcast and send a translated copy
            plugin.getLibreTranslateService()
                    .translate(rawText, sourceLang, targetLang)
                    .thenAccept(translated -> {
                        Component translatedMsg = Component.text(translated);
                        // Re-use EssentialsChat's renderer so the format is identical
                        Component formatted = event.renderer().render(
                                sender, sender.displayName(), translatedMsg, recipient
                        );
                        recipient.sendMessage(formatted);
                    });

            return true; // remove from default viewer set
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getPlayerLanguageService().evict(event.getPlayer().getUniqueId());
    }
}