package ru.magmabtw.eCore.modules.perms;

import lombok.Getter;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.perms.commands.PermsCommand;
import ru.magmabtw.eCore.modules.perms.core.PermissionService;
import ru.magmabtw.eCore.modules.perms.core.PermissionStorage;
import ru.magmabtw.eCore.modules.perms.listeners.PermsListener;

public class Perms extends BaseModule {
    @Getter
    private final PermissionStorage storage;
    @Getter
    private final PermissionService service;
    private int refreshTaskId = -1;

    public Perms(ECore core) {
        super(core);
        this.storage = new PermissionStorage(core.getGlobalDatabase());
        this.storage.ensureDefaultGroup();
        this.service = new PermissionService(core, storage);
    }

    @Override
    public void onEnable() {
        if (getCore().getCommand("perms") != null) {
            getCore().getCommand("perms").setExecutor(new PermsCommand(getCore(), this));
        }
        getListeners().add(new PermsListener(getCore(), this));
        // apply for currently online players
        service.refreshOnline();

        // scheduled dynamic refresh to handle expiries/changes while online
        refreshTaskId = getCore().getServer().getScheduler().scheduleSyncRepeatingTask(getCore(), () -> {
            service.refreshOnline();
        }, 20L * 10, 20L * 10); // every 10 seconds
    }

    @Override
    public void onDisable() {
        if (refreshTaskId != -1) {
            getCore().getServer().getScheduler().cancelTask(refreshTaskId);
            refreshTaskId = -1;
        }
    }
}
