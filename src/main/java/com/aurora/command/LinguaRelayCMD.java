package com.aurora.command;

import com.aurora.LinguaRelay;
import com.aurora.util.TLog;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.gamingto12.api.minecraft.command.HexalonCommand;
import me.gamingto12.api.minecraft.command.annotation.CommandParameters;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

@CommandParameters(name = "linguarelay", description = "Get information about the plugin or reload it")
public class LinguaRelayCMD extends HexalonCommand<LinguaRelay>
{
    @Override
    public void build(LiteralArgumentBuilder<CommandSourceStack> root)
    {
        root.then(literal("info")
                .executes(executes(ctx -> showInfo(sender(ctx)))));
        root.then(literal("reload")
                .executes(executes(ctx -> reload(sender(ctx)))));
        root.then(literal("help"))
                .executes(executes(ctx -> showHelp(sender(ctx))));
    }

    private void showInfo(final CommandSender sender)
    {
        msg(sender,
                """
                <#025385>LinguaRelay <dark_gray>• <#038298>Per-player translation
                <gray>Author <white>0x7694C9
                <gray>Version <white><version>
                <gray>Built using the LibreTranslate API
                """,
                Placeholder.unparsed("version", plugin.getPluginMeta().getVersion()));
    }

    private void reload(final CommandSender sender)
    {
        if (!sender.hasPermission("linguarelay.reload"))
        {
            msg(sender, "<#ED4245>You don't have permission to do that.");
            return;
        }
        try
        {
            plugin.reloadConfig();
            msg(sender, "<#57F287>Configuration successfully reloaded!");
        }
        catch (Exception e)
        {
            TLog.error("Failed to reload configuration", e);
            msg(sender, "<#ED4245>There was a problem reloading the plugin.");
        }
    }

    private void showHelp(final CommandSender sender)
    {
        msg(sender, """
                    <#025385>LinguaRelay commands
                    <dark_gray>» <#038298>/language <code> - set your preferred language"
                    <dark_gray>» <#038298>/language list - show a list of supported languages
                    <dark_gray>» <#038298>/language current - show your configured language
                    <dark_gray>» <#038298>/linguarelay info - get information about the plugin
                    <dark_gray>» <#038298>/linguarelay reload - (admin command) reload the plugin config
                    """);
    }
}
