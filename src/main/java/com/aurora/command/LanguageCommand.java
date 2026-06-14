package com.aurora.command;

import com.aurora.Translation;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * /language <code>   - set your personal translation language
 * /language list     - show all supported language codes
 * /language current  - show your current language
 */
public class LanguageCommand implements BasicCommand {

    /**
     * Subset of LibreTranslate's supported languages.
     * Extend this map to match whatever your LibreTranslate instance supports.
     */
    private static final Map<String, String> SUPPORTED_LANGUAGES = Map.ofEntries(
            Map.entry("en", "English"),
            Map.entry("ar", "Arabic"),
            Map.entry("zh", "Chinese"),
            Map.entry("fr", "French"),
            Map.entry("de", "German"),
            Map.entry("hi", "Hindi"),
            Map.entry("id", "Indonesian"),
            Map.entry("it", "Italian"),
            Map.entry("ja", "Japanese"),
            Map.entry("ko", "Korean"),
            Map.entry("pl", "Polish"),
            Map.entry("pt", "Portuguese"),
            Map.entry("ru", "Russian"),
            Map.entry("es", "Spanish"),
            Map.entry("tr", "Turkish"),
            Map.entry("uk", "Ukrainian"),
            Map.entry("vi", "Vietnamese")
    );

    private final Translation plugin;

    public LanguageCommand(Translation plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack stack, String @NonNull [] args) {
        if (!(stack.getSender() instanceof Player player)) {
            stack.getSender().sendMessage("This command can only be used by players.");
            return;
        }

        if (args.length == 0) {
            player.sendMessage("Usage: /language <code|list|current>");
            return;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                player.sendMessage("Supported languages:");
                SUPPORTED_LANGUAGES.forEach((code, name) ->
                        player.sendMessage("  " + code + " - " + name));
            }
            case "current" -> {
                String current = plugin.getPlayerLanguageService().getLanguage(player.getUniqueId());
                String name = SUPPORTED_LANGUAGES.getOrDefault(current, current);
                player.sendMessage("Your current language is: " + name + " (" + current + ")");
            }
            default -> {
                String code = args[0].toLowerCase();
                if (!SUPPORTED_LANGUAGES.containsKey(code)) {
                    player.sendMessage("Unknown language code: " + code + ". Use /language list to see all options.");
                    return;
                }
                plugin.getPlayerLanguageService().setLanguage(player.getUniqueId(), code);
                player.sendMessage("Language set to: " + SUPPORTED_LANGUAGES.get(code) + " (" + code + ")");
            }
        }
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack stack, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            completions.add("list");
            completions.add("current");
            SUPPORTED_LANGUAGES.keySet().stream()
                    .filter(c -> c.startsWith(args[0].toLowerCase()))
                    .forEach(completions::add);
            return completions;
        }
        return List.of();
    }
}