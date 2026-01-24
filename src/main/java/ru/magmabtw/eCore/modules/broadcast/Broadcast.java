package ru.magmabtw.eCore.modules.broadcast;

import lombok.Getter;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.broadcast.commands.BroadcastCommand;
import ru.magmabtw.eCore.utils.database.impl.WhitelistManager;

public class Broadcast extends BaseModule {
    public Broadcast(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("broadcast").setExecutor(new BroadcastCommand(getCore(), this));
    }
}
