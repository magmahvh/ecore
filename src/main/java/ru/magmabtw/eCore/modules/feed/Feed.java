package ru.magmabtw.eCore.modules.feed;

import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.feed.commands.FeedCommand;

public class Feed extends BaseModule {
    public Feed(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("feed").setExecutor(new FeedCommand(getCore(), this));
    }
}
