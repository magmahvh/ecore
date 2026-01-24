package ru.magmabtw.eCore.modules.whitelist;

import lombok.Getter;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.whitelist.commands.WhitelistCommand;
import ru.magmabtw.eCore.modules.whitelist.listeners.WhitelistListener;
import ru.magmabtw.eCore.utils.database.impl.WhitelistManager;

public class Whitelist extends BaseModule {
    @Getter
    private WhitelistManager manager;
    @Getter
    private boolean enabled;

    public Whitelist(ECore core) {
        super(core);

        this.manager = new WhitelistManager(core);
        this.manager.loadCache();

        this.enabled = getCore().getConfig().getBoolean("whitelist.enabled", false);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("wl").setExecutor(new WhitelistCommand(getCore(), this));

        getListeners().add(new WhitelistListener(getCore(), this));
    }

    public void setStatus(boolean enabled) {
        this.enabled = enabled;
        getCore().getConfig().set("whitelist.enabled", enabled);
        getCore().saveConfig();
    }
}
