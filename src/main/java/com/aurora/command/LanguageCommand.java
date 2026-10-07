package com.aurora.command;

import com.aurora.Translation;
import com.aurora.util.LanguageRegistry;
import com.aurora.util.TUtil;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;


public class LanguageCommand implements BasicCommand 
{
    private final Translation plugin;

    public LanguageCommand(Translation plugin) 
    {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack stack, String @NonNull [] args) 
    {
        if (!(stack.getSender() instanceof Player player)) 
        {
            stack.getSender().sendMessage(TUtil.miniMessage("<red>This command can only be used by players."));
            return;
        }

        Map<String, String> supportedLanguages = LanguageRegistry.getSupportedLanguages(plugin);
        if (args.length == 0) 
        {
            player.sendMessage(TUtil.miniMessage("<gold>Usage: <white>/language <code|list|current>"));
            player.sendMessage(TUtil.miniMessage("<gray>Tip: use /language list to browse supported languages."));
            return;
        }

        switch (args[0].toLowerCase()) 
        {
            case "list" -> 
            {
                player.sendMessage(TUtil.miniMessage("<green>Supported languages:"));
                supportedLanguages.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> player.sendMessage(TUtil.miniMessage(
                                "<dark_gray>• <white><code> <gray>- <language>",
                                Placeholder.unparsed("code", entry.getKey()),
                                Placeholder.unparsed("language", entry.getValue()))));
            }
            case "current" -> 
            {
                String current = plugin.getPlayerLanguageService().getLanguage(player.getUniqueId());
                String name = supportedLanguages.getOrDefault(current, current);
                player.sendMessage(TUtil.miniMessage("<green>Your current language is: <name> (<code>)",
                        Placeholder.unparsed("name", name),
                        Placeholder.unparsed("code", current)));
            }
            case "help" -> 
            {
                player.sendMessage(TUtil.miniMessage("<gold>Language help:<white> /language <code> | /language list | /language current"));
            }
            default -> 
            {
                String code = LanguageRegistry.normalizeLanguageCode(args[0]);
                if (!supportedLanguages.containsKey(code)) {
                    player.sendMessage(TUtil.miniMessage("<red>Unknown language code: <code>. Use /language list to see all options.",
                            Placeholder.unparsed("code", code)));
                    return;
                }

                plugin.getPlayerLanguageService().setLanguage(player.getUniqueId(), code);
                player.sendMessage(TUtil.miniMessage("<green>Language set to: <language> (<code>)",
                        Placeholder.unparsed("code", code),
                        Placeholder.unparsed("language", supportedLanguages.get(code))));
            }
        }
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack stack, String[] args) 
    {
        if (args.length == 1) 
            {
            List<String> completions = new ArrayList<>();
            completions.add("list");
            completions.add("current");
            completions.add("help");
            LanguageRegistry.getSupportedLanguages(plugin).keySet().stream()
                    .filter(code -> code.startsWith(LanguageRegistry.normalizeLanguageCode(args[0])))
                    .forEach(completions::add);
            return completions;
        }
        return List.of();
    }
}