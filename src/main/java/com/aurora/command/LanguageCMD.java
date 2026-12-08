package com.aurora.command;

import com.aurora.LinguaRelay;
import com.aurora.util.LanguageRegistry;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.gamingto12.api.minecraft.command.HexalonCommand;
import me.gamingto12.api.minecraft.command.annotation.CommandParameters;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.Map;

@CommandParameters(
        name = "language",
        description = "Set your translation language, view your current translation setting, or list supported languages.",
        aliases = "lang",
        usage = "/<command> [code|help|list|current]")
public class LanguageCMD extends HexalonCommand<LinguaRelay>
{
    private final Map<String, String> supportedLanguages = LanguageRegistry.getSupportedLanguages(plugin);

    @Override
    public void build(LiteralArgumentBuilder<CommandSourceStack> root)
    {
        root.then(argument("code", StringArgumentType.word()).executes(executes(ctx ->
        {
            final String code = LanguageRegistry.normalizeLanguageCode(StringArgumentType.getString(ctx, "code"));
            if (!supportedLanguages.containsKey(code))
            {
                msg(sender(ctx), "<red>Unknown language code: <code>. Use /language list to see all options.",
                        Placeholder.unparsed("code", code));
                return;
            }

            final Player player = playerSender(ctx);
            plugin.getPlayerLanguageService().setLanguage(player.getUniqueId(), code);
            msg(sender(ctx), "<green>Language set to: <language> (<code>)",
                    Placeholder.unparsed("code", code),
                    Placeholder.unparsed("language", supportedLanguages.get(code)));
        })));
        root.then(literal("help").executes(executes(ctx ->
        {
            msg(sender(ctx), "<gold>Language help:<white> /language <code> | /language list | /language current");
        })));
        root.then(literal("list").executes(executes(ctx ->
        {
            msg(sender(ctx), "<green>Supported languages:");
            supportedLanguages.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> msg(sender(ctx),
                            "<dark_gray>• <white><code> <gray>- <language>",
                            Placeholder.unparsed("code", entry.getKey()),
                            Placeholder.unparsed("language", entry.getValue())));
        })));
        root.then(literal("current").executes(executes(ctx ->
        {
            final String current = plugin.getPlayerLanguageService().getLanguage(playerSender(ctx).getUniqueId());
            final String name = supportedLanguages.getOrDefault(current, current);
            msg(sender(ctx), "<green>Your current language is: <name> (<code>)",
                    Placeholder.unparsed("name", name),
                    Placeholder.unparsed("code", current));
        })));
    }
}
