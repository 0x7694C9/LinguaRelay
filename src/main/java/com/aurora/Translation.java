package com.aurora;

import com.aurora.command.LanguageCommand;
import com.aurora.database.DatabaseManager;
import com.aurora.listener.ChatListener;
import com.aurora.service.LibreTranslateService;
import com.aurora.service.PlayerLanguageService;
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
        saveDefaultConfig();

        databaseManager = new DatabaseManager(this);
        databaseManager.init();

        libreTranslateService = new LibreTranslateService(this);
        playerLanguageService = new PlayerLanguageService(databaseManager);

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        LanguageCommand cmd = new LanguageCommand(this);
        getCommand("language").setExecutor(cmd);
        getCommand("language").setTabCompleter(cmd);

        getSLF4JLogger().info("Translation plugin enabled!");
        getSLF4JLogger().info("Created by 0x7694C9");
    }

    @Override
    public void onDisable()
    {
        if (databaseManager != null) {
            databaseManager.close();
        }

        getSLF4JLogger().info("Translation plugin disabled!");
        getSLF4JLogger().info("Goodbye!");
    }
}
