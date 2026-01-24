package ru.magmabtw.eCore.modules.gamemode;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.feed.commands.FeedCommand;
import ru.magmabtw.eCore.modules.gamemode.commands.GamemodeCommand;

public class Gamemode extends BaseModule {
    public Gamemode(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("gamemode").setExecutor(new GamemodeCommand(getCore(), this));
    }
}
