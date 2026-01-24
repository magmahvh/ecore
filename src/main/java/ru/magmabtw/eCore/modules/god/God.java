package ru.magmabtw.eCore.modules.god;

import lombok.Getter;
import ru.magmabtw.eCore.ECore;
import ru.magmabtw.eCore.modules.BaseModule;
import ru.magmabtw.eCore.modules.god.commands.GodCommand;
import ru.magmabtw.eCore.modules.god.listeners.GodListener;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class God extends BaseModule {
    @Getter
    private final Set<UUID> godPlayers = new HashSet<>();

    public God(ECore core) {
        super(core);
    }

    @Override
    public void onEnable() {
        getCore().getCommand("god").setExecutor(new GodCommand(getCore(), this));
        getListeners().add(new GodListener(getCore(), this));
    }

    public boolean toggleGod(UUID uuid) {
        if (godPlayers.contains(uuid)) {
            godPlayers.remove(uuid);
            return false;
        } else {
            godPlayers.add(uuid);
            return true;
        }
    }
}