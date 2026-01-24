package ru.magmabtw.eCore.modules;

import lombok.Getter;
import org.bukkit.command.CommandExecutor;
import org.bukkit.event.Listener;
import ru.magmabtw.eCore.ECore;

public class BaseListener implements Listener {
    @Getter
    private ECore core;
    @Getter
    private BaseModule module;

    public BaseListener(ECore core, BaseModule module) {
        this.core = core;
        this.module = module;
    }
}
