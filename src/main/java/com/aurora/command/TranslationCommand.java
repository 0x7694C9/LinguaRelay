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
            if (!stack.getSender().hasPermission("translation.reload"))
            {
                stack.getSender().sendMessage(
                        TUtil.miniMessage("<dark_gray>—————————— <#025385><b>Translation <dark_gray>——————————"));
                stack.getSender().sendMessage(
                        TUtil.miniMessage("<dark_gray>» <#038298>Version: 1.0"));
                stack.getSender().sendMessage(
                        TUtil.miniMessage("<dark_gray>» <#038298>Author: 0x7694C9"));
                stack.getSender().sendMessage(
                        TUtil.miniMessage("<dark_gray>» <#038298>Per-player translation via LibreTranslate"));
            }
            return;
        }

        if (args[0].equalsIgnoreCase("reload"))
        {
            try
            {
                plugin.reloadConfig();
                stack.getSender().sendMessage(TUtil.miniMessage("<#04E2B7>Translation plugin reloaded successfully!"));
            }
            catch (Exception e)
            {
                TLog.error("Failed to load configuration", e);
                stack.getSender().sendMessage(TUtil.miniMessage("<#743c55>There was a problem reloading the plugin."));
            }
        }
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack stack, String @NonNull [] args)
    {
        if (args.length == 1)
        {
            List<String> completions = new ArrayList<>();
            completions.add("reload");
            return completions;
        }
        return List.of();
    }
}
