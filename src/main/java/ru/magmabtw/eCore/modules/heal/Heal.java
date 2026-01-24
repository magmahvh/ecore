package ru.magmabtw.eCore.modules.heal;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.heal.commands.HealCommand;
import ru.magmabtw.eCore.modules.spawn.commands.SpawnCommand;

public class Heal extends BaseModule {
    public Heal(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("heal").setExecutor(new HealCommand(getCore(), this));
    }
}
