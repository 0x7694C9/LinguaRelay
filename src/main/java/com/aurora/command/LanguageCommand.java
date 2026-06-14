package com.aurora.command;

import com.aurora.Translation;
import com.aurora.util.TLog;
import com.aurora.util.TUtil;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.*;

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
    public void execute(CommandSourceStack stack, String @NonNull [] args)
    {
        TLog.info("Execute called, args {0}: ", Arrays.toString(args));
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
                player.sendMessage(TUtil.miniMessage("<green>Your current language is: <name> (<code>",
                        Placeholder.unparsed("name", name),
                        Placeholder.unparsed("code", current)));
            }
            default -> {
                String code = args[0].toLowerCase();
                if (!SUPPORTED_LANGUAGES.containsKey(code)) {
                    player.sendMessage(TUtil.miniMessage("<red>Unknown language code: <code>. Use /language list to see all options.",
                            Placeholder.unparsed("code", code)));
                    return;
                }
                plugin.getPlayerLanguageService().setLanguage(player.getUniqueId(), code);
                player.sendMessage(TUtil.miniMessage("<green>Language set to: <language> (<code>)",
                        Placeholder.unparsed("code", code),
                        Placeholder.unparsed("language", SUPPORTED_LANGUAGES.get(code))));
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