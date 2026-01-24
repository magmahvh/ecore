package ru.magmabtw.eCore.modules.clear;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.clear.commands.ClearCommand;

public class Clear extends BaseModule {
    public Clear(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("clear").setExecutor(new ClearCommand(getCore(), this));
    }
}
