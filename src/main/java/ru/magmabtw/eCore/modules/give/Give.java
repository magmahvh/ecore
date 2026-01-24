package ru.magmabtw.eCore.modules.give;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.give.commands.GiveCommand;

public class Give extends BaseModule {
    public Give(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("give").setExecutor(new GiveCommand(getCore(), this));
    }
}
