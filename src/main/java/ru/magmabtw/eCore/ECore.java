package ru.magmabtw.eCore;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.broadcast.Broadcast;
import ru.magmabtw.eCore.modules.clear.Clear;
import ru.magmabtw.eCore.modules.broadcast.ServerBroadcast;
import ru.magmabtw.eCore.modules.feed.Feed;
import ru.magmabtw.eCore.modules.gamemode.Gamemode;
import ru.magmabtw.eCore.modules.give.Give;
import ru.magmabtw.eCore.modules.god.God;
import ru.magmabtw.eCore.modules.heal.Heal;
import ru.magmabtw.eCore.modules.spawn.Spawn;
import ru.magmabtw.eCore.modules.whitelist.Whitelist;
import ru.magmabtw.eCore.modules.perms.Perms;
import ru.magmabtw.eCore.utils.database.Database;
import ru.magmabtw.eCore.utils.database.RedisManager;

import java.util.ArrayList;
import java.util.List;

public final class ECore extends JavaPlugin {
    @Getter
    private Database database;
    @Getter
    private RedisManager redisManager;
    @Getter
    private Database globalDatabase;
    private final ArrayList<BaseModule> modules = new ArrayList<>();

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        saveDefaultConfig();

        database = new Database(getDataFolder().getAbsolutePath() + "\\storage.db");
        database.initialize();
        globalDatabase = new Database(getDataFolder().getAbsolutePath() + "\\..\\..\\..\\ecore\\storage.db");
        globalDatabase.initializeGlobal();
        redisManager = new RedisManager("127.0.0.1", 6379, null);
        getLogger().info("SQLite connected!");

        this.initModules();
    }

    @Override
    public void onDisable() {
        if (redisManager != null) redisManager.close();
        modules.forEach(BaseModule::onDisable);
    }

    public void initModules() {
        modules.addAll(List.of(
            new Whitelist(this),
            new Broadcast(this),
            new ServerBroadcast(this),
            new Clear(this),
            new Spawn(this),
            new Give(this),
            new Heal(this),
            new Feed(this),
            new God(this),
            new Gamemode(this),
            new Perms(this)
        ));

        modules.forEach(module -> {
            module.onEnable();
            module.getListeners().forEach(baseListener -> getServer().getPluginManager().registerEvents(baseListener, this));
        });

    }
}
