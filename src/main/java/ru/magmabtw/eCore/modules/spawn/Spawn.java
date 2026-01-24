package ru.magmabtw.eCore.modules.spawn;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.clear.commands.ClearCommand;
import ru.magmabtw.eCore.modules.spawn.commands.SetSpawnCommand;
import ru.magmabtw.eCore.modules.spawn.commands.SpawnCommand;

public class Spawn extends BaseModule {
    public Spawn(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("spawn").setExecutor(new SpawnCommand(getCore(), this));
        getCore().getCommand("setspawn").setExecutor(new SetSpawnCommand(getCore(), this));
    }
}
