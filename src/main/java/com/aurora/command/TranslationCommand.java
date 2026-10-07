package com.aurora.command;

import com.aurora.Translation;
import com.aurora.util.TLog;
import com.aurora.util.TUtil;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TranslationCommand implements BasicCommand
{
    private final Translation plugin;

    public TranslationCommand(Translation plugin)
    {
        this.plugin = plugin;
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, String @NonNull [] args)
    {
        if (args.length == 0)
        {
            stack.getSender().sendMessage(
                    TUtil.miniMessage("<dark_gray>—————————— <#025385><b>Translation <dark_gray>——————————"));
            stack.getSender().sendMessage(
                    TUtil.miniMessage("<dark_gray>» <#038298>Version: 1.0"));
            stack.getSender().sendMessage(
                    TUtil.miniMessage("<dark_gray>» <#038298>Author: 0x7694C9"));
            stack.getSender().sendMessage(
                    TUtil.miniMessage("<dark_gray>» <#038298>Per-player translation via LibreTranslate"));
            stack.getSender().sendMessage(
                    TUtil.miniMessage("<dark_gray>—————————— <#025385><b>Translation <dark_gray>——————————"));
            return;
        }

        if (args[0].equalsIgnoreCase("reload"))
        {
            if (!stack.getSender().hasPermission("translation.reload"))
            {
                stack.getSender().sendMessage(TUtil.miniMessage("<#ED4245>You don't have permission to do that."));
                return;
            }
            try
            {
                plugin.reloadConfig();
                stack.getSender().sendMessage(TUtil.miniMessage("<#57F287>Translation plugin reloaded successfully!"));
            }
            catch (Exception e)
            {
                TLog.error("Failed to reload configuration", e);
                stack.getSender().sendMessage(TUtil.miniMessage("<#ED4245>There was a problem reloading the plugin."));
            }
            return;
        }

        if (args[0].equalsIgnoreCase("help"))
        {
            stack.getSender().sendMessage(TUtil.miniMessage("<#025385><b>Translation commands</b>"));
            stack.getSender().sendMessage(TUtil.miniMessage("<dark_gray>» <#038298>/language <code> - set your preferred language"));
            stack.getSender().sendMessage(TUtil.miniMessage("<dark_gray>» <#038298>/language list - show supported languages"));
            stack.getSender().sendMessage(TUtil.miniMessage("<dark_gray>» <#038298>/language current - show your configured language"));
            stack.getSender().sendMessage(TUtil.miniMessage("<dark_gray>» <#038298>/translation reload - reload the plugin config"));
            return;
        }

        stack.getSender().sendMessage(TUtil.miniMessage("<#ED4245>Unknown translation command. Try /translation help."));
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack stack, String @NonNull [] args)
    {
        if (args.length == 1)
        {
            List<String> completions = new ArrayList<>();
            completions.add("reload");
            completions.add("help");
            return completions;
        }
        return List.of();
    }
}
