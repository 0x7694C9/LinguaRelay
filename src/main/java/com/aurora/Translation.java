package com.aurora;

import com.aurora.command.*;
import com.aurora.database.DatabaseManager;
import com.aurora.listener.ChatListener;
import com.aurora.service.LibreTranslateService;
import com.aurora.service.PlayerLanguageService;
import com.aurora.util.TLog;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class Translation extends JavaPlugin
{
    @Getter private static Translation instance;
    @Getter private DatabaseManager databaseManager;
    @Getter private LibreTranslateService libreTranslateService;
    @Getter private PlayerLanguageService playerLanguageService;

    @Override
    public void onLoad()
    {
        instance = this;
    }

    @Override
    public void onEnable()
    {
        getConfig().options().copyDefaults(true);
        saveDefaultConfig();
        TLog.setDebugEnabled(getConfig().getBoolean("debug-mode", false));

        databaseManager = new DatabaseManager(this);
        databaseManager.init();
        TLog.info("Enabled Database Manager");

        libreTranslateService = new LibreTranslateService(this);
        playerLanguageService = new PlayerLanguageService(this, databaseManager);
        TLog.info("Enabled services");

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        registerCommand("language", new LanguageCommand(this));
        registerCommand("translation", new TranslationCommand(this));
        TLog.info("Enabled Commands");

        TLog.info("Translation plugin enabled!");
        TLog.info("Created by 0x7694C9");
    }

    @Override
    public void onDisable()
    {
        if (databaseManager != null) {
            databaseManager.close();
        }

        TLog.info("Translation plugin disabled!");
        TLog.info("Goodbye!");
    }
}
