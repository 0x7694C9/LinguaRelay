package com.aurora.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;

public class TLog
{
    private static final ComponentLogger logger = ComponentLogger.logger("");
    private static boolean debugEnabled;

    public static void info(String message, Object... strings)
    {
        for (int i = 0; i < strings.length; i++)
        {
            if (strings[i] == null)
            {
                continue;
            }
            if (message.contains("{" + i + "}"))
            {
                message = message.replace("{" + i + "}", strings[i].toString());
            }
        }
        logger.info(TUtil.miniMessage("<#9b6dff>[Translation] <#e0d7ff>" + message));
    }

    public static void info(Component component)
    {
        logger.info(Component.text("[Translation] ").color(NamedTextColor.WHITE).append(component).colorIfAbsent(NamedTextColor.WHITE));
    }

    public static void error(String message, Object... strings)
    {
        for (int i = 0; i < strings.length; i++)
        {
            if (strings[i] == null)
            {
                continue;
            }
            if (message.contains("{" + i + "}"))
            {
                message = message.replace("{" + i + "}", strings[i].toString());
            }
        }
        logger.error(TUtil.miniMessage("<#ff5f5f>[Translation Error] <#ffb3b3>" + message));
    }

    public static void warning(String message, Object... strings)
    {
        for (int i = 0; i < strings.length; i++)
        {
            if (strings[i] == null)
            {
                continue;
            }
            if (message.contains("{" + i + "}"))
            {
                message = message.replace("{" + i + "}", strings[i].toString());
            }
        }
        logger.warn(TUtil.miniMessage("<#ffaa00>[Translation Warning] <#ffe599>" + message));
    }

    public static void setDebugEnabled(boolean debugEnabled)
    {
        TLog.debugEnabled = debugEnabled;
    }

    public static void debug(String message, Object... strings)
    {
        if (debugEnabled)
        {
            for (int i = 0; i < strings.length; i++)
            {
                if (strings[i] == null)
                {
                    continue;
                }
                if (message.contains("{" + i + "}"))
                {
                    message = message.replace("{" + i + "}", strings[i].toString());
                }
            }
            logger.info(TUtil.miniMessage("<#5b8aff>[Translation Debug] <#aac4ff>" + message));
        }
    }
}
